package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ZavioTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom glossy organic vector mascots built natively in Compose Canvas/SVG paths,
 * switching dynamically based on live app/chat/game state.
 */
enum class ZavioMood(
    val primaryColor: Color,
    val deepColor: Color,
    val rimColor: Color
) {
    /** Curious violet comet — Discovery, onboarding, exploring new worlds */
    WANDERER(
        primaryColor = Color(0xFF9A6BFF),
        deepColor = Color(0xFF5632B8),
        rimColor = Color(0xFFD1B7FF)
    ),
    /** Peaceful sky-blue cloud — Listening, calm idle, empty wishlist */
    STARGAZER(
        primaryColor = Color(0xFF28A7FF),
        deepColor = Color(0xFF0A66C2),
        rimColor = Color(0xFF9AE0FF)
    ),
    /** Playful magenta 4-point spark — AI thinking, live streaming, surprise pick */
    WILDCARD(
        primaryColor = Color(0xFFFF59BF),
        deepColor = Color(0xFFBA1D7E),
        rimColor = Color(0xFFFFB8E4)
    ),
    /** Radiant golden sunburst — Success, resolved ticket, top-rated hit */
    SUNBEAM(
        primaryColor = Color(0xFFE0B422),
        deepColor = Color(0xFF936F08),
        rimColor = Color(0xFFFFE98A)
    ),
    /** Steady slate cloud — Device compatibility check, secure sign-in, anchor */
    ANCHOR(
        primaryColor = Color(0xFF6B707B),
        deepColor = Color(0xFF2F333B),
        rimColor = Color(0xFFC2C8D4)
    ),
    /** Warm coral story orb — In-development titles, game journey, news */
    STORYWEAVER(
        primaryColor = Color(0xFFFF6D3A),
        deepColor = Color(0xFFC03B14),
        rimColor = Color(0xFFFFBBA1)
    ),
    /** Intense cobalt flame — Active store offers, hot orders, encrypted vault */
    QUIET_FLAME(
        primaryColor = Color(0xFF235CFF),
        deepColor = Color(0xFF0B2EB5),
        rimColor = Color(0xFF8FB0FF)
    ),
    /** Sharp emerald-teal gem — Developer command, bug triage, pro competitive */
    CHALLENGER(
        primaryColor = Color(0xFF207E82),
        deepColor = Color(0xFF0B4146),
        rimColor = Color(0xFF83E8E2)
    )
}

@Composable
fun ZavioMoodMascot(
    mood: ZavioMood,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    animated: Boolean = true
) {
    val primary by animateColorAsState(mood.primaryColor, label = "mascot_primary")
    val deep by animateColorAsState(mood.deepColor, label = "mascot_deep")
    val rim by animateColorAsState(mood.rimColor, label = "mascot_rim")

    val breath: Float
    val blink: Float
    if (animated) {
        val transition = rememberInfiniteTransition(label = "zavio_mascot_anim")
        val breathState by transition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mascot_breath"
        )
        val blinkState by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600),
                repeatMode = RepeatMode.Restart
            ),
            label = "mascot_blink"
        )
        breath = breathState
        blink = if (blinkState > 0.92f) 0.25f else 1f
    } else {
        breath = 1f
        blink = 1f
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        scale(scaleX = breath, scaleY = breath, pivot = Offset(cx, cy)) {
            val bodyBrush = Brush.radialGradient(
                colors = listOf(rim.copy(alpha = 0.95f), primary, deep),
                center = Offset(w * 0.36f, h * 0.30f),
                radius = w * 0.70f
            )

            when (mood) {
                ZavioMood.WANDERER -> drawWanderer(w, h, bodyBrush, rim, blink)
                ZavioMood.STARGAZER -> drawStargazer(w, h, bodyBrush, rim)
                ZavioMood.WILDCARD -> drawWildcard(w, h, bodyBrush, rim, blink)
                ZavioMood.SUNBEAM -> drawSunbeam(w, h, bodyBrush, rim)
                ZavioMood.ANCHOR -> drawAnchor(w, h, bodyBrush, rim, blink)
                ZavioMood.STORYWEAVER -> drawStoryweaver(w, h, bodyBrush, rim, primary)
                ZavioMood.QUIET_FLAME -> drawQuietFlame(w, h, bodyBrush, rim, blink)
                ZavioMood.CHALLENGER -> drawChallenger(w, h, bodyBrush, rim, blink)
            }
        }
    }
}

