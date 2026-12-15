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
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DeveloperConfig
import com.example.data.model.GameDossier
import com.example.data.model.UserProfile
import com.example.data.model.resolvedDeveloperName
import com.example.data.model.resolvedFacebookUrl
import com.example.data.model.resolvedInstagramUrl
import com.example.data.model.resolvedInstapayUrl
import com.example.data.model.resolvedWhatsappNumber
import com.example.i18n.AppLanguage
import com.example.i18n.CreatorRegion
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.FrostedStickyHeader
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
        currentlyPlayingGameIds: List<String>,
        onDone: () -> Unit
    ) -> Unit = { _, region, _, _, _, _, _, done ->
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
    onRefreshDeveloperAccess: () -> Unit = {}
) {
    var subPage by remember { mutableStateOf(ProfileSubPage.HUB) }

    BackHandler(enabled = subPage != ProfileSubPage.HUB) {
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
                initialRegion = creatorRegion,
                initialPlatforms = userProfile?.favoritePlatforms.orEmpty().ifEmpty { listOf("ANDROID", "PC") },
                initialGenres = userProfile?.favoriteGenres.orEmpty().ifEmpty { listOf("Strategy", "Action RPG") },
                initialPlayingGameIds = userProfile?.currentlyPlayingGameIds.orEmpty(),
                allGames = allGames,
                isDeveloper = isDeveloper,
                onSave = { newName, newRegion, platforms, genres, bio, photoB64, playingIds ->
                    onUpdateAccount(newName, newRegion, platforms, genres, bio, photoB64, playingIds) {
                        subPage = ProfileSubPage.MY_PROFILE
                    }
                },
                onBack = { subPage = ProfileSubPage.MY_PROFILE }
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
    val whatsapp = developerConfig.resolvedWhatsappNumber()
    val facebookUrl = developerConfig.resolvedFacebookUrl()
    val instagramUrl = developerConfig.resolvedInstagramUrl()
    val instapayUrl = developerConfig.resolvedInstapayUrl()

    var devExpanded by remember { mutableStateOf(false) }
    var activeLegalDialog by remember { mutableStateOf<String?>(null) }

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

                // 2. Frameless Official Developer Row ("عبد الله مصطفى" in developer accent color, NO outer box/frame!)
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
                                .size(44.dp)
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

                        Row(
                            modifier = Modifier.weight(1f),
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
                                tint = ElectricCyan,
                                modifier = Modifier.size(17.dp)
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
                                .padding(top = 6.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = palette.surfaceCard,
                            border = BorderStroke(0.75.dp, palette.borderDim)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (!isDeveloper) {
                                    SettingsMenuRow(
                                        icon = Icons.Rounded.BugReport,
                                        iconTint = ElectricCyan,
                                        title = strings.msgDeveloperAction,
                                        onClick = onOpenNewDeveloperMessage,
                                        modifier = Modifier.testTag("profile_message_developer_button")
                                    )
                                    SettingsRowDivider()
                                }
                                SettingsMenuRow(
                                    icon = Icons.Rounded.Chat,
                                    iconTint = EmeraldPulse,
                                    title = strings.chatOnWhatsapp,
                                    onClick = { DeviceAnalyzer.openWhatsAppChat(context, whatsapp, "") }
                                )
                                SettingsRowDivider()
                                SettingsMenuRow(
                                    icon = Icons.Rounded.Public,
                                    iconTint = Color(0xFF4C8DFF),
                                    title = strings.facebookLabel,
                                    onClick = { DeviceAnalyzer.openExternalUrl(context, facebookUrl) }
                                )
                                SettingsRowDivider()
                                SettingsMenuRow(
                                    icon = Icons.Rounded.CameraAlt,
                                    iconTint = NeonRose,
                                    title = strings.instagramLabel,
                                    onClick = { DeviceAnalyzer.openExternalUrl(context, instagramUrl) }
                                )
                                SettingsRowDivider()
                                SettingsMenuRow(
                                    icon = Icons.Rounded.Favorite,
                                    iconTint = CyberViolet,
                                    title = strings.supportViaInstapay,
                                    badgeText = "InstaPay",
                                    badgeBg = CyberViolet.copy(alpha = 0.16f),
                                    badgeTextColor = CyberViolet,
                                    onClick = { DeviceAnalyzer.openExternalUrl(context, instapayUrl) }
                                )
                            }
                        }
                    }
                }

                // 3. Preferences & Direct Chats Group (Dark Mode Switch, Language, My Chats with Developer)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Dark Mode toggle switch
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
                                    uncheckedTrackColor = palette.surfaceElevated,
                                    uncheckedBorderColor = palette.borderDim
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
                                iconTint = ElectricCyan,
                                title = strings.editDeveloperStore,
                                onClick = onOpenDeveloperSettings,
                                modifier = Modifier.testTag("open_edit_developer_button")
                            )
                        } else {
                            SettingsMenuRow(
                                icon = Icons.Rounded.Forum,
                                iconTint = ElectricCyan,
                                title = strings.supportTicketsTitle,
                                onClick = onOpenSupportChats,
                                modifier = Modifier.testTag("settings_my_chats_row")
                            )
                        }
                    }
                }

                // 4. Legal & Info Group (Terms of Service, Privacy Policy)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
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
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 5. High-Contrast Bottom Sign Out Pill Button (matching reference mockup)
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

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (activeLegalDialog != null) {
        val isTerms = activeLegalDialog == "terms"
        AlertDialog(
            onDismissRequest = { activeLegalDialog = null },
            containerColor = palette.surfaceCard,
            title = {
                Text(
                    text = if (isTerms) strings.termsLinkText else strings.privacyLinkText,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = if (isTerms) strings.termsModalBody else strings.privacyModalBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { activeLegalDialog = null }) {
                    Text(
                        text = strings.closeLabel,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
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
