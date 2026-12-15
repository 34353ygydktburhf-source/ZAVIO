package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Copyright
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.data.model.DeveloperConfig
import com.example.data.model.GameDossier
import com.example.data.model.UserProfile
import com.example.data.model.resolvedDeveloperName
import com.example.data.model.resolvedFacebookUrl
import com.example.data.model.resolvedInstagramUrl
import com.example.data.model.resolvedInstapayUrl
import com.example.data.model.resolvedStoreTitle
import com.example.data.model.resolvedStoreUrl
import com.example.data.model.resolvedTiktokUrl
import com.example.data.model.resolvedTwitterUrl
import com.example.data.model.resolvedWhatsappNumber
import com.example.i18n.AppLanguage
import com.example.i18n.CreatorRegion
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.FrostedStickyHeader
import com.example.ui.components.IllustratedLegalPolicyDialog
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.util.DeviceAnalyzer

private enum class ProfileSubPage {
    HUB, MY_PROFILE, EDIT_ACCOUNT
}

@Composable
fun SettingsScreen(
    displayName: String,
    email: String,
    isDeveloper: Boolean,
    developerConfig: DeveloperConfig?,
    creatorRegion: CreatorRegion,
    userProfile: UserProfile? = null,
    allGames: List<GameDossier> = emptyList(),
    savedGameIds: Set<String> = emptySet(),
    isDarkTheme: Boolean = true,
    onThemeChange: (Boolean) -> Unit = {},
    onLanguageChange: (AppLanguage) -> Unit,
    onRegionChange: (CreatorRegion) -> Unit,
    onUpdateAccount: (
        displayName: String,
        region: CreatorRegion,
        platforms: List<String>,
        genres: List<String>,
        bio: String,
        photoBase64: String,
        profileBannerBase64: String,
        currentlyPlayingGameIds: List<String>,
        onDone: () -> Unit
    ) -> Unit = { _, region, _, _, _, _, _, _, done ->
        onRegionChange(region)
        done()
    },
    onOpenGameDetail: (String) -> Unit = {},
    onOpenDeveloperInbox: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
    unreadInboxCount: Int = 0,
    onOpenDeveloperSettings: () -> Unit = {},
    onOpenAddDeveloperGame: () -> Unit = {},
    onOpenSupportChats: () -> Unit = {},
    onOpenNewDeveloperMessage: () -> Unit = {},
    onRefreshDeveloperAccess: () -> Unit = {},
    initialPage: String = "hub"
) {
    val startSubPage = remember(initialPage) {
        when (initialPage.lowercase()) {
            "edit_account" -> ProfileSubPage.EDIT_ACCOUNT
            "my_profile" -> ProfileSubPage.MY_PROFILE
            else -> ProfileSubPage.HUB
        }
    }
    val openedDirectlyForEdit = startSubPage == ProfileSubPage.EDIT_ACCOUNT
    var subPage by remember(startSubPage) { mutableStateOf(startSubPage) }

    BackHandler(enabled = subPage != ProfileSubPage.HUB && !openedDirectlyForEdit) {
        subPage = when (subPage) {
            ProfileSubPage.EDIT_ACCOUNT -> ProfileSubPage.MY_PROFILE
            ProfileSubPage.MY_PROFILE -> ProfileSubPage.HUB
            ProfileSubPage.HUB -> ProfileSubPage.HUB
        }
    }

    AnimatedContent(
        targetState = subPage,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "profile_subpages"
    ) { page ->
        when (page) {
            ProfileSubPage.HUB -> SettingsHubPage(
                displayName = displayName,
                email = email,
                isDeveloper = isDeveloper,
                developerConfig = developerConfig,
                userProfile = userProfile,
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange,
                onLanguageChange = onLanguageChange,
                onOpenMyProfile = { subPage = ProfileSubPage.MY_PROFILE },
                onOpenDeveloperInbox = onOpenDeveloperInbox,
                onOpenDeveloperSettings = onOpenDeveloperSettings,
                onOpenAddDeveloperGame = onOpenAddDeveloperGame,
                onOpenSupportChats = onOpenSupportChats,
                onOpenNewDeveloperMessage = onOpenNewDeveloperMessage,
                onSignOut = onSignOut,
                onBack = onBack,
                unreadInboxCount = unreadInboxCount
            )

            ProfileSubPage.MY_PROFILE -> MyProfileShowcasePage(
                displayName = displayName,
                email = email,
                isDeveloper = isDeveloper,
                creatorRegion = creatorRegion,
                userProfile = userProfile,
                allGames = allGames,
                savedGameIds = savedGameIds,
                onOpenEditAccount = { subPage = ProfileSubPage.EDIT_ACCOUNT },
                onOpenGameDetail = onOpenGameDetail,
                onRefreshDeveloperAccess = onRefreshDeveloperAccess,
                onBack = { subPage = ProfileSubPage.HUB }
            )

            ProfileSubPage.EDIT_ACCOUNT -> EditAccountSubPage(
                initialName = displayName,
                initialBio = userProfile?.bio.orEmpty(),
                initialPhotoBase64 = userProfile?.photoBase64.orEmpty(),
                initialBannerBase64 = userProfile?.profileBannerBase64.orEmpty(),
                initialRegion = creatorRegion,
                initialPlatforms = userProfile?.favoritePlatforms.orEmpty().ifEmpty { listOf("ANDROID", "PC") },
                initialGenres = userProfile?.favoriteGenres.orEmpty().ifEmpty { listOf("Strategy", "Action RPG") },
                initialPlayingGameIds = userProfile?.currentlyPlayingGameIds.orEmpty(),
                allGames = allGames,
                isDeveloper = isDeveloper,
                onSave = { newName, newRegion, platforms, genres, bio, photoB64, bannerB64, playingIds ->
                    onUpdateAccount(newName, newRegion, platforms, genres, bio, photoB64, bannerB64, playingIds) {
                        if (openedDirectlyForEdit) {
                            onBack()
                        } else {
                            subPage = ProfileSubPage.MY_PROFILE
                        }
                    }
                },
                onBack = {
                    if (openedDirectlyForEdit) {
                        onBack()
                    } else {
                        subPage = ProfileSubPage.MY_PROFILE
                    }
                }
            )
        }
    }
}

