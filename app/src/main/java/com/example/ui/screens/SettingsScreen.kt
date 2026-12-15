package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DeveloperConfig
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
import com.example.ui.components.GlassPageHeader
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.util.DeviceAnalyzer

private enum class ProfileSubPage {
    HUB, EDIT_ACCOUNT
}

@Composable
fun SettingsScreen(
    displayName: String,
    email: String,
    isDeveloper: Boolean,
    developerConfig: DeveloperConfig?,
    creatorRegion: CreatorRegion,
    userProfile: UserProfile? = null,
    isDarkTheme: Boolean = true,
    onThemeChange: (Boolean) -> Unit = {},
    onLanguageChange: (AppLanguage) -> Unit,
    onRegionChange: (CreatorRegion) -> Unit,
    onUpdateAccount: (
        displayName: String,
        region: CreatorRegion,
        platforms: List<String>,
        genres: List<String>,
        onDone: () -> Unit
    ) -> Unit = { _, region, _, _, done ->
        onRegionChange(region)
        done()
    },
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
        subPage = ProfileSubPage.HUB
    }

    AnimatedContent(
        targetState = subPage,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "profile_subpages"
    ) { page ->
        when (page) {
            ProfileSubPage.HUB -> ProfileHubPage(
                displayName = displayName,
                email = email,
                isDeveloper = isDeveloper,
                developerConfig = developerConfig,
                creatorRegion = creatorRegion,
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange,
                onLanguageChange = onLanguageChange,
                onOpenEditAccount = { subPage = ProfileSubPage.EDIT_ACCOUNT },
                onOpenDeveloperInbox = onOpenDeveloperInbox,
                onOpenDeveloperSettings = onOpenDeveloperSettings,
                onOpenAddDeveloperGame = onOpenAddDeveloperGame,
                onOpenSupportChats = onOpenSupportChats,
                onOpenNewDeveloperMessage = onOpenNewDeveloperMessage,
                onRefreshDeveloperAccess = onRefreshDeveloperAccess,
                onSignOut = onSignOut,
                onBack = onBack,
                unreadInboxCount = unreadInboxCount
            )

            ProfileSubPage.EDIT_ACCOUNT -> EditAccountSubPage(
                initialName = displayName,
                initialRegion = creatorRegion,
                initialPlatforms = userProfile?.favoritePlatforms.orEmpty().ifEmpty { listOf("ANDROID", "PC") },
                initialGenres = userProfile?.favoriteGenres.orEmpty().ifEmpty { listOf("Strategy", "Action RPG") },
                onSave = { newName, newRegion, platforms, genres ->
                    onUpdateAccount(newName, newRegion, platforms, genres) {
                        subPage = ProfileSubPage.HUB
                    }
                },
                onBack = { subPage = ProfileSubPage.HUB }
            )
        }
    }
}

