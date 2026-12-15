package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DeveloperConfig
import com.example.data.model.DeveloperDefaults
import com.example.data.model.resolvedDeveloperName
import com.example.data.model.resolvedFacebookUrl
import com.example.data.model.resolvedInstagramUrl
import com.example.data.model.resolvedInstapayUrl
import com.example.data.model.resolvedStoreSubtitle
import com.example.data.model.resolvedStoreTitle
import com.example.data.model.resolvedStoreUrl
import com.example.data.model.resolvedTiktokUrl
import com.example.data.model.resolvedTwitterUrl
import com.example.data.model.resolvedWhatsappNumber
import com.example.i18n.LocalAppStrings
import com.example.ui.components.AmbientLiquidGlassBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme

@Composable
fun NewUserWelcomeScreen(
    userName: String,
    developerConfig: DeveloperConfig? = null,
    onContinue: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val devName = developerConfig.resolvedDeveloperName(strings.isArabic)

    AmbientLiquidGlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Single clean hero banner with smooth editorial gradient overlay (no floating neon frame)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(235.dp)
                    .clip(RoundedCornerShape(26.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_welcome_gamer),
                    contentDescription = strings.welcomeGamerTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.38f),
                                    Color.Black.copy(alpha = 0.90f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ZavioMoodMascot(mood = ZavioMood.SUNBEAM, size = 48.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${strings.welcomeGamerTitle} ${userName.ifBlank { "" }}".trim(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = strings.welcomeGamerSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Open, breathable feature highlights directly on the canvas
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                WelcomeHighlightRow(
                    icon = Icons.Rounded.Public,
                    accent = ElectricCyan,
                    text = strings.welcomeGamerFeature1
                )
                HorizontalDivider(color = palette.glassBorder)
                WelcomeHighlightRow(
                    icon = Icons.Rounded.AutoAwesome,
                    accent = CyberViolet,
                    text = strings.welcomeGamerFeature2
                )
                HorizontalDivider(color = palette.glassBorder)
                WelcomeHighlightRow(
                    icon = Icons.Rounded.Devices,
                    accent = EmeraldPulse,
                    text = strings.welcomeGamerFeature3
                )
            }

            // Calm Developer Attribution Strip with Developer Photo
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_developer_avatar),
                        contentDescription = devName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .scale(1.08f)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = devName,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = strings.developerProfileTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            GlassPrimaryButton(
                text = strings.enterAppCta,
                icon = Icons.Rounded.RocketLaunch,
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("enter_app_button")
            )
        }
    }
}

@Composable
private fun WelcomeHighlightRow(
    icon: ImageVector,
    accent: Color,
    text: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = 0.14f),
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = ZavioTheme.colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun DeveloperWelcomeScreen(
    developerConfig: DeveloperConfig?,
    isSaving: Boolean = false,
    onSaveAndEnter: (
        devName: String,
        storeTitle: String,
        storeSubtitle: String,
        storeUrl: String,
        whatsapp: String,
        facebookUrl: String,
        instagramUrl: String,
        tiktokUrl: String,
        twitterUrl: String,
        instapayUrl: String
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    var devName by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedDeveloperName())
    }
    var storeTitle by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedStoreTitle())
    }
    var storeSubtitle by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedStoreSubtitle())
    }
    var storeUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedStoreUrl())
    }
    var whatsapp by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedWhatsappNumber())
    }
    var facebookUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedFacebookUrl())
    }
    var instagramUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedInstagramUrl())
    }
    var tiktokUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedTiktokUrl())
    }
    var twitterUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedTwitterUrl())
    }
    var instapayUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedInstapayUrl())
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ElectricCyan,
        unfocusedBorderColor = palette.glassBorder,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedLabelColor = ElectricCyan,
        unfocusedLabelColor = palette.textSecondary,
        focusedContainerColor = palette.surfaceElevated,
        unfocusedContainerColor = palette.surfaceElevated
    )

    AmbientLiquidGlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Open Developer Header with Official Photo (no cluttered outer card)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_developer_avatar),
                    contentDescription = DeveloperDefaults.DEVELOPER_NAME,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .scale(1.08f)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GlassPill(
                        text = strings.welcomeDevBadge,
                        icon = Icons.Rounded.Verified,
                        accentColor = SunsetAmber,
                        selected = true
                    )
                    Text(
                        text = strings.welcomeDevTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.textPrimary
                    )
                }
                ZavioMoodMascot(mood = ZavioMood.CHALLENGER, size = 44.dp)
            }

            Text(
                text = strings.welcomeDevSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            // One clean grouped form container for developer profile & links
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.editDeveloperStore,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }

                    OutlinedTextField(
                        value = devName,
                        onValueChange = { devName = it },
                        label = { Text(strings.accountRoleDeveloper) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storeTitle,
                        onValueChange = { storeTitle = it },
                        label = { Text(strings.devStoreTitleLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storeSubtitle,
                        onValueChange = { storeSubtitle = it },
                        label = { Text(strings.devStoreSubtitleLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storeUrl,
                        onValueChange = { storeUrl = it },
                        label = { Text(strings.devStoreUrlLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it },
                        label = { Text(strings.devWhatsappLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = facebookUrl,
                        onValueChange = { facebookUrl = it },
                        label = { Text(strings.devFacebookLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = instagramUrl,
                        onValueChange = { instagramUrl = it },
                        label = { Text(strings.devInstagramLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tiktokUrl,
                        onValueChange = { tiktokUrl = it },
                        label = { Text(if (strings.isArabic) "رابط حساب تيك توك (TikTok)" else "TikTok URL") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = twitterUrl,
                        onValueChange = { twitterUrl = it },
                        label = { Text(if (strings.isArabic) "رابط حساب إكس / تويتر (X)" else "X (Twitter) URL") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = instapayUrl,
                        onValueChange = { instapayUrl = it },
                        label = { Text(strings.devInstapayLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            GlassPrimaryButton(
                text = if (isSaving) {
                    if (strings.isArabic) "جارٍ حفظ الإعدادات..." else "Saving settings..."
                } else {
                    strings.saveAndEnterConsole
                },
                icon = Icons.Rounded.Verified,
                enabled = !isSaving && devName.isNotBlank() && storeTitle.isNotBlank() && whatsapp.trim().length >= 4,
                onClick = {
                    onSaveAndEnter(
                        devName,
                        storeTitle,
                        storeSubtitle,
                        storeUrl,
                        whatsapp,
                        facebookUrl,
                        instagramUrl,
                        tiktokUrl,
                        twitterUrl,
                        instapayUrl
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_dev_welcome_button")
            )
        }
    }
}
