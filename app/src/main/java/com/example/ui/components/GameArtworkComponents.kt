package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.GameDossier
import com.example.data.network.GameArtwork
import com.example.data.network.GameArtworkResolver
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.ZavioTheme

@Composable
fun rememberResolvedArtwork(game: GameDossier): GameArtwork {
    val cacheKey = remember(game.id, game.title) { "${game.id}_${game.title}".lowercase() }
    var artwork by remember(cacheKey, game.iconUrl, game.bannerUrl) {
        mutableStateOf(
            GameArtworkResolver.getCached(cacheKey)
                ?: GameArtwork(iconUrl = game.iconUrl, bannerUrl = game.bannerUrl)
        )
    }

    LaunchedEffect(cacheKey, game.iconUrl, game.bannerUrl) {
        if (artwork.iconUrl.isBlank() || artwork.bannerUrl.isBlank()) {
            val fetched = GameArtworkResolver.resolveForGame(game)
            if (fetched.iconUrl.isNotBlank() || fetched.bannerUrl.isNotBlank()) {
                artwork = fetched
            }
        }
    }
    return artwork
}

@Composable
fun GameBannerImage(
    game: GameDossier,
    modifier: Modifier = Modifier,
    contentDescription: String = game.title
) {
    val artwork = rememberResolvedArtwork(game)
    val url = artwork.bannerUrl.ifBlank { artwork.iconUrl }
    val context = LocalContext.current

    if (url.isNotBlank()) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(url)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = {
                GameBannerPlaceholder(game = game, modifier = Modifier.fillMaxSize())
            },
            error = {
                GameBannerPlaceholder(game = game, modifier = Modifier.fillMaxSize())
            }
        )
    } else {
        GameBannerPlaceholder(game = game, modifier = modifier)
    }
}

@Composable
fun GameIconImage(
    game: GameDossier,
    size: Dp = 56.dp,
    shape: Shape = RoundedCornerShape(14.dp),
    modifier: Modifier = Modifier
) {
    val artwork = rememberResolvedArtwork(game)
    val url = artwork.iconUrl.ifBlank { artwork.bannerUrl }
    val context = LocalContext.current

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(ZavioTheme.colors.surfaceElevated),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNotBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = game.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    GameMonogramBox(game.title)
                },
                error = {
                    GameMonogramBox(game.title)
                }
            )
        } else {
            GameMonogramBox(game.title)
        }
    }
}

@Composable
private fun GameMonogramBox(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(ElectricCyan.copy(alpha = 0.22f), CyberViolet.copy(alpha = 0.22f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title.take(2).uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = ZavioTheme.colors.textPrimary
        )
    }
}

@Composable
private fun GameBannerPlaceholder(
    game: GameDossier,
    modifier: Modifier = Modifier
) {
    val palette = if (ZavioTheme.colors.isDark) {
        when (game.id.hashCode().and(3)) {
            0 -> listOf(Color(0xFF152238), Color(0xFF101219))
            1 -> listOf(Color(0xFF1B2E26), Color(0xFF0E1216))
            2 -> listOf(Color(0xFF281B33), Color(0xFF101016))
            else -> listOf(Color(0xFF1E222E), ZavioTheme.colors.background)
        }
    } else {
        when (game.id.hashCode().and(3)) {
            0 -> listOf(Color(0xFFDCEAFE), Color(0xFFEAF2FC))
            1 -> listOf(Color(0xFFD5F5E7), Color(0xFFEAF9F2))
            2 -> listOf(Color(0xFFEDE2FA), Color(0xFFF5EFFD))
            else -> listOf(Color(0xFFE4E9F4), ZavioTheme.colors.surfaceElevated)
        }
    }
    Box(
        modifier = modifier.background(Brush.linearGradient(palette)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.SportsEsports,
            contentDescription = null,
            tint = EmeraldPulse.copy(alpha = 0.40f),
            modifier = Modifier.size(44.dp)
        )
    }
}
