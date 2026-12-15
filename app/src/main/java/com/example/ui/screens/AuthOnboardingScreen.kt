package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Castle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.firebase.onGoogleSignInClicked
import com.example.i18n.AppLanguage
import com.example.i18n.CreatorRegion
import com.example.i18n.stringsFor
import com.example.ui.components.AmbientLiquidGlassBackground
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme

private data class GenreOptionSpec(
    val code: String,
    val labelEn: String,
    val labelAr: String,
    val subEn: String,
    val subAr: String,
    val icon: ImageVector,
    val accent: Color
)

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
    val isInPreview = LocalInspectionMode.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context, isInPreview) {
        if (isInPreview) null else CredentialManager.create(context)
    }

    // 0: Hero Welcome Screen, 1: Creator Region & Platforms, 2: Genres, 3: Google Sign-In
    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var policyModalType by remember { mutableStateOf<String?>(null) } // "terms" | "privacy"
    var langMenuExpanded by remember { mutableStateOf(false) }

    val selectedPlatforms = remember { mutableStateListOf("ANDROID", "PC") }
    val selectedGenres = remember { mutableStateListOf("Strategy", "Action RPG", "Battle Royale") }

    val strings = stringsFor(selectedLanguage)
    val layoutDir = if (selectedLanguage == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    val palette = ZavioTheme.colors

    fun launchGoogleSignIn() {
        authError = null
        isSigningIn = true
        onPlatformsGenresConfirmed(
            selectedPlatforms.toList(),
            selectedGenres.toList()
        )
        val cm = credentialManager
        if (cm != null) {
            onGoogleSignInClicked(
                context = context,
                credentialManager = cm,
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
        } else {
            isSigningIn = false
        }
    }

    BackHandler(enabled = currentStep > 0) {
        currentStep -= 1
    }

    if (policyModalType != null) {
        val isTerms = policyModalType == "terms"
        AlertDialog(
            onDismissRequest = { policyModalType = null },
            containerColor = palette.surfaceCard,
            title = {
                Text(
                    text = if (isTerms) strings.termsLinkText else strings.privacyLinkText,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = if (isTerms) strings.termsModalBody else strings.privacyModalBody,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { policyModalType = null }
                ) {
                    Text(
                        text = strings.closeLabel,
                        color = CyberViolet,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        if (currentStep == 0) {
            // Redesigned Full-Bleed Hero First-Launch Welcome Screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF070510))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_welcome_hero_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Smooth dark gradient scrim preserving top illustration and ensuring crisp contrast below
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0x36070510),
                                0.34f to Color.Transparent,
                                0.49f to Color(0xA8070512),
                                0.68f to Color(0xEC070510),
                                1.0f to Color(0xFA05030C)
                            )
                        )
                )

                // Adaptive Hero Content computed dynamically from screen width & height
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    val availW = maxWidth
                    val availH = maxHeight
                    val isCompactHeight = availH < 720.dp
                    val topHeroClearance = (availH * if (availH < 640.dp) 0.45f else 0.52f)
                        .coerceIn(200.dp, 470.dp)
                    val sidePadding = (availW * 0.06f).coerceIn(18.dp, 40.dp)
                    val headlineSize = (availW.value * 0.063f).coerceIn(20f, 28f).sp
                    val brandSize = (availW.value * 0.048f).coerceIn(15f, 21f).sp
                    val taglineSize = (availW.value * 0.036f).coerceIn(12f, 16f).sp
                    val taglineLineHeight = (taglineSize.value * 1.42f).sp
                    val primaryBtnHeight = (availH * 0.064f).coerceIn(48.dp, 56.dp)
                    val secondaryBtnHeight = (availH * 0.060f).coerceIn(48.dp, 52.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .align(Alignment.BottomCenter)
                            .heightIn(min = availH)
                            .verticalScroll(rememberScrollState())
                            .padding(
                                start = sidePadding,
                                end = sidePadding,
                                top = topHeroClearance,
                                bottom = if (isCompactHeight) 14.dp else 20.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Spacer(Modifier.height(if (isCompactHeight) 8.dp else 14.dp))

                        Text(
                            text = strings.welcomeHeroPrefix,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = headlineSize,
                                lineHeight = (headlineSize.value * 1.24f).sp
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(if (isCompactHeight) 6.dp else 10.dp))

                        // Divider — ZAVIO — Divider (clean plain typography, no enclosing pill box)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(1.1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, Color(0xFF9F6EFF).copy(alpha = 0.78f))
                                        )
                                    )
                            )
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = brandSize,
                                    letterSpacing = 2.sp
                                ),
                                color = Color(0xFFBA94FF)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(1.1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF9F6EFF).copy(alpha = 0.78f), Color.Transparent)
                                        )
                                    )
                            )
                        }

                        Spacer(Modifier.height(if (isCompactHeight) 12.dp else 16.dp))

                        Text(
                            text = strings.welcomeHeroTagline,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = taglineSize,
                                lineHeight = taglineLineHeight,
                                fontWeight = FontWeight.Medium
                            ),
                            color = Color(0xFFD5D0EA),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Spacer(Modifier.height(if (isCompactHeight) 18.dp else 24.dp))

                        // Primary Gradient Pill Button: ابدأ الآن / Get Started
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(primaryBtnHeight)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFFC85AFF),
                                            Color(0xFF9333EA),
                                            Color(0xFF7E22CE)
                                        )
                                    )
                                )
                                .clickable(enabled = !isSigningIn) {
                                    authError = null
                                    currentStep = 1
                                }
                                .padding(horizontal = 22.dp)
                                .testTag("raw_welcome_get_started"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.rawWelcomeGetStarted,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (availW.value * 0.042f).coerceIn(15f, 18f).sp
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(24.dp)
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        // Secondary Outlined Pill Button: تسجيل الدخول / Sign In
                        Surface(
                            shape = CircleShape,
                            color = Color(0x99110A22),
                            border = BorderStroke(1.dp, Color(0x887A68B0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(secondaryBtnHeight)
                                .clip(CircleShape)
                                .clickable(enabled = !isSigningIn) { launchGoogleSignIn() }
                                .testTag("raw_welcome_sign_in")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSigningIn) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(19.dp),
                                        strokeWidth = 2.dp,
                                        color = Color(0xFFC4B5FD)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = strings.signingIn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonOutline,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = strings.welcomeSignInBtn,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (availW.value * 0.038f).coerceIn(14f, 16f).sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        if (!authError.isNullOrBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = authError.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonRose,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(Modifier.height(if (isCompactHeight) 14.dp else 18.dp))

                        // Frameless Stylized Privacy Policy & Terms of Use Footer
                        val footerText = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color(0xFFAAA4C2))) {
                                append(strings.welcomeFooterPrefix)
                            }
                            pushLink(
                                LinkAnnotation.Clickable(
                                    tag = "privacy_link",
                                    styles = TextLinkStyles(
                                        style = SpanStyle(
                                            color = Color(0xFFB794FF),
                                            fontWeight = FontWeight.Bold
                                        )
                                    ),
                                    linkInteractionListener = { policyModalType = "privacy" }
                                )
                            )
                            append(strings.privacyLinkText)
                            pop()
                            withStyle(SpanStyle(color = Color(0xFFAAA4C2))) {
                                append(strings.welcomeFooterConnector)
                            }
                            pushLink(
                                LinkAnnotation.Clickable(
                                    tag = "terms_link",
                                    styles = TextLinkStyles(
                                        style = SpanStyle(
                                            color = Color(0xFFB794FF),
                                            fontWeight = FontWeight.Bold
                                        )
                                    ),
                                    linkInteractionListener = { policyModalType = "terms" }
                                )
                            )
                            append(strings.termsLinkText)
                            pop()
                        }
                        Text(
                            text = footerText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                lineHeight = 19.sp,
                                fontSize = (availW.value * 0.029f).coerceIn(10.5f, 12.5f).sp
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Top Language Selector Pill rendered LAST (highest Z-order) so clicks are NEVER intercepted!
                val isRtl = layoutDir == LayoutDirection.Rtl
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier.align(
                            if (isRtl) Alignment.TopStart else Alignment.TopEnd
                        )
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xCC130E26),
                            border = BorderStroke(1.dp, Color(0x889F7EFF)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .clickable { langMenuExpanded = true }
                                .testTag("onboarding_lang_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = strings.languageSection,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (selectedLanguage == AppLanguage.ARABIC) {
                                        strings.arabicLabel
                                    } else {
                                        strings.englishLabel
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFFC4B5FD),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = langMenuExpanded,
                            onDismissRequest = { langMenuExpanded = false },
                            containerColor = Color(0xFF161129)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = strings.arabicLabel,
                                        color = if (selectedLanguage == AppLanguage.ARABIC) Color(0xFFB388FF) else Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                onClick = {
                                    langMenuExpanded = false
                                    onLanguageChange(AppLanguage.ARABIC)
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = strings.englishLabel,
                                        color = if (selectedLanguage == AppLanguage.ENGLISH) Color(0xFFB388FF) else Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                onClick = {
                                    langMenuExpanded = false
                                    onLanguageChange(AppLanguage.ENGLISH)
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // Steps 1..3: Onboarding & Sign-In Flow
            AmbientLiquidGlassBackground {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.glassBorder),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(onClick = { currentStep -= 1 }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = strings.backLabel,
                                    tint = palette.textPrimary
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.glassBorder)
                        ) {
                            Text(
                                text = strings.stepOf(currentStep, 3),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = ElectricCyan.copy(alpha = 0.14f),
                            border = BorderStroke(0.85.dp, ElectricCyan.copy(alpha = 0.48f)),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .testTag("onboarding_lang_toggle")
                        ) {
                            IconButton(
                                onClick = {
                                    val next = if (selectedLanguage == AppLanguage.ARABIC) {
                                        AppLanguage.ENGLISH
                                    } else {
                                        AppLanguage.ARABIC
                                    }
                                    onLanguageChange(next)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = strings.languageSection,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { currentStep / 3f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape),
                        color = ElectricCyan,
                        trackColor = palette.glassFill
                    )

                    Spacer(Modifier.height(14.dp))

                    AnimatedContent(
                        targetState = currentStep,
                        transitionSpec = {
                            (fadeIn() + slideInHorizontally { it / 4 }) togetherWith
                                (fadeOut() + slideOutHorizontally { -it / 4 })
                        },
                        modifier = Modifier.weight(1f),
                        label = "onboarding_steps"
                    ) { step ->
                        when (step) {

                            1 -> {
                                // Step 1: Enhanced Content Creators Preference & Preferred Platforms
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(18.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = palette.surfaceCard,
                                        border = BorderStroke(0.75.dp, palette.borderDim),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            ZavioMoodMascot(mood = ZavioMood.WILDCARD, size = 54.dp)
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = strings.chooseCreatorRegion,
                                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = palette.textPrimary
                                                )
                                                Text(
                                                    text = strings.chooseLanguageSubtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textSecondary
                                                )
                                            }
                                        }
                                    }

                                    // Interactive SVG Emblem Cards for Creator Region
                                    val recommendedBadge = if (strings.isArabic) "موصى به" else "Recommended"
                                    val regions = listOf(
                                        Triple(
                                            CreatorRegion.ARAB,
                                            strings.regionArab,
                                            if (strings.isArabic) "تغطية عربية وخليجية لأشهر صناع المحتوى" else "Top Arab & MENA gaming creators"
                                        ),
                                        Triple(
                                            CreatorRegion.GLOBAL,
                                            strings.regionGlobal,
                                            if (strings.isArabic) "أكبر قنوات التحليل والبث العالمية" else "Worldwide esports & global channels"
                                        ),
                                        Triple(
                                            CreatorRegion.BOTH,
                                            strings.regionBoth,
                                            if (strings.isArabic) "مزيج متوازن بين صناع المحتوى العرب والعالميين" else "Best of both Arab & global streams"
                                        )
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        regions.forEach { (region, title, subtitle) ->
                                            CreatorRegionOptionCard(
                                                region = region,
                                                title = title,
                                                subtitle = subtitle,
                                                selected = selectedRegion == region,
                                                badgeText = if (region == CreatorRegion.BOTH) recommendedBadge else null,
                                                onClick = { onRegionChange(region) }
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = palette.glassBorder)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.SportsEsports,
                                                contentDescription = null,
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = if (strings.isArabic) "المنصات المفضلة" else "Preferred Platforms",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = palette.textPrimary
                                            )
                                        }
                                        Text(
                                            text = if (strings.isArabic) "${selectedPlatforms.size} محددة" else "${selectedPlatforms.size} active",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ElectricCyan
                                        )
                                    }

                                    val platformItems = listOf(
                                        Triple("ANDROID", strings.filterAndroid, Pair(R.drawable.ic_zavio_platform_android, EmeraldPulse)),
                                        Triple("IOS", strings.filterIos, Pair(R.drawable.ic_zavio_platform_ios, ElectricCyan)),
                                        Triple("PC", strings.filterPc, Pair(R.drawable.ic_zavio_platform_pc, CyberViolet)),
                                        Triple("CONSOLE", strings.filterConsole, Pair(R.drawable.ic_zavio_platform_console, SunsetAmber))
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        platformItems.chunked(2).forEach { pair ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                pair.forEach { (code, label, iconMeta) ->
                                                    val (iconRes, accent) = iconMeta
                                                    val isSel = code in selectedPlatforms
                                                    val borderColor by animateColorAsState(
                                                        if (isSel) accent else palette.glassBorder,
                                                        label = "plat_border"
                                                    )
                                                    val bgColor by animateColorAsState(
                                                        if (isSel) accent.copy(alpha = 0.14f) else palette.surfaceCard,
                                                        label = "plat_bg"
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(18.dp),
                                                        color = bgColor,
                                                        border = BorderStroke(if (isSel) 1.5.dp else 0.75.dp, borderColor),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(18.dp))
                                                            .clickable {
                                                                if (isSel && selectedPlatforms.size > 1) {
                                                                    selectedPlatforms.remove(code)
                                                                } else if (!isSel) {
                                                                    selectedPlatforms.add(code)
                                                                }
                                                            }
                                                            .testTag("platform_card_${code.lowercase()}")
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(38.dp)
                                                                    .clip(RoundedCornerShape(11.dp))
                                                                    .background(accent.copy(alpha = if (isSel) 0.22f else 0.12f)),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Icon(
                                                                    painter = painterResource(id = iconRes),
                                                                    contentDescription = label,
                                                                    tint = if (isSel) accent else palette.textSecondary,
                                                                    modifier = Modifier.size(20.dp)
                                                                )
                                                            }
                                                            Text(
                                                                text = label,
                                                                style = MaterialTheme.typography.titleSmall.copy(
                                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                                                ),
                                                                color = palette.textPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            if (isSel) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.CheckCircle,
                                                                    contentDescription = null,
                                                                    tint = accent,
                                                                    modifier = Modifier.size(18.dp)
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

                            2 -> {
                                // Step 2: Polished 2-Column Interactive Grid for "Customize Experience / تخصيص تجربتك"
                                val genres = remember {
                                    listOf(
                                        GenreOptionSpec(
                                            code = "Strategy",
                                            labelEn = "Strategy",
                                            labelAr = "استراتيجية",
                                            subEn = "Tactics & base building",
                                            subAr = "تخطيط وبناء القواعد",
                                            icon = Icons.Rounded.Castle,
                                            accent = SunsetAmber
                                        ),
                                        GenreOptionSpec(
                                            code = "Battle Royale",
                                            labelEn = "Battle Royale",
                                            labelAr = "باتل رويال",
                                            subEn = "Survival & last squad",
                                            subAr = "بقاء ومنافسات جماعية",
                                            icon = Icons.Rounded.Shield,
                                            accent = ElectricCyan
                                        ),
                                        GenreOptionSpec(
                                            code = "Action RPG",
                                            labelEn = "Action RPG",
                                            labelAr = "أكشن RPG",
                                            subEn = "Bosses, builds & loot",
                                            subAr = "قتال وتطوير الشخصيات",
                                            icon = Icons.Rounded.Bolt,
                                            accent = CyberViolet
                                        ),
                                        GenreOptionSpec(
                                            code = "Tactical Shooter",
                                            labelEn = "Tactical Shooter",
                                            labelAr = "تصويب تكتيكي",
                                            subEn = "Precision & esports",
                                            subAr = "دقة واحتراف",
                                            icon = Icons.Rounded.GpsFixed,
                                            accent = NeonRose
                                        ),
                                        GenreOptionSpec(
                                            code = "MOBA / Arena",
                                            labelEn = "MOBA / Arena",
                                            labelAr = "موبا وساحات",
                                            subEn = "5v5 lanes & ranked",
                                            subAr = "ساحات تنافسية 5v5",
                                            icon = Icons.Rounded.Groups,
                                            accent = EmeraldPulse
                                        ),
                                        GenreOptionSpec(
                                            code = "Open World",
                                            labelEn = "Open World",
                                            labelAr = "عالم مفتوح",
                                            subEn = "Exploration & co-op",
                                            subAr = "استكشاف ومغامرة حرة",
                                            icon = Icons.Rounded.Public,
                                            accent = ElectricCyan
                                        ),
                                        GenreOptionSpec(
                                            code = "Metroidvania",
                                            labelEn = "Metroidvania",
                                            labelAr = "مغامرات وميترويد",
                                            subEn = "Indie lore & secrets",
                                            subAr = "عوالم مترابطة وأسرار",
                                            icon = Icons.Rounded.Explore,
                                            accent = SunsetAmber
                                        ),
                                        GenreOptionSpec(
                                            code = "Sandbox",
                                            labelEn = "Sandbox",
                                            labelAr = "بناء وعوالم حرة",
                                            subEn = "Creative crafting",
                                            subAr = "إبداع وصناعة بلا حدود",
                                            icon = Icons.Rounded.Terrain,
                                            accent = EmeraldPulse
                                        )
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = palette.surfaceCard,
                                        border = BorderStroke(0.75.dp, palette.borderDim),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            ZavioMoodMascot(mood = ZavioMood.STORYWEAVER, size = 54.dp)
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = strings.chooseInterestsTitle,
                                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = palette.textPrimary
                                                )
                                                Text(
                                                    text = strings.chooseInterestsSubtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textSecondary
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = CyberViolet,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = if (strings.isArabic) "اختر ما يظهر في صفحتك" else "Tailor your ZAVIO feed",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = palette.textPrimary
                                            )
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = EmeraldPulse.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = if (strings.isArabic) "${selectedGenres.size} مختارة" else "${selectedGenres.size} selected",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = EmeraldPulse,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        genres.chunked(2).forEach { pair ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                pair.forEach { spec ->
                                                    val isSel = spec.code in selectedGenres
                                                    val borderColor by animateColorAsState(
                                                        if (isSel) spec.accent else palette.glassBorder,
                                                        label = "genre_border"
                                                    )
                                                    val bgColor by animateColorAsState(
                                                        if (isSel) spec.accent.copy(alpha = 0.14f) else palette.surfaceCard,
                                                        label = "genre_bg"
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(20.dp),
                                                        color = bgColor,
                                                        border = BorderStroke(if (isSel) 1.5.dp else 0.75.dp, borderColor),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(20.dp))
                                                            .clickable {
                                                                if (isSel && selectedGenres.size > 1) {
                                                                    selectedGenres.remove(spec.code)
                                                                } else if (!isSel) {
                                                                    selectedGenres.add(spec.code)
                                                                }
                                                            }
                                                            .testTag("genre_tile_${spec.code.lowercase().replace(" ", "_")}")
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(14.dp),
                                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(38.dp)
                                                                        .clip(RoundedCornerShape(12.dp))
                                                                        .background(spec.accent.copy(alpha = if (isSel) 0.24f else 0.12f)),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Icon(
                                                                        imageVector = spec.icon,
                                                                        contentDescription = null,
                                                                        tint = if (isSel) spec.accent else palette.textSecondary,
                                                                        modifier = Modifier.size(20.dp)
                                                                    )
                                                                }
                                                                Icon(
                                                                    imageVector = Icons.Rounded.CheckCircle,
                                                                    contentDescription = null,
                                                                    tint = if (isSel) spec.accent else palette.textTertiary.copy(alpha = 0.30f),
                                                                    modifier = Modifier.size(20.dp)
                                                                )
                                                            }
                                                            Text(
                                                                text = if (strings.isArabic) spec.labelAr else spec.labelEn,
                                                                style = MaterialTheme.typography.titleSmall.copy(
                                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.SemiBold
                                                                ),
                                                                color = palette.textPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = if (strings.isArabic) spec.subAr else spec.subEn,
                                                                style = MaterialTheme.typography.labelSmall,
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

                            else -> {
                                // Step 3: Clean Google Sign-In Gate
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    ZavioMoodMascot(mood = ZavioMood.ANCHOR, size = 104.dp)
                                    Spacer(Modifier.height(18.dp))
                                    Text(
                                        text = strings.signInTitle,
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = strings.signInSubtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(24.dp))

                                    if (authError != null) {
                                        Text(
                                            text = authError.orEmpty(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = NeonRose,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(12.dp))
                                    }

                                    val btnContainer = if (palette.isDark) Color.White else palette.textPrimary
                                    val btnContent = if (palette.isDark) Color(0xFF0A0B10) else Color.White
                                    Button(
                                        onClick = { launchGoogleSignIn() },
                                        enabled = !isSigningIn,
                                        shape = RoundedCornerShape(26.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = btnContainer,
                                            contentColor = btnContent
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(56.dp)
                                            .testTag("google_sign_in_button")
                                    ) {
                                        if (isSigningIn) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(22.dp),
                                                strokeWidth = 2.dp,
                                                color = btnContent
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

                    if (currentStep in 1..2) {
                        Spacer(Modifier.height(12.dp))
                        GlassPrimaryButton(
                            text = strings.nextStep,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onClick = {
                                if (currentStep == 2) {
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
}

@Composable
fun CreatorRegionOptionCard(
    region: CreatorRegion,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null
) {
    val palette = ZavioTheme.colors
    val accent = when (region) {
        CreatorRegion.ARAB -> SunsetAmber
        CreatorRegion.GLOBAL -> ElectricCyan
        CreatorRegion.BOTH -> CyberViolet
    }
    val borderColor by animateColorAsState(
        if (selected) accent else palette.glassBorder,
        label = "region_border"
    )
    val bgColor by animateColorAsState(
        if (selected) accent.copy(alpha = 0.14f) else palette.surfaceCard,
        label = "region_bg"
    )
    val borderWidth by animateDpAsState(if (selected) 1.6.dp else 0.75.dp, label = "region_bw")

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(borderWidth, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("creator_region_${region.code}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Custom SVG-style Vector Canvas Emblem inside layered badge container
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                accent.copy(alpha = if (selected) 0.30f else 0.16f),
                                accent.copy(alpha = 0.08f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(28.dp)) {
                    val w = size.width
                    val h = size.height
                    when (region) {
                        CreatorRegion.ARAB -> {
                            drawArc(
                                color = accent,
                                startAngle = 35f,
                                sweepAngle = 250f,
                                useCenter = false,
                                topLeft = Offset(w * 0.12f, h * 0.12f),
                                size = Size(w * 0.72f, h * 0.72f),
                                style = Stroke(width = w * 0.14f, cap = StrokeCap.Round)
                            )
                            val star = Path().apply {
                                moveTo(w * 0.76f, h * 0.22f)
                                lineTo(w * 0.80f, h * 0.34f)
                                lineTo(w * 0.92f, h * 0.38f)
                                lineTo(w * 0.80f, h * 0.42f)
                                lineTo(w * 0.76f, h * 0.54f)
                                lineTo(w * 0.72f, h * 0.42f)
                                lineTo(w * 0.60f, h * 0.38f)
                                lineTo(w * 0.72f, h * 0.34f)
                                close()
                            }
                            drawPath(star, color = accent)
                        }
                        CreatorRegion.GLOBAL -> {
                            drawCircle(
                                color = accent,
                                radius = w * 0.38f,
                                style = Stroke(width = w * 0.09f)
                            )
                            drawOval(
                                color = accent,
                                topLeft = Offset(w * 0.32f, h * 0.12f),
                                size = Size(w * 0.36f, h * 0.76f),
                                style = Stroke(width = w * 0.07f)
                            )
                            drawLine(
                                color = accent,
                                start = Offset(w * 0.14f, h * 0.50f),
                                end = Offset(w * 0.86f, h * 0.50f),
                                strokeWidth = w * 0.07f
                            )
                        }
                        CreatorRegion.BOTH -> {
                            drawCircle(
                                color = SunsetAmber,
                                radius = w * 0.26f,
                                center = Offset(w * 0.36f, h * 0.50f),
                                style = Stroke(width = w * 0.09f)
                            )
                            drawCircle(
                                color = ElectricCyan,
                                radius = w * 0.26f,
                                center = Offset(w * 0.64f, h * 0.50f),
                                style = Stroke(width = w * 0.09f)
                            )
                            drawCircle(
                                color = accent,
                                radius = w * 0.10f,
                                center = Offset(w * 0.50f, h * 0.50f)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!badgeText.isNullOrBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (selected) accent else palette.textTertiary.copy(alpha = 0.32f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun AuthOnboardingPreview() {
    com.example.ui.theme.GamePulseTheme(isArabic = true, isDarkTheme = true) {
        CompositionLocalProvider(
            com.example.i18n.LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
            com.example.i18n.LocalAppLanguage provides AppLanguage.ARABIC
        ) {
            AuthOnboardingScreen(
                selectedLanguage = AppLanguage.ARABIC,
                selectedRegion = CreatorRegion.BOTH,
                onLanguageChange = {},
                onRegionChange = {},
                onPlatformsGenresConfirmed = { _, _ -> },
                onAuthSuccess = {}
            )
        }
    }
}
