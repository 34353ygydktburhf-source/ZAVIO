package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DeviceAnalyzer

private val ProfileCardBg = Color(0xFF141620)
private val ProfileDivider = Color(0xFF252838)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    displayName: String,
    email: String,
    isDeveloper: Boolean,
    developerConfig: DeveloperConfig?,
    creatorRegion: CreatorRegion,
    onLanguageChange: (AppLanguage) -> Unit,
    onRegionChange: (CreatorRegion) -> Unit,
    onOpenDeveloperInbox: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
    unreadInboxCount: Int = 0,
    onOpenDeveloperSettings: () -> Unit = {},
    onOpenSupportChats: () -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current
    val devName = developerConfig.resolvedDeveloperName()
    val whatsapp = developerConfig.resolvedWhatsappNumber()
    val facebookUrl = developerConfig.resolvedFacebookUrl()
    val instagramUrl = developerConfig.resolvedInstagramUrl()
    val instapayUrl = developerConfig.resolvedInstapayUrl()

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
                // 1. iOS Grouped Account & Preferences Menu Container
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = ProfileCardBg,
                    border = BorderStroke(0.75.dp, ProfileDivider)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Top Profile Identity Block (name + email on start, accent-ringed avatar on end)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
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
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (email.isNotBlank()) {
                                    Text(
                                        text = email,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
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
                                    modifier = Modifier.padding(top = 4.dp)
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
                                            color = TextPrimary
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
                                        Brush.linearGradient(
                                            listOf(SunsetAmber, NeonRose, CyberViolet)
                                        ),
                                        CircleShape
                                    )
                                    .background(Color(0xFF1D2030)),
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

                        HorizontalDivider(thickness = 0.5.dp, color = ProfileDivider)

                        // Developer Inbox & Store Settings rows (only when signed in as developer)
                        if (isDeveloper) {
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
                                color = ProfileDivider
                            )
                            MenuActionRow(
                                icon = Icons.Rounded.Edit,
                                iconTint = ElectricCyan,
                                title = strings.editDeveloperStore,
                                onClick = onOpenDeveloperSettings
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 56.dp),
                                thickness = 0.5.dp,
                                color = ProfileDivider
                            )
                        }

                        // Support Chats quick row
                        MenuActionRow(
                            icon = Icons.Rounded.Forum,
                            iconTint = ElectricCyan,
                            title = strings.supportTicketsTitle,
                            badgeText = "+",
                            badgeBg = Color(0xFF242736),
                            badgeTextColor = TextPrimary,
                            onClick = onOpenSupportChats
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            thickness = 0.5.dp,
                            color = ProfileDivider
                        )

                        // Language Switcher Row (inline iOS-style pill selector)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = strings.languageSection,
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = strings.languageSection,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CompactSegmentChip(
                                    label = strings.arabicLabel,
                                    selected = currentLanguage == AppLanguage.ARABIC,
                                    onClick = { onLanguageChange(AppLanguage.ARABIC) }
                                )
                                CompactSegmentChip(
                                    label = strings.englishLabel,
                                    selected = currentLanguage == AppLanguage.ENGLISH,
                                    onClick = { onLanguageChange(AppLanguage.ENGLISH) }
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            thickness = 0.5.dp,
                            color = ProfileDivider
                        )

                        // Creator Region Selector Row
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = strings.creatorRegionSection,
                                    tint = CyberViolet,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = strings.creatorRegionSection,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = TextPrimary
                                )
                            }
                            FlowRow(
                                modifier = Modifier.padding(start = 34.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CompactSegmentChip(
                                    label = strings.regionArab,
                                    selected = creatorRegion == CreatorRegion.ARAB,
                                    onClick = { onRegionChange(CreatorRegion.ARAB) }
                                )
                                CompactSegmentChip(
                                    label = strings.regionGlobal,
                                    selected = creatorRegion == CreatorRegion.GLOBAL,
                                    onClick = { onRegionChange(CreatorRegion.GLOBAL) }
                                )
                                CompactSegmentChip(
                                    label = strings.regionBoth,
                                    selected = creatorRegion == CreatorRegion.BOTH,
                                    onClick = { onRegionChange(CreatorRegion.BOTH) }
                                )
                            }
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = ProfileDivider)

                        // Sign Out footer row inside grouped menu
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onSignOut)
                                .padding(horizontal = 18.dp, vertical = 15.dp)
                                .testTag("sign_out_button"),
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

                // 2. Developer Official Contact & Support Links Grouped Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = ProfileCardBg,
                    border = BorderStroke(0.75.dp, ProfileDivider)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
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
                                        color = TextPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = strings.accountRoleDeveloper,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = strings.developerProfileTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(
                                        1.5.dp,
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
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = ProfileDivider)

                        MenuActionRow(
                            icon = Icons.Rounded.Chat,
                            iconTint = EmeraldPulse,
                            title = strings.chatOnWhatsapp,
                            onClick = { DeviceAnalyzer.openWhatsAppChat(context, whatsapp, "") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            thickness = 0.5.dp,
                            color = ProfileDivider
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
                            color = ProfileDivider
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
                            color = ProfileDivider
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.Favorite,
                            iconTint = CyberViolet,
                            title = strings.supportViaInstapay,
                            badgeText = "InstaPay",
                            badgeBg = CyberViolet.copy(alpha = 0.22f),
                            badgeTextColor = CyberViolet,
                            onClick = { DeviceAnalyzer.openExternalUrl(context, instapayUrl) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    badgeText: String? = null,
    badgeBg: Color = Color(0xFF242736),
    badgeTextColor: Color = TextPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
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
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = badgeBg
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = badgeTextColor,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary,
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
    val bg by animateColorAsState(
        targetValue = if (selected) Color.White else Color(0xFF222534),
        label = "segment_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color(0xFF0A0B0E) else TextSecondary,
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