@Composable
private fun SettingsHubPage(
    displayName: String,
    email: String,
    isDeveloper: Boolean,
    developerConfig: DeveloperConfig?,
    userProfile: UserProfile?,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenMyProfile: () -> Unit,
    onOpenDeveloperInbox: () -> Unit,
    onOpenDeveloperSettings: () -> Unit,
    onOpenAddDeveloperGame: () -> Unit,
    onOpenSupportChats: () -> Unit,
    onOpenNewDeveloperMessage: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
    unreadInboxCount: Int
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current
    val palette = ZavioTheme.colors

    val devName = developerConfig.resolvedDeveloperName(strings.isArabic)
    val storeTitle = developerConfig.resolvedStoreTitle()
    val storeUrl = developerConfig.resolvedStoreUrl()
    val whatsapp = developerConfig.resolvedWhatsappNumber()
    val facebookUrl = developerConfig.resolvedFacebookUrl()
    val instagramUrl = developerConfig.resolvedInstagramUrl()
    val tiktokUrl = developerConfig.resolvedTiktokUrl()
    val twitterUrl = developerConfig.resolvedTwitterUrl()
    val instapayUrl = developerConfig.resolvedInstapayUrl()

    var devExpanded by remember { mutableStateOf(false) }
    var activeLegalDialog by remember { mutableStateOf<String?>(null) }
    var showAboutAppDialog by remember { mutableStateOf(false) }
    var showOfficialAccountsDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Minimal centered header matching reference settings mockup
        FrostedStickyHeader(showBottomDivider = false) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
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
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. User Profile Entry Card -> opens full User Profile Showcase page
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenMyProfile)
                        .testTag("open_my_profile_button"),
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        UserAvatarCircle(
                            photoBase64 = userProfile?.photoBase64.orEmpty(),
                            isDeveloper = isDeveloper,
                            contentDescription = displayName,
                            size = 54.dp
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = displayName.ifBlank { if (isDeveloper) devName else "Player" },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = userProfile?.bio?.takeIf { it.isNotBlank() }
                                ?: email.ifBlank {
                                    if (isDeveloper) strings.accountRoleDeveloper else strings.accountRoleGamer
                                }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = strings.myProfileTitle,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // 2. Preferences & Direct Chats Group (Dark Mode Switch, Language, My Chats with Developer)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Dark Mode toggle switch (high-contrast Light Mode track)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { onThemeChange(!isDarkTheme) }
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                                .testTag("theme_dark_switch"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DarkMode,
                                contentDescription = strings.darkModeLabel,
                                tint = palette.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = strings.darkModeLabel,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = isDarkTheme,
                                onCheckedChange = onThemeChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EmeraldPulse,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = if (palette.isDark) palette.surfaceElevated else Color(0xFFCBD5E1),
                                    uncheckedBorderColor = if (palette.isDark) palette.borderDim else Color(0xFF94A3B8)
                                )
                            )
                        }

                        SettingsRowDivider()

                        // Language row
                        SettingsMenuRow(
                            icon = Icons.Rounded.Language,
                            iconTint = palette.textSecondary,
                            title = strings.languageSection,
                            trailingValue = if (currentLanguage == AppLanguage.ARABIC) strings.arabicLabel else strings.englishLabel,
                            onClick = {
                                val next = if (currentLanguage == AppLanguage.ARABIC) {
                                    AppLanguage.ENGLISH
                                } else {
                                    AppLanguage.ARABIC
                                }
                                onLanguageChange(next)
                            },
                            modifier = Modifier.testTag("profile_language_toggle")
                        )

                        SettingsRowDivider()

                        // Official Accounts Hub row (WhatsApp, Facebook, Instagram, TikTok, X, Store)
                        SettingsMenuRow(
                            icon = Icons.Rounded.Public,
                            iconTint = ElectricCyan,
                            title = if (strings.isArabic) "حساباتنا الرسمية" else "Our Official Accounts",
                            onClick = { showOfficialAccountsDialog = true },
                            modifier = Modifier.testTag("settings_official_accounts_row")
                        )

                        SettingsRowDivider()

                        // Outside on main Settings hub: My Chats with Developer (or Developer Tools for Dev)
                        if (isDeveloper) {
                            SettingsMenuRow(
                                icon = Icons.Rounded.Inbox,
                                iconTint = SunsetAmber,
                                title = strings.openDeveloperInbox,
                                badgeText = if (unreadInboxCount > 0) unreadInboxCount.toString() else "DEV",
                                badgeBg = SunsetAmber.copy(alpha = 0.20f),
                                badgeTextColor = SunsetAmber,
                                onClick = onOpenDeveloperInbox
                            )
                            SettingsRowDivider()
                            SettingsMenuRow(
                                icon = Icons.Rounded.AddCircleOutline,
                                iconTint = EmeraldPulse,
                                title = strings.addGameBtn,
                                badgeText = "AI",
                                badgeBg = CyberViolet.copy(alpha = 0.18f),
                                badgeTextColor = CyberViolet,
                                onClick = onOpenAddDeveloperGame,
                                modifier = Modifier.testTag("open_add_developer_game_button")
                            )
                            SettingsRowDivider()
                            SettingsMenuRow(
                                icon = Icons.Rounded.Edit,
                                iconTint = palette.accentBlue,
                                title = if (strings.isArabic) "إعدادات المطور والحسابات الرسمية" else "Developer & Official Accounts",
                                onClick = onOpenDeveloperSettings,
                                modifier = Modifier.testTag("open_edit_developer_button")
                            )
                        } else {
                            SettingsMenuRow(
                                icon = Icons.Rounded.Forum,
                                iconTint = palette.accentBlue,
                                title = strings.supportTicketsTitle,
                                onClick = onOpenSupportChats,
                                modifier = Modifier.testTag("settings_my_chats_row")
                            )
                        }
                    }
                }

                // 3. Legal & Compact App Info / Copyright Row (details hidden until tapped)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_info_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsMenuRow(
                            icon = Icons.Rounded.Info,
                            iconTint = palette.textSecondary,
                            title = strings.termsLinkText,
                            onClick = { activeLegalDialog = "terms" }
                        )
                        SettingsRowDivider()
                        SettingsMenuRow(
                            icon = Icons.Rounded.Shield,
                            iconTint = palette.textSecondary,
                            title = strings.privacyLinkText,
                            onClick = { activeLegalDialog = "privacy" }
                        )
                        SettingsRowDivider()
                        SettingsMenuRow(
                            icon = Icons.Rounded.Copyright,
                            iconTint = palette.textSecondary,
                            title = if (strings.isArabic) "ZAVIO • الحقوق ومعلومات التطبيق" else "ZAVIO • Copyright & App Info",
                            onClick = { showAboutAppDialog = true },
                            modifier = Modifier.testTag("about_app_info_btn")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 4. Official Developer Profile — positioned directly ABOVE Sign Out
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { devExpanded = !devExpanded }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("official_dev_collapsible_header"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(
                                    1.75.dp,
                                    Brush.linearGradient(listOf(SunsetAmber, ElectricCyan)),
                                    CircleShape
                                )
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_developer_avatar),
                                contentDescription = devName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .scale(1.08f)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = devName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SunsetAmber,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = strings.accountRoleDeveloper,
                                    tint = palette.accentBlue,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Text(
                                text = strings.accountRoleDeveloper,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Icon(
                            imageVector = if (devExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = devExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .testTag("official_dev_expanded_card"),
                            shape = RoundedCornerShape(22.dp),
                            color = palette.surfaceCard,
                            border = BorderStroke(0.75.dp, palette.borderDim)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Row 1: WhatsApp, Facebook, Instagram
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    DeveloperSocialIconTile(
                                        label = if (strings.isArabic) "واتساب" else "WhatsApp",
                                        accent = Color(0xFF25D366),
                                        onClick = { DeviceAnalyzer.openWhatsAppChat(context, whatsapp, "") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("dev_social_whatsapp_btn")
                                    ) {
                                        WhatsAppBrandIcon(size = 36.dp)
                                    }

                                    DeveloperSocialIconTile(
                                        label = strings.facebookLabel,
                                        accent = Color(0xFF1877F2),
                                        onClick = { DeviceAnalyzer.openExternalUrl(context, facebookUrl) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("dev_social_facebook_btn")
                                    ) {
                                        FacebookBrandIcon(size = 36.dp)
                                    }

                                    DeveloperSocialIconTile(
                                        label = strings.instagramLabel,
                                        accent = Color(0xFFE1306C),
                                        onClick = { DeviceAnalyzer.openExternalUrl(context, instagramUrl) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("dev_social_instagram_btn")
                                    ) {
                                        InstagramBrandIcon(size = 36.dp)
                                    }
                                }

                                // Row 2: TikTok & X (Twitter)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    DeveloperSocialIconTile(
                                        label = if (strings.isArabic) "تيك توك" else "TikTok",
                                        accent = Color(0xFF25F4EE),
                                        onClick = { DeviceAnalyzer.openExternalUrl(context, tiktokUrl) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("dev_social_tiktok_btn")
                                    ) {
                                        TikTokBrandIcon(size = 36.dp)
                                    }

                                    DeveloperSocialIconTile(
                                        label = if (strings.isArabic) "إكس (تويتر)" else "X (Twitter)",
                                        accent = if (palette.isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                                        onClick = { DeviceAnalyzer.openExternalUrl(context, twitterUrl) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("dev_social_twitter_btn")
                                    ) {
                                        TwitterXBrandIcon(size = 36.dp)
                                    }
                                }

                                HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)

                                // Support Developer (authentic Heart + $) & Message Developer actions
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = NeonRose.copy(alpha = if (palette.isDark) 0.16f else 0.11f),
                                        border = BorderStroke(0.9.dp, NeonRose.copy(alpha = 0.38f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { DeviceAnalyzer.openExternalUrl(context, instapayUrl) }
                                            .testTag("dev_support_heart_dollar_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            SupportHeartDollarIcon(
                                                heartColor = NeonRose,
                                                dollarColor = Color.White,
                                                size = 24.dp
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = strings.supportDeveloperLabel,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (!isDeveloper) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = palette.accentBlue.copy(alpha = if (palette.isDark) 0.16f else 0.11f),
                                            border = BorderStroke(0.9.dp, palette.accentBlue.copy(alpha = 0.38f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable(onClick = onOpenNewDeveloperMessage)
                                                .testTag("profile_message_developer_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                MessageDeveloperIcon(
                                                    accent = palette.accentBlue,
                                                    size = 22.dp
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = strings.msgDeveloperAction,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = palette.textPrimary,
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

                Spacer(modifier = Modifier.height(6.dp))

                // 5. High-Contrast Sign Out Pill Button — anchored at the very bottom
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(27.dp))
                        .clickable(onClick = onSignOut)
                        .testTag("sign_out_button"),
                    shape = RoundedCornerShape(27.dp),
                    color = if (palette.isDark) Color.White else Color(0xFF141824)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = strings.signOutLabel,
                            tint = Color(0xFFD93848),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = strings.signOutLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFD93848)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showAboutAppDialog) {
        AlertDialog(
            onDismissRequest = { showAboutAppDialog = false },
            containerColor = palette.surfaceCard,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = palette.accentBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = strings.aboutAppTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.borderDim)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.appVersionLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • 2026",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.accentBlue,
                                modifier = Modifier.testTag("app_version_badge")
                            )
                        }
                    }
                    Text(
                        text = strings.aboutAppSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = strings.copyrightNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showAboutAppDialog = false },
                    modifier = Modifier.testTag("about_app_dialog_close_btn")
                ) {
                    Text(
                        text = strings.closeLabel,
                        color = palette.accentBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    if (activeLegalDialog != null) {
        IllustratedLegalPolicyDialog(
            isTerms = activeLegalDialog == "terms",
            onDismiss = { activeLegalDialog = null }
        )
    }

    if (showOfficialAccountsDialog) {
        OfficialAccountsModalDialog(
            storeTitle = storeTitle,
            storeUrl = storeUrl,
            whatsapp = whatsapp,
            facebookUrl = facebookUrl,
            instagramUrl = instagramUrl,
            tiktokUrl = tiktokUrl,
            twitterUrl = twitterUrl,
            isDeveloper = isDeveloper,
            onEditLinks = {
                showOfficialAccountsDialog = false
                onOpenDeveloperSettings()
            },
            onDismiss = { showOfficialAccountsDialog = false }
        )
    }
}

@Composable
private fun OfficialAccountsModalDialog(
    storeTitle: String,
    storeUrl: String,
    whatsapp: String,
    facebookUrl: String,
    instagramUrl: String,
    tiktokUrl: String,
    twitterUrl: String,
    isDeveloper: Boolean,
    onEditLinks: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val isAr = strings.isArabic

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 500.dp)
                .testTag("official_accounts_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = palette.surfaceCard,
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = if (palette.isDark) 0.36f else 0.28f)),
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(ElectricCyan.copy(alpha = 0.22f), CyberViolet.copy(alpha = 0.22f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isAr) "حساباتنا الرسمية" else "Our Official Accounts",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (isAr) "تابعنا وتواصل معنا مباشرة" else "Follow & connect with us officially",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeLabel,
                            tint = palette.textSecondary
                        )
                    }
                }

                // Grid Row 1: WhatsApp, Facebook, Instagram
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DeveloperSocialIconTile(
                        label = if (isAr) "واتساب" else "WhatsApp",
                        accent = Color(0xFF25D366),
                        onClick = { DeviceAnalyzer.openWhatsAppChat(context, whatsapp, "") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("official_accounts_whatsapp")
                    ) {
                        WhatsAppBrandIcon(size = 38.dp)
                    }
                    DeveloperSocialIconTile(
                        label = strings.facebookLabel,
                        accent = Color(0xFF1877F2),
                        onClick = { DeviceAnalyzer.openExternalUrl(context, facebookUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("official_accounts_facebook")
                    ) {
                        FacebookBrandIcon(size = 38.dp)
                    }
                    DeveloperSocialIconTile(
                        label = strings.instagramLabel,
                        accent = Color(0xFFE1306C),
                        onClick = { DeviceAnalyzer.openExternalUrl(context, instagramUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("official_accounts_instagram")
                    ) {
                        InstagramBrandIcon(size = 38.dp)
                    }
                }

                // Grid Row 2: TikTok, X (Twitter), Official Store
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DeveloperSocialIconTile(
                        label = if (isAr) "تيك توك" else "TikTok",
                        accent = Color(0xFF25F4EE),
                        onClick = { DeviceAnalyzer.openExternalUrl(context, tiktokUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("official_accounts_tiktok")
                    ) {
                        TikTokBrandIcon(size = 38.dp)
                    }
                    DeveloperSocialIconTile(
                        label = if (isAr) "إكس (X)" else "X (Twitter)",
                        accent = if (palette.isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                        onClick = { DeviceAnalyzer.openExternalUrl(context, twitterUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("official_accounts_twitter")
                    ) {
                        TwitterXBrandIcon(size = 38.dp)
                    }
                    DeveloperSocialIconTile(
                        label = storeTitle.take(14),
                        accent = SunsetAmber,
                        onClick = { DeviceAnalyzer.openExternalUrl(context, storeUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("official_accounts_store")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(SunsetAmber, Color(0xFFF97316)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = storeTitle,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                if (isDeveloper) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.accentBlue.copy(alpha = 0.14f),
                        border = BorderStroke(0.85.dp, palette.accentBlue.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onEditLinks)
                            .testTag("official_accounts_edit_dev_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = palette.accentBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isAr) "تعديل روابط الحسابات (وضع المطور)" else "Edit Account Links (Developer Mode)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.accentBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeveloperSocialIconTile(
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    val palette = ZavioTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = if (palette.isDark) 0.14f else 0.09f),
        border = BorderStroke(0.85.dp, accent.copy(alpha = if (palette.isDark) 0.34f else 0.25f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Authentic WhatsApp green speech-bubble + phone handset vector icon. */
@Composable
private fun WhatsAppBrandIcon(size: Dp = 36.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val r = w * 0.48f
        val cx = w * 0.5f
        val cy = h * 0.48f

        // Official WhatsApp green circle
        drawCircle(
            color = Color(0xFF25D366),
            radius = r,
            center = Offset(cx, cy)
        )
        // Speech bubble bottom-left tail
        val tail = Path().apply {
            moveTo(w * 0.17f, h * 0.72f)
            lineTo(w * 0.09f, h * 0.94f)
            lineTo(w * 0.33f, h * 0.86f)
            close()
        }
        drawPath(path = tail, color = Color(0xFF25D366))

        // Crisp white inner ring outline
        drawCircle(
            color = Color.White,
            radius = w * 0.36f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.065f)
        )
        // Inner tail cutout
        val innerTail = Path().apply {
            moveTo(w * 0.21f, h * 0.71f)
            lineTo(w * 0.16f, h * 0.85f)
            lineTo(w * 0.31f, h * 0.80f)
            close()
        }
        drawPath(path = innerTail, color = Color.White)

        // Authentic curved phone handset silhouette
        val handset = Path().apply {
            moveTo(w * 0.38f, h * 0.33f)
            quadraticTo(w * 0.33f, h * 0.37f, w * 0.35f, h * 0.45f)
            cubicTo(w * 0.39f, h * 0.56f, w * 0.47f, h * 0.63f, w * 0.58f, h * 0.65f)
            quadraticTo(w * 0.65f, h * 0.66f, w * 0.68f, h * 0.60f)
            lineTo(w * 0.64f, h * 0.54f)
            quadraticTo(w * 0.61f, h * 0.52f, w * 0.58f, h * 0.55f)
            quadraticTo(w * 0.52f, h * 0.53f, w * 0.47f, h * 0.46f)
            quadraticTo(w * 0.49f, h * 0.43f, w * 0.47f, h * 0.40f)
            lineTo(w * 0.42f, h * 0.33f)
            close()
        }
        drawPath(path = handset, color = Color.White)
    }
}

/** Authentic Facebook solid blue circular badge with crisp bottom-anchored 'f' glyph. */
@Composable
private fun FacebookBrandIcon(size: Dp = 36.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(
            color = Color(0xFF1877F2),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
        val fPath = Path().apply {
            // Vertical stem curving right at top
            moveTo(w * 0.54f, h * 0.96f)
            lineTo(w * 0.54f, h * 0.58f)
            lineTo(w * 0.67f, h * 0.58f)
            lineTo(w * 0.69f, h * 0.45f)
            lineTo(w * 0.54f, h * 0.45f)
            lineTo(w * 0.54f, h * 0.36f)
            quadraticTo(w * 0.54f, h * 0.30f, w * 0.61f, h * 0.30f)
            lineTo(w * 0.70f, h * 0.30f)
            lineTo(w * 0.70f, h * 0.18f)
            quadraticTo(w * 0.64f, h * 0.17f, w * 0.57f, h * 0.17f)
            quadraticTo(w * 0.41f, h * 0.17f, w * 0.41f, h * 0.34f)
            lineTo(w * 0.41f, h * 0.45f)
            lineTo(w * 0.31f, h * 0.45f)
            lineTo(w * 0.31f, h * 0.58f)
            lineTo(w * 0.41f, h * 0.58f)
            lineTo(w * 0.41f, h * 0.96f)
            close()
        }
        drawPath(path = fPath, color = Color.White)
    }
}

/** Authentic Instagram multi-color gradient rounded square camera glyph. */
@Composable
private fun InstagramBrandIcon(size: Dp = 36.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val grad = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFEDA75),
                Color(0xFFFA7E1E),
                Color(0xFFD62976),
                Color(0xFF962FBF),
                Color(0xFF4F5BD5)
            ),
            start = Offset(0f, h),
            end = Offset(w, 0f)
        )
        drawRoundRect(
            brush = grad,
            topLeft = Offset(w * 0.04f, h * 0.04f),
            size = Size(w * 0.92f, h * 0.92f),
            cornerRadius = CornerRadius(w * 0.27f, w * 0.27f)
        )
        // Outer white camera frame
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.21f, h * 0.21f),
            size = Size(w * 0.58f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = Stroke(width = w * 0.068f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Center lens circle
        drawCircle(
            color = Color.White,
            radius = w * 0.145f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = w * 0.068f)
        )
        // Top-right flash dot
        drawCircle(
            color = Color.White,
            radius = w * 0.045f,
            center = Offset(w * 0.67f, h * 0.33f)
        )
    }
}

/** Authentic TikTok rounded black badge with layered cyan/magenta/white musical note glyph. */
@Composable
private fun TikTokBrandIcon(size: Dp = 36.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        drawRoundRect(
            color = Color(0xFF0A0A0E),
            topLeft = Offset(w * 0.04f, h * 0.04f),
            size = Size(w * 0.92f, h * 0.92f),
            cornerRadius = CornerRadius(w * 0.27f, w * 0.27f)
        )

        fun drawNote(dx: Float, dy: Float, color: Color) {
            val strokeW = w * 0.115f
            val stemX = w * 0.56f + dx
            val loopCx = w * 0.43f + dx
            val loopCy = h * 0.65f + dy
            val loopR = w * 0.13f

            // Bottom curved note bowl
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 275f,
                useCenter = false,
                topLeft = Offset(loopCx - loopR, loopCy - loopR),
                size = Size(loopR * 2f, loopR * 2f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            // Vertical stem
            drawLine(
                color = color,
                start = Offset(stemX, loopCy),
                end = Offset(stemX, h * 0.24f + dy),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            // Top right flag curve
            val flag = Path().apply {
                moveTo(stemX, h * 0.24f + dy)
                quadraticTo(
                    w * 0.60f + dx,
                    h * 0.39f + dy,
                    w * 0.74f + dx,
                    h * 0.40f + dy
                )
            }
            drawPath(
                path = flag,
                color = color,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }

        // Cyan offset (top-left) + Pink/Red offset (bottom-right) + Crisp white center
        drawNote(-w * 0.035f, -h * 0.025f, Color(0xFF25F4EE))
        drawNote(w * 0.035f, h * 0.025f, Color(0xFFFE2C55))
        drawNote(0f, 0f, Color.White)
    }
}

/** Authentic X (Twitter) sleek monochrome badge with geometric crisp X emblem. */
@Composable
private fun TwitterXBrandIcon(size: Dp = 36.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        drawRoundRect(
            color = Color(0xFF0B0D12),
            topLeft = Offset(w * 0.04f, h * 0.04f),
            size = Size(w * 0.92f, h * 0.92f),
            cornerRadius = CornerRadius(w * 0.27f, w * 0.27f)
        )

        // Left-to-right double diagonal bar (hollow outline style of X)
        val mainBar = Path().apply {
            moveTo(w * 0.24f, h * 0.24f)
            lineTo(w * 0.38f, h * 0.24f)
            lineTo(w * 0.76f, h * 0.76f)
            lineTo(w * 0.62f, h * 0.76f)
            close()
        }
        drawPath(path = mainBar, color = Color.White)

        // Crossing thin diagonal stroke (top-right to bottom-left)
        drawLine(
            color = Color.White,
            start = Offset(w * 0.72f, h * 0.25f),
            end = Offset(w * 0.26f, h * 0.75f),
            strokeWidth = w * 0.075f,
            cap = StrokeCap.Square
        )
    }
}

/** Polished custom Support Developer heart + dollar emblem. */
@Composable
private fun SupportHeartDollarIcon(
    heartColor: Color,
    dollarColor: Color,
    size: Dp = 24.dp
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val heart = Path().apply {
                moveTo(w * 0.5f, h * 0.88f)
                cubicTo(w * 0.12f, h * 0.64f, w * 0.04f, h * 0.32f, w * 0.26f, h * 0.18f)
                cubicTo(w * 0.39f, h * 0.10f, w * 0.48f, h * 0.20f, w * 0.5f, h * 0.28f)
                cubicTo(w * 0.52f, h * 0.20f, w * 0.61f, h * 0.10f, w * 0.74f, h * 0.18f)
                cubicTo(w * 0.96f, h * 0.32f, w * 0.88f, h * 0.64f, w * 0.5f, h * 0.88f)
                close()
            }
            drawPath(
                path = heart,
                brush = Brush.linearGradient(
                    listOf(heartColor, Color(0xFFFF6B8B))
                )
            )
        }
        Text(
            text = "$",
            color = dollarColor,
            fontSize = (size.value * 0.46f).sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.offset(y = (-0.5).dp)
        )
    }
}

/** Clean custom Message Developer direct chat bubble icon. */
@Composable
private fun MessageDeveloperIcon(
    accent: Color,
    size: Dp = 22.dp
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.Chat,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun SettingsRowDivider() {
    val palette = ZavioTheme.colors
    HorizontalDivider(
        modifier = Modifier.padding(start = 54.dp, end = 16.dp),
        thickness = 0.5.dp,
        color = palette.borderDim
    )
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    trailingValue: String? = null,
    badgeText: String? = null,
    badgeBg: Color? = null,
    badgeTextColor: Color? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!trailingValue.isNullOrBlank()) {
            Text(
                text = trailingValue,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
                maxLines = 1
            )
        }
        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = badgeBg ?: palette.surfaceElevated
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = badgeTextColor ?: palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