@Composable
private fun ProfileHubPage(
    displayName: String,
    email: String,
    isDeveloper: Boolean,
    developerConfig: DeveloperConfig?,
    creatorRegion: CreatorRegion,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenEditAccount: () -> Unit,
    onOpenDeveloperInbox: () -> Unit,
    onOpenDeveloperSettings: () -> Unit,
    onOpenAddDeveloperGame: () -> Unit,
    onOpenSupportChats: () -> Unit,
    onOpenNewDeveloperMessage: () -> Unit,
    onRefreshDeveloperAccess: () -> Unit,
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

    Column(modifier = Modifier.fillMaxSize()) {
        GlassPageHeader(
            title = strings.settingsTitle,
            onBack = onBack,
            backContentDescription = strings.backLabel
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Account Identity + Navigation Sub-Pages Menu
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenEditAccount)
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = displayName.ifBlank { if (isDeveloper) devName else "Player" },
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (email.isNotBlank()) {
                                    Text(
                                        text = email,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (isDeveloper) {
                                        EmeraldPulse.copy(alpha = 0.16f)
                                    } else {
                                        ElectricCyan.copy(alpha = 0.14f)
                                    },
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .clip(CircleShape)
                                        .clickable(onClick = onRefreshDeveloperAccess)
                                        .testTag("verify_developer_access_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = null,
                                            tint = if (isDeveloper) EmeraldPulse else ElectricCyan,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (isDeveloper) {
                                                strings.accountRoleDeveloper
                                            } else {
                                                strings.accountRoleGamer
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = palette.textPrimary
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = strings.verifyDevAccessBtn,
                                            tint = palette.textSecondary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .border(
                                        2.dp,
                                        Brush.linearGradient(listOf(SunsetAmber, NeonRose, CyberViolet)),
                                        CircleShape
                                    )
                                    .background(palette.surfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDeveloper) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_developer_avatar),
                                        contentDescription = devName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .scale(1.08f)
                                    )
                                } else {
                                    ZavioMoodMascot(
                                        mood = ZavioMood.STARGAZER,
                                        size = 42.dp
                                    )
                                }
                            }
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)

                        // Edit Account Page Entry
                        val regionBadge = when (creatorRegion) {
                            CreatorRegion.ARAB -> strings.regionArab
                            CreatorRegion.GLOBAL -> strings.regionGlobal
                            CreatorRegion.BOTH -> strings.regionBoth
                        }
                        MenuActionRow(
                            icon = Icons.Rounded.ManageAccounts,
                            iconTint = CyberViolet,
                            title = strings.editAccountTitle,
                            badgeText = regionBadge,
                            badgeBg = CyberViolet.copy(alpha = 0.16f),
                            badgeTextColor = CyberViolet,
                            onClick = onOpenEditAccount,
                            modifier = Modifier.testTag("open_edit_account_button")
                        )

                        if (isDeveloper) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 56.dp),
                                thickness = 0.5.dp,
                                color = palette.borderDim
                            )
                            MenuActionRow(
                                icon = Icons.Rounded.Inbox,
                                iconTint = SunsetAmber,
                                title = strings.openDeveloperInbox,
                                badgeText = if (unreadInboxCount > 0) unreadInboxCount.toString() else "DEV",
                                badgeBg = SunsetAmber.copy(alpha = 0.22f),
                                badgeTextColor = SunsetAmber,
                                onClick = onOpenDeveloperInbox
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 56.dp),
                                thickness = 0.5.dp,
                                color = palette.borderDim
                            )
                            MenuActionRow(
                                icon = Icons.Rounded.AddCircleOutline,
                                iconTint = EmeraldPulse,
                                title = strings.addGameBtn,
                                badgeText = "AI",
                                badgeBg = CyberViolet.copy(alpha = 0.18f),
                                badgeTextColor = CyberViolet,
                                onClick = onOpenAddDeveloperGame,
                                modifier = Modifier.testTag("open_add_developer_game_button")
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 56.dp),
                                thickness = 0.5.dp,
                                color = palette.borderDim
                            )
                            MenuActionRow(
                                icon = Icons.Rounded.Edit,
                                iconTint = ElectricCyan,
                                title = strings.editDeveloperStore,
                                onClick = onOpenDeveloperSettings,
                                modifier = Modifier.testTag("open_edit_developer_button")
                            )
                        } else {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 56.dp),
                                thickness = 0.5.dp,
                                color = palette.borderDim
                            )

                            MenuActionRow(
                                icon = Icons.Rounded.Forum,
                                iconTint = ElectricCyan,
                                title = strings.supportTicketsTitle,
                                badgeText = "+",
                                badgeBg = palette.surfaceElevated,
                                badgeTextColor = palette.textPrimary,
                                onClick = onOpenSupportChats
                            )
                        }
                    }
                }

                // 2. Appearance (Dark & Light Mode) & Single Tap Language Toggle
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Single-Tap Icon-Only Language Toggle Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    val next = if (currentLanguage == AppLanguage.ARABIC) {
                                        AppLanguage.ENGLISH
                                    } else {
                                        AppLanguage.ARABIC
                                    }
                                    onLanguageChange(next)
                                }
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                                .testTag("profile_language_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = strings.languageSection,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = CircleShape,
                                color = ElectricCyan.copy(alpha = 0.14f),
                                border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.45f)),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Language,
                                        contentDescription = strings.languageSection,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            thickness = 0.5.dp,
                            color = palette.borderDim
                        )

                        // Explicit Dark Mode & Light Mode Buttons
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = strings.appearanceSection,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = palette.textPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ThemeModeButton(
                                    label = strings.darkModeLabel,
                                    icon = Icons.Rounded.DarkMode,
                                    selected = isDarkTheme,
                                    accent = CyberViolet,
                                    onClick = { onThemeChange(true) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("theme_dark_button")
                                )
                                ThemeModeButton(
                                    label = strings.lightModeLabel,
                                    icon = Icons.Rounded.LightMode,
                                    selected = !isDarkTheme,
                                    accent = SunsetAmber,
                                    onClick = { onThemeChange(false) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("theme_light_button")
                                )
                            }
                        }
                    }
                }

                // 3. Collapsible Official Developer Card (Banner + Avatar + "عبد الله مصطفى" ONLY until tapped!)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clickable { devExpanded = !devExpanded }
                                .testTag("official_dev_collapsible_header")
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_dev_banner),
                                contentDescription = devName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xDA0A0C14),
                                                Color(0x9E0A0C14),
                                                Color(0xCC0A0C14)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .border(
                                            2.dp,
                                            Brush.linearGradient(listOf(EmeraldPulse, ElectricCyan)),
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
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = strings.accountRoleDeveloper,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Icon(
                                    imageVector = if (devExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = devExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (!isDeveloper) {
                                    HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)
                                    MenuActionRow(
                                        icon = Icons.Rounded.BugReport,
                                        iconTint = ElectricCyan,
                                        title = strings.msgDeveloperAction,
                                        onClick = onOpenNewDeveloperMessage,
                                        modifier = Modifier.testTag("profile_message_developer_button")
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 56.dp),
                                        thickness = 0.5.dp,
                                        color = palette.borderDim
                                    )
                                    MenuActionRow(
                                        icon = Icons.Rounded.Forum,
                                        iconTint = ElectricCyan,
                                        title = strings.supportTicketsTitle,
                                        onClick = onOpenSupportChats
                                    )
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 56.dp),
                                    thickness = 0.5.dp,
                                    color = palette.borderDim
                                )
                                MenuActionRow(
                                    icon = Icons.Rounded.Chat,
                                    iconTint = EmeraldPulse,
                                    title = strings.chatOnWhatsapp,
                                    onClick = { DeviceAnalyzer.openWhatsAppChat(context, whatsapp, "") }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 56.dp),
                                    thickness = 0.5.dp,
                                    color = palette.borderDim
                                )
                                MenuActionRow(
                                    icon = Icons.Rounded.Public,
                                    iconTint = Color(0xFF4C8DFF),
                                    title = strings.facebookLabel,
                                    onClick = { DeviceAnalyzer.openExternalUrl(context, facebookUrl) }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 56.dp),
                                    thickness = 0.5.dp,
                                    color = palette.borderDim
                                )
                                MenuActionRow(
                                    icon = Icons.Rounded.CameraAlt,
                                    iconTint = NeonRose,
                                    title = strings.instagramLabel,
                                    onClick = { DeviceAnalyzer.openExternalUrl(context, instagramUrl) }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 56.dp),
                                    thickness = 0.5.dp,
                                    color = palette.borderDim
                                )
                                MenuActionRow(
                                    icon = Icons.Rounded.Favorite,
                                    iconTint = CyberViolet,
                                    title = strings.supportViaInstapay,
                                    badgeText = "InstaPay",
                                    badgeBg = CyberViolet.copy(alpha = 0.18f),
                                    badgeTextColor = CyberViolet,
                                    onClick = { DeviceAnalyzer.openExternalUrl(context, instapayUrl) }
                                )
                            }
                        }
                    }
                }

                // 4. Sign Out Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onSignOut)
                        .testTag("sign_out_button"),
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, NeonRose.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 18.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = strings.signOutLabel,
                            tint = NeonRose,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = strings.signOutLabel,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = NeonRose
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditAccountSubPage(
    initialName: String,
    initialRegion: CreatorRegion,
    initialPlatforms: List<String>,
    initialGenres: List<String>,
    onSave: (String, CreatorRegion, List<String>, List<String>) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    var editedName by remember(initialName) { mutableStateOf(initialName) }
    var editedRegion by remember(initialRegion) { mutableStateOf(initialRegion) }
    val editedPlatforms = remember(initialPlatforms) {
        mutableStateListOf<String>().apply { addAll(initialPlatforms) }
    }
    val editedGenres = remember(initialGenres) {
        mutableStateListOf<String>().apply { addAll(initialGenres) }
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

    Column(modifier = Modifier.fillMaxSize()) {
        GlassPageHeader(
            title = strings.editAccountTitle,
            onBack = onBack,
            backContentDescription = strings.backLabel
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = editedName,
                onValueChange = { editedName = it },
                label = { Text(strings.displayNameLabel) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_account_name_input")
            )

            Text(
                text = strings.creatorRegionSection,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CreatorRegionOptionCard(
                    region = CreatorRegion.ARAB,
                    title = strings.regionArab,
                    subtitle = if (strings.isArabic) "تغطية عربية وخليجية لأشهر صناع المحتوى" else "Top Arab & MENA gaming creators",
                    selected = editedRegion == CreatorRegion.ARAB,
                    onClick = { editedRegion = CreatorRegion.ARAB }
                )
                CreatorRegionOptionCard(
                    region = CreatorRegion.GLOBAL,
                    title = strings.regionGlobal,
                    subtitle = if (strings.isArabic) "أكبر قنوات التحليل والبث العالمية" else "Worldwide esports & global channels",
                    selected = editedRegion == CreatorRegion.GLOBAL,
                    onClick = { editedRegion = CreatorRegion.GLOBAL }
                )
                CreatorRegionOptionCard(
                    region = CreatorRegion.BOTH,
                    title = strings.regionBoth,
                    subtitle = if (strings.isArabic) "مزيج متوازن بين صناع المحتوى العرب والعالميين" else "Best of both Arab & global streams",
                    selected = editedRegion == CreatorRegion.BOTH,
                    onClick = { editedRegion = CreatorRegion.BOTH }
                )
            }

            Text(
                text = if (strings.isArabic) "المنصات المفضلة" else "Preferred Platforms",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )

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
                    val isSel = code in editedPlatforms
                    CompactSegmentChip(
                        label = label,
                        selected = isSel,
                        onClick = {
                            if (isSel && editedPlatforms.size > 1) {
                                editedPlatforms.remove(code)
                            } else if (!isSel) {
                                editedPlatforms.add(code)
                            }
                        }
                    )
                }
            }

            Text(
                text = strings.chooseInterestsTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )

            val genres = listOf(
                "Strategy" to (if (strings.isArabic) "استراتيجية" else "Strategy"),
                "Battle Royale" to (if (strings.isArabic) "باتل رويال" else "Battle Royale"),
                "Action RPG" to (if (strings.isArabic) "أكشن RPG" else "Action RPG"),
                "Tactical Shooter" to (if (strings.isArabic) "تصويب تكتيكي" else "Tactical Shooter"),
                "MOBA / Arena" to (if (strings.isArabic) "موبا وساحات" else "MOBA / Arena"),
                "Open World" to (if (strings.isArabic) "عالم مفتوح" else "Open World"),
                "Metroidvania" to (if (strings.isArabic) "مغامرات وميترويدفينيا" else "Metroidvania")
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                genres.forEach { (code, label) ->
                    val isSel = code in editedGenres
                    CompactSegmentChip(
                        label = label,
                        selected = isSel,
                        onClick = {
                            if (isSel && editedGenres.size > 1) {
                                editedGenres.remove(code)
                            } else if (!isSel) {
                                editedGenres.add(code)
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            GlassPrimaryButton(
                text = strings.saveChangesBtn,
                icon = Icons.Rounded.CheckCircle,
                onClick = {
                    onSave(
                        editedName,
                        editedRegion,
                        editedPlatforms.toList(),
                        editedGenres.toList()
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_account_changes_button")
            )
        }
    }
}

@Composable
private fun ThemeModeButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
    val bg by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.16f) else palette.surfaceElevated,
        label = "theme_btn_bg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) accent else palette.borderDim,
        label = "theme_btn_border"
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(if (selected) 1.5.dp else 0.75.dp, border),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) accent else palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.size(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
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
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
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

@Composable
private fun CompactSegmentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = ZavioTheme.colors
    val bg by animateColorAsState(
        targetValue = if (selected) palette.selectedChipBg else palette.surfaceElevated,
        label = "segment_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) palette.onSelectedChip else palette.textSecondary,
        label = "segment_fg"
    )
    Surface(
        shape = CircleShape,
        color = bg,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