@Composable
fun ZavioStatusCompanionPill(
    mood: ZavioMood,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = mood.primaryColor.copy(alpha = 0.14f),
        border = BorderStroke(0.75.dp, mood.rimColor.copy(alpha = 0.42f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ZavioMoodMascot(mood = mood, size = 26.dp)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ZavioTheme.colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun DrawScope.drawBodyWithRim(path: Path, bodyBrush: Brush, rim: Color, w: Float) {
    drawPath(path = path, brush = bodyBrush)
    drawPath(
        path = path,
        color = rim.copy(alpha = 0.55f),
        style = Stroke(width = w * 0.025f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawWanderer(w: Float, h: Float, bodyBrush: Brush, rim: Color, blink: Float) {
    val path = Path().apply {
        moveTo(w * 0.86f, h * 0.40f)
        cubicTo(w * 0.90f, h * 0.16f, w * 0.62f, h * 0.08f, w * 0.36f, h * 0.22f)
        cubicTo(w * 0.16f, h * 0.33f, w * 0.08f, h * 0.48f, w * 0.22f, h * 0.54f)
        cubicTo(w * 0.10f, h * 0.64f, w * 0.14f, h * 0.78f, w * 0.32f, h * 0.72f)
        cubicTo(w * 0.26f, h * 0.88f, w * 0.44f, h * 0.94f, w * 0.56f, h * 0.80f)
        cubicTo(w * 0.66f, h * 0.92f, w * 0.84f, h * 0.86f, w * 0.82f, h * 0.68f)
        cubicTo(w * 0.88f, h * 0.58f, w * 0.88f, h * 0.48f, w * 0.86f, h * 0.40f)
        close()
    }
    drawBodyWithRim(path, bodyBrush, rim, w)
    val eyeH = h * 0.17f * blink
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.54f, h * 0.34f + (h * 0.17f - eyeH) / 2f),
        size = Size(w * 0.08f, eyeH),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.67f, h * 0.32f + (h * 0.17f - eyeH) / 2f),
        size = Size(w * 0.08f, eyeH),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
}

private fun DrawScope.drawStargazer(w: Float, h: Float, bodyBrush: Brush, rim: Color) {
    val path = organicLobesPath(cx = w * 0.50f, cy = h * 0.52f, rx = w * 0.36f, ry = h * 0.33f, lobes = 7, amp = 0.18f)
    drawBodyWithRim(path, bodyBrush, rim, w)
    val stroke = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
    drawArc(
        color = Color.White,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.38f, h * 0.44f),
        size = Size(w * 0.13f, h * 0.11f),
        style = stroke
    )
    drawArc(
        color = Color.White,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.55f, h * 0.41f),
        size = Size(w * 0.13f, h * 0.11f),
        style = stroke
    )
}

private fun DrawScope.drawWildcard(w: Float, h: Float, bodyBrush: Brush, rim: Color, blink: Float) {
    val path = Path().apply {
        moveTo(w * 0.50f, h * 0.10f)
        cubicTo(w * 0.64f, h * 0.10f, w * 0.66f, h * 0.34f, w * 0.90f, h * 0.42f)
        cubicTo(w * 0.96f, h * 0.52f, w * 0.92f, h * 0.62f, w * 0.68f, h * 0.66f)
        cubicTo(w * 0.64f, h * 0.88f, w * 0.56f, h * 0.94f, w * 0.48f, h * 0.92f)
        cubicTo(w * 0.38f, h * 0.90f, w * 0.36f, h * 0.66f, w * 0.12f, h * 0.58f)
        cubicTo(w * 0.06f, h * 0.48f, w * 0.10f, h * 0.38f, w * 0.34f, h * 0.34f)
        cubicTo(w * 0.38f, h * 0.14f, w * 0.44f, h * 0.10f, w * 0.50f, h * 0.10f)
        close()
    }
    drawBodyWithRim(path, bodyBrush, rim, w)
    val eyeH = h * 0.16f * blink
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.40f, h * 0.43f + (h * 0.16f - eyeH) / 2f),
        size = Size(w * 0.07f, eyeH),
        cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
    )
    // Playful wink chevron "<"
    val wink = Path().apply {
        moveTo(w * 0.62f, h * 0.44f)
        lineTo(w * 0.53f, h * 0.51f)
        lineTo(w * 0.62f, h * 0.58f)
    }
    drawPath(
        path = wink,
        color = Color.White,
        style = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawSunbeam(w: Float, h: Float, bodyBrush: Brush, rim: Color) {
    val path = organicLobesPath(cx = w * 0.50f, cy = h * 0.50f, rx = w * 0.35f, ry = h * 0.35f, lobes = 9, amp = 0.24f)
    drawBodyWithRim(path, bodyBrush, rim, w)
    val stroke = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
    drawArc(
        color = Color.White,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.36f, h * 0.43f),
        size = Size(w * 0.12f, h * 0.11f),
        style = stroke
    )
    drawArc(
        color = Color.White,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.54f, h * 0.43f),
        size = Size(w * 0.12f, h * 0.11f),
        style = stroke
    )
}

