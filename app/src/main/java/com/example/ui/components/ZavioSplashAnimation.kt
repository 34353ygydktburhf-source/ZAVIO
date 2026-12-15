package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.ZavioTheme
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Lightweight animated ZAVIO character eyes preview used cleanly on onboarding / hero surfaces.
 */
@Composable
fun ZavioFullscreenEyesCanvas(
    blinkScale: Float,
    pupilLookX: Float = 0.06f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        val eyeW = (w * 0.11f).coerceIn(24f, 56f)
        val baseEyeH = eyeW * 1.85f
        val eyeH = (baseEyeH * blinkScale.coerceIn(0.14f, 1f))
        val eyeSpread = eyeW * 1.44f
        val eyeTop = cy - baseEyeH * 0.52f + (baseEyeH - eyeH) / 2f

        drawRoundRect(
            color = Color.White,
            topLeft = Offset(cx - eyeSpread - eyeW / 2f, eyeTop),
            size = Size(eyeW, eyeH),
            cornerRadius = CornerRadius(eyeW / 2f, eyeW / 2f)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(cx + eyeSpread - eyeW / 2f, eyeTop),
            size = Size(eyeW, eyeH),
            cornerRadius = CornerRadius(eyeW / 2f, eyeW / 2f)
        )

        if (blinkScale > 0.38f) {
            val pupilR = eyeW * 0.24f
            val lookOffset = eyeW * pupilLookX
            val pupilY = cy - baseEyeH * 0.04f

            drawCircle(
                color = Color(0xFF190F3C),
                radius = pupilR,
                center = Offset(cx - eyeSpread + lookOffset, pupilY)
            )
            drawCircle(
                color = Color(0xFF190F3C),
                radius = pupilR,
                center = Offset(cx + eyeSpread + lookOffset, pupilY)
            )
        }

        val smileW = eyeSpread * 0.84f
        val smileH = smileW * 0.42f
        drawArc(
            color = Color.White.copy(alpha = 0.92f),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - smileW / 2f, cy + baseEyeH * 0.18f),
            size = Size(smileW, smileH),
            style = Stroke(width = (eyeW * 0.20f).coerceAtLeast(5f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Light, fluid mascot-inspired launch animation (~580ms):
 * 1) The Wanderer ZAVIO mascot rises with a feather-light spring bounce and gentle aura glow.
 * 2) Wordmark fades softly in, then the overlay fades cleanly into Home.
 */
@Composable
fun ZavioReturningLaunchSplash(
    onFinished: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    val mascotScale = remember { Animatable(0.82f) }
    val mascotRise = remember { Animatable(20f) }
    val mascotAlpha = remember { Animatable(0f) }
    val wordmarkAlpha = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            launch {
                mascotAlpha.animateTo(1f, tween(200, easing = FastOutSlowInEasing))
            }
            launch {
                mascotScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.68f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                mascotRise.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.74f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                delay(110L)
                wordmarkAlpha.animateTo(1f, tween(210, easing = FastOutSlowInEasing))
            }
        }
        delay(170L)
        overlayAlpha.animateTo(0f, tween(210, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(palette.background)
            .testTag("zavio_returning_launch_splash"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle character-inspired radial aura (zero heavy particles or shockwave clutter)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ZavioMood.WANDERER.rimColor.copy(alpha = if (palette.isDark) 0.18f else 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.45f),
                    radius = size.minDimension * 0.48f
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = mascotScale.value
                    scaleY = mascotScale.value
                    translationY = mascotRise.value
                    alpha = mascotAlpha.value
                }
            ) {
                ZavioMoodMascot(
                    mood = ZavioMood.WANDERER,
                    size = 118.dp,
                    animated = true
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.graphicsLayer { alpha = wordmarkAlpha.value }
            ) {
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    ),
                    color = palette.textPrimary
                )
                Text(
                    text = strings.tagline,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }
        }
    }
}
