package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ZavioTheme
import kotlinx.coroutines.delay

/**
 * Animated giant expressive ZAVIO eyes rendered on the fullscreen ZAVIO character body
 * during phase 0 of app launch.
 */
@Composable
fun ZavioFullscreenEyesCanvas(
    blinkScale: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        val eyeW = (w * 0.115f).coerceIn(28f, 68f)
        val eyeH = (eyeW * 1.95f) * blinkScale.coerceIn(0.15f, 1f)
        val eyeSpread = eyeW * 1.45f
        val baseEyeH = eyeW * 1.95f
        val eyeTop = cy - baseEyeH * 0.55f + (baseEyeH - eyeH) / 2f

        // Soft luminous outer eye halos
        drawCircle(
            color = ZavioMood.WANDERER.rimColor.copy(alpha = 0.28f),
            radius = w * 0.42f,
            center = Offset(cx, cy)
        )

        // Left & Right signature vertical glossy ZAVIO eyes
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

        // Tiny inner dark pupils for playful focus
        if (blinkScale > 0.4f) {
            val pupilR = eyeW * 0.24f
            drawCircle(
                color = Color(0xFF1A103D),
                radius = pupilR,
                center = Offset(cx - eyeSpread + eyeW * 0.08f, cy - baseEyeH * 0.04f)
            )
            drawCircle(
                color = Color(0xFF1A103D),
                radius = pupilR,
                center = Offset(cx + eyeSpread + eyeW * 0.08f, cy - baseEyeH * 0.04f)
            )
            // Tiny glint dot inside pupils
            drawCircle(
                color = Color.White,
                radius = pupilR * 0.38f,
                center = Offset(cx - eyeSpread + eyeW * 0.14f, cy - baseEyeH * 0.14f)
            )
            drawCircle(
                color = Color.White,
                radius = pupilR * 0.38f,
                center = Offset(cx + eyeSpread + eyeW * 0.14f, cy - baseEyeH * 0.14f)
            )
        }

        // Subtle warm smile arc between eyes
        val smileW = eyeSpread * 0.85f
        val smileH = smileW * 0.45f
        drawArc(
            color = Color.White.copy(alpha = 0.92f),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - smileW / 2f, cy + baseEyeH * 0.18f),
            size = Size(smileW, smileH),
            style = Stroke(width = (eyeW * 0.22f).coerceAtLeast(6f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Full-screen morphing launch splash played when an already-signed-in user opens the app:
 * 1) Fullscreen ZAVIO mascot color & expressive blinking eyes
 * 2) Smooth inward shrink into ZAVIO Wanderer mascot + wordmark
 * 3) Shrink & fade directly into the Home Screen
 */
@Composable
fun ZavioReturningLaunchSplash(
    onFinished: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    // 0 = Fullscreen character + eyes, 1 = Morph into Wanderer mascot, 2 = Shrink out into Home
    var stage by remember { mutableIntStateOf(0) }
    val blinkAnim = remember { Animatable(1f) }
    val fullscreenFade = remember { Animatable(1f) }
    val shrinkScale = remember { Animatable(1f) }
    val containerAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Quick natural blink during fullscreen eyes frame
        delay(220L)
        blinkAnim.animateTo(0.18f, tween(90))
        blinkAnim.animateTo(1f, tween(110))
        delay(220L)

        // Phase 1: Shrink fullscreen ZAVIO layer into centered Wanderer mascot
        stage = 1
        fullscreenFade.animateTo(0f, tween(460, easing = FastOutSlowInEasing))
        delay(480L)

        // Phase 2: Contract & dissolve cleanly onto Home Screen
        stage = 2
        shrinkScale.animateTo(0.84f, tween(340, easing = FastOutSlowInEasing))
        containerAlpha.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
        onFinished()
    }

    val backdropColor = if (palette.isDark) Color(0xFF0A0D16) else Color(0xFFF6F8FC)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = containerAlpha.value
                scaleX = shrinkScale.value
                scaleY = shrinkScale.value
            }
            .background(backdropColor)
            .testTag("zavio_returning_launch_splash"),
        contentAlignment = Alignment.Center
    ) {
        // Soft ambient radial glow behind centered mascot
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CyberViolet.copy(alpha = 0.24f),
                        ElectricCyan.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.45f),
                    radius = size.minDimension * 0.65f
                )
            )
        }

        // Centered Wanderer Mascot + Brand Wordmark visible as fullscreen contracts
        AnimatedVisibility(
            visible = stage >= 1,
            enter = scaleIn(
                initialScale = 1.9f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeIn(tween(320)),
            exit = scaleOut(targetScale = 0.4f) + fadeOut(tween(240))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                ZavioMoodMascot(
                    mood = ZavioMood.WANDERER,
                    size = 148.dp,
                    animated = true
                )
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    ),
                    color = palette.textPrimary
                )
            }
        }

        // Fullscreen Phase-0 ZAVIO Character Color + Eyes layer that contracts inward
        if (fullscreenFade.value > 0.01f) {
            val scaleFactor = 0.28f + 0.72f * fullscreenFade.value
            val cornerDp = ((1f - fullscreenFade.value) * 180f).dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(scaleFactor)
                    .alpha(fullscreenFade.value)
                    .clip(RoundedCornerShape(cornerDp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ZavioMood.WANDERER.rimColor.copy(alpha = 0.35f).compositeOverSafe(ZavioMood.WANDERER.primaryColor),
                                ZavioMood.WANDERER.primaryColor,
                                ZavioMood.WANDERER.deepColor
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                ZavioFullscreenEyesCanvas(
                    blinkScale = blinkAnim.value,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * Helper to blend an overlay color cleanly onto a base color without requiring Compose UI alpha blending context.
 */
private fun Color.compositeOverSafe(background: Color): Color {
    val a = this.alpha
    val inv = 1f - a
    return Color(
        red = this.red * a + background.red * inv,
        green = this.green * a + background.green * inv,
        blue = this.blue * a + background.blue * inv,
        alpha = 1f
    )
}