private fun DrawScope.drawAnchor(w: Float, h: Float, bodyBrush: Brush, rim: Color, blink: Float) {
    val path = Path().apply {
        moveTo(w * 0.20f, h * 0.78f)
        cubicTo(w * 0.08f, h * 0.74f, w * 0.08f, h * 0.52f, w * 0.24f, h * 0.46f)
        cubicTo(w * 0.24f, h * 0.24f, w * 0.46f, h * 0.14f, w * 0.62f, h * 0.26f)
        cubicTo(w * 0.78f, h * 0.20f, w * 0.92f, h * 0.36f, w * 0.88f, h * 0.56f)
        cubicTo(w * 0.92f, h * 0.76f, w * 0.74f, h * 0.84f, w * 0.54f, h * 0.82f)
        cubicTo(w * 0.38f, h * 0.84f, w * 0.26f, h * 0.82f, w * 0.20f, h * 0.78f)
        close()
    }
    drawBodyWithRim(path, bodyBrush, rim, w)
    val eyeH = h * 0.16f * blink
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.39f, h * 0.47f + (h * 0.16f - eyeH) / 2f),
        size = Size(w * 0.075f, eyeH),
        cornerRadius = CornerRadius(w * 0.038f, w * 0.038f)
    )
    drawArc(
        color = Color.White,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.53f, h * 0.49f),
        size = Size(w * 0.14f, h * 0.11f),
        style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawStoryweaver(
    w: Float,
    h: Float,
    bodyBrush: Brush,
    rim: Color,
    primary: Color
) {
    val path = organicLobesPath(cx = w * 0.50f, cy = h * 0.52f, rx = w * 0.34f, ry = h * 0.34f, lobes = 5, amp = 0.22f)
    drawBodyWithRim(path, bodyBrush, rim, w)
    // Two floating story droplets
    drawCircle(color = primary, radius = w * 0.065f, center = Offset(w * 0.16f, h * 0.27f))
    drawCircle(color = rim.copy(alpha = 0.65f), radius = w * 0.065f, center = Offset(w * 0.16f, h * 0.27f), style = Stroke(w * 0.015f))
    drawCircle(color = primary, radius = w * 0.065f, center = Offset(w * 0.84f, h * 0.64f))
    drawCircle(color = rim.copy(alpha = 0.65f), radius = w * 0.065f, center = Offset(w * 0.84f, h * 0.64f), style = Stroke(w * 0.015f))

    val stroke = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
    drawArc(
        color = Color.White,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.37f, h * 0.44f),
        size = Size(w * 0.11f, h * 0.10f),
        style = stroke
    )
    drawArc(
        color = Color.White,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.53f, h * 0.44f),
        size = Size(w * 0.11f, h * 0.10f),
        style = stroke
    )
}

private fun DrawScope.drawQuietFlame(w: Float, h: Float, bodyBrush: Brush, rim: Color, blink: Float) {
    val path = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        cubicTo(w * 0.60f, h * 0.22f, w * 0.55f, h * 0.32f, w * 0.66f, h * 0.28f)
        cubicTo(w * 0.86f, h * 0.38f, w * 0.88f, h * 0.72f, w * 0.68f, h * 0.84f)
        cubicTo(w * 0.48f, h * 0.94f, w * 0.22f, h * 0.82f, w * 0.20f, h * 0.58f)
        cubicTo(w * 0.18f, h * 0.38f, w * 0.34f, h * 0.22f, w * 0.50f, h * 0.12f)
        close()
    }
    drawBodyWithRim(path, bodyBrush, rim, w)
    val eyeH = h * 0.16f * blink
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.45f, h * 0.50f + (h * 0.16f - eyeH) / 2f),
        size = Size(w * 0.08f, eyeH),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.59f, h * 0.49f + (h * 0.16f - eyeH) / 2f),
        size = Size(w * 0.08f, eyeH),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
}

