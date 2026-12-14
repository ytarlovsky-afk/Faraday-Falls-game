package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.model.ItemIconType
import com.example.ui.theme.FestivePalette
import kotlin.math.PI
import kotlin.math.sin

private data class SnowflakeSeed(
    val xFraction: Float,
    val yOffset: Float,
    val radius: Float,
    val speed: Float,
    val drift: Float,
    val isGoldSparkle: Boolean
)

@Composable
fun SnowfallOverlay(
    modifier: Modifier = Modifier,
    flakeCount: Int = 28,
    includeGoldenSparks: Boolean = true
) {
    val seeds = remember(flakeCount, includeGoldenSparks) {
        List(flakeCount) { i ->
            SnowflakeSeed(
                xFraction = ((i * 37 + 13) % 100) / 100f,
                yOffset = ((i * 53 + 7) % 100) / 100f,
                radius = 2.4f + (i % 4) * 1.1f,
                speed = 0.65f + (i % 5) * 0.16f,
                drift = 0.015f + (i % 3) * 0.01f,
                isGoldSparkle = includeGoldenSparks && i % 5 == 0
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "snowfall_transition")
    val progressState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snowfall_progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val progress = progressState.value

        seeds.forEach { flake ->
            val yFrac = (flake.yOffset + progress * flake.speed) % 1f
            val sway = sin((progress * 2f * PI + flake.yOffset * 6f).toDouble()).toFloat() * flake.drift
            val x = ((flake.xFraction + sway + 1f) % 1f) * w
            val y = yFrac * h

            if (flake.isGoldSparkle) {
                val glowAlpha = 0.35f + 0.35f * sin((progress * 6f * PI + flake.xFraction * 10f).toDouble()).toFloat()
                drawCircle(
                    color = FestivePalette.WarmLanternGlow.copy(alpha = glowAlpha.coerceIn(0.15f, 0.75f)),
                    radius = flake.radius * 2.1f,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = FestivePalette.SnowWhite.copy(alpha = 0.9f),
                    radius = flake.radius * 0.8f,
                    center = Offset(x, y)
                )
            } else {
                drawCircle(
                    color = FestivePalette.SnowWhite.copy(alpha = 0.72f),
                    radius = flake.radius,
                    center = Offset(x, y)
                )
            }
        }
    }
}

@Composable
fun FairyLightsGarland(
    modifier: Modifier = Modifier,
    bulbCount: Int = 9
) {
    val transition = rememberInfiniteTransition(label = "fairy_lights")
    val phaseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "twinkle_phase"
    )

    val bulbColors = remember {
        listOf(
            FestivePalette.RubyBell,
            FestivePalette.GoldBell,
            FestivePalette.PineBell,
            FestivePalette.FrostBlueBell,
            FestivePalette.WarmLanternGlow
        )
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f) return@Canvas
        val phase = phaseState.value

        // Gentle scalloped pine wire
        val path = Path().apply {
            moveTo(0f, h * 0.25f)
            val segments = 3
            val segW = w / segments
            for (i in 0 until segments) {
                quadraticTo(
                    x1 = segW * i + segW * 0.5f,
                    y1 = h * 0.85f,
                    x2 = segW * (i + 1),
                    y2 = h * 0.25f
                )
            }
        }
        drawPath(
            path = path,
            color = FestivePalette.PineBell.copy(alpha = 0.75f),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )

        for (i in 0 until bulbCount) {
            val t = (i + 0.5f) / bulbCount
            val x = t * w
            val localT = (t * 3f) % 1f
            val sag = 4f * localT * (1f - localT)
            val y = h * (0.28f + sag * 0.36f)
            val baseColor = bulbColors[i % bulbColors.size]
            val pulse = 0.55f + 0.45f * sin(((phase * 2f * PI) + i * 0.9f).toDouble()).toFloat()

            drawCircle(
                color = baseColor.copy(alpha = (pulse * 0.32f).coerceIn(0.1f, 0.4f)),
                radius = 12f,
                center = Offset(x, y + 4f)
            )
            drawCircle(
                color = baseColor,
                radius = 5.2f,
                center = Offset(x, y + 4f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = 1.8f,
                center = Offset(x - 1.5f, y + 2.5f)
            )
        }
    }
}

fun itemIconVector(type: ItemIconType): ImageVector = when (type) {
    ItemIconType.HONEY -> Icons.Rounded.AutoAwesome
    ItemIconType.SCROLL -> Icons.AutoMirrored.Rounded.MenuBook
    ItemIconType.KEY -> Icons.Rounded.VpnKey
    ItemIconType.MUSIC -> Icons.Rounded.MusicNote
    ItemIconType.COIL -> Icons.Rounded.ElectricBolt
    ItemIconType.STAR_PRISM -> Icons.Rounded.AutoAwesome
    ItemIconType.RIBBON -> Icons.Rounded.CardGiftcard
}

@Composable
fun FluffAvatarCanvas(
    isGlowing: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.36f

        // Soft sapphire-gold aura when Fluff is rescued and warm
        if (isGlowing) {
            drawCircle(
                color = FestivePalette.FrostBlueBell.copy(alpha = 0.24f),
                radius = r * 1.38f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = FestivePalette.WarmLanternGlow.copy(alpha = 0.3f),
                radius = r * 1.18f,
                center = Offset(cx, cy)
            )
        }

        // Fluffy cloud-like white silhouette tufts
        val tuftOffsets = listOf(
            Offset(-r * 0.55f, -r * 0.25f),
            Offset(r * 0.55f, -r * 0.25f),
            Offset(-r * 0.45f, r * 0.35f),
            Offset(r * 0.45f, r * 0.35f),
            Offset(0f, -r * 0.52f),
            Offset(0f, r * 0.46f)
        )
        tuftOffsets.forEach { off ->
            drawCircle(
                color = FestivePalette.SnowWhite,
                radius = r * 0.58f,
                center = Offset(cx + off.x, cy + off.y)
            )
        }
        drawCircle(
            color = FestivePalette.SnowWhite,
            radius = r * 0.88f,
            center = Offset(cx, cy)
        )

        // Dazzling oversized sapphire-blue eyes
        val eyeOffsetX = r * 0.34f
        val eyeY = cy - r * 0.06f
        val eyeRadius = r * 0.22f
        listOf(-eyeOffsetX, eyeOffsetX).forEach { dx ->
            drawCircle(
                color = FestivePalette.FrostBlueBell,
                radius = eyeRadius,
                center = Offset(cx + dx, eyeY)
            )
            drawCircle(
                color = Color.White,
                radius = eyeRadius * 0.38f,
                center = Offset(cx + dx - eyeRadius * 0.28f, eyeY - eyeRadius * 0.28f)
            )
        }

        // Tiny rosy blush cheeks
        drawCircle(
            color = FestivePalette.BerryRibbon.copy(alpha = 0.28f),
            radius = r * 0.14f,
            center = Offset(cx - r * 0.52f, cy + r * 0.2f)
        )
        drawCircle(
            color = FestivePalette.BerryRibbon.copy(alpha = 0.28f),
            radius = r * 0.14f,
            center = Offset(cx + r * 0.52f, cy + r * 0.2f)
        )
    }
}