private fun DrawScope.drawChallenger(w: Float, h: Float, bodyBrush: Brush, rim: Color, blink: Float) {
    val path = Path().apply {
        moveTo(w * 0.16f, h * 0.34f)
        lineTo(w * 0.44f, h * 0.32f)
        lineTo(w * 0.62f, h * 0.16f)
        lineTo(w * 0.86f, h * 0.32f)
        lineTo(w * 0.84f, h * 0.68f)
        lineTo(w * 0.58f, h * 0.84f)
        lineTo(w * 0.24f, h * 0.74f)
        close()
    }
    drawBodyWithRim(path, bodyBrush, rim, w)
    val eyeH = h * 0.18f * blink
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.44f, h * 0.42f + (h * 0.18f - eyeH) / 2f),
        size = Size(w * 0.10f, eyeH),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.59f, h * 0.41f + (h * 0.18f - eyeH) / 2f),
        size = Size(w * 0.10f, eyeH),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
}

private fun organicLobesPath(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    lobes: Int,
    amp: Float
): Path {
    val steps = 72
    val pts = ArrayList<Offset>(steps)
    for (i in 0 until steps) {
        val theta = (2.0 * PI * i) / steps
        val rFactor = 1.0 + amp * cos(lobes * theta)
        val x = cx + (rx * rFactor * cos(theta)).toFloat()
        val y = cy + (ry * rFactor * sin(theta)).toFloat()
        pts.add(Offset(x, y))
    }
    return Path().apply {
        val firstMid = Offset((pts.last().x + pts[0].x) / 2f, (pts.last().y + pts[0].y) / 2f)
        moveTo(firstMid.x, firstMid.y)
        for (i in pts.indices) {
            val p1 = pts[i]
            val p2 = pts[(i + 1) % pts.size]
            val mid = Offset((p1.x + p2.x) / 2f, (p1.y + p2.y) / 2f)
            quadraticTo(p1.x, p1.y, mid.x, mid.y)
        }
        close()
    }
}

/**
 * Modern staggered 3-dot wave typing & thinking indicator for ZAVIO chats.
 */
@Composable
fun ZavioTypingDotsWave(
    modifier: Modifier = Modifier,
    dotColor: Color = Color(0xFF38BDF8),
    dotSize: Dp = 7.dp
) {
    val transition = rememberInfiniteTransition(label = "typing_wave")
    val dot0 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot0"
    )
    val dot1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, delayMillis = 150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )
    val dot2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, delayMillis = 300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(dot0, dot1, dot2).forEach { phase ->
            Canvas(modifier = Modifier.size(dotSize + 4.dp)) {
                val radius = (dotSize.toPx() / 2f) * (0.72f + 0.36f * phase)
                val yOffset = (1f - phase) * 3.dp.toPx() - 1.5.dp.toPx()
                drawCircle(
                    color = dotColor.copy(alpha = 0.45f + 0.55f * phase),
                    radius = radius,
                    center = Offset(size.width / 2f, size.height / 2f + yOffset)
                )
            }
        }
    }
}

/**
 * Subtle animated shimmer skeleton line shown inside AI response bubble before first streamed tokens arrive.
 */
@Composable
fun ZavioShimmerThinkingLines(
    modifier: Modifier = Modifier,
    accent: Color = Color(0xFF38BDF8)
) {
    val transition = rememberInfiniteTransition(label = "shimmer_lines")
    val sweep by transition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )
    val shimmerBase = ZavioTheme.colors.textPrimary.copy(alpha = 0.08f)
    Canvas(modifier = modifier) {
        val widths = listOf(1f, 0.84f, 0.56f)
        val lineH = 7.dp.toPx()
        val gap = 7.dp.toPx()
        widths.forEachIndexed { idx, frac ->
            val w = size.width * frac
            val top = idx * (lineH + gap)
            val brush = Brush.horizontalGradient(
                colors = listOf(
                    shimmerBase,
                    accent.copy(alpha = 0.34f),
                    shimmerBase
                ),
                startX = (sweep - 0.35f) * size.width,
                endX = (sweep + 0.35f) * size.width
            )
            drawRoundRect(
                brush = brush,
                topLeft = Offset(0f, top),
                size = Size(w, lineH),
                cornerRadius = CornerRadius(lineH / 2f, lineH / 2f)
            )
        }
    }
}

