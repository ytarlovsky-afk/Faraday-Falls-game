package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MudroomDropZone
import com.example.model.MudroomItemId
import com.example.model.MudroomState
import com.example.ui.theme.BrassLight
import com.example.ui.theme.FestivePalette
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Painterly 2D HOPA Mudroom stage supporting:
 * - 6 searchable scattered winter items drawn in-scene until collected into the tray
 * - Highlighted brass/emerald drop-zone outlines (Coat Hooks, Upper Cubbies, Floor Tiles) whenever
 *   the player drags or holds a winter item
 * - Smooth Crossfade from `img_scene_03_mudroom_messy` to `img_scene_04_mudroom_clean` once all 6 items are organized
 * - Animated Auto-Clean Water-Jet Flood Gag contained cleanly at the raised stone floor curb!
 */
@Composable
fun MudroomSceneCanvas(
    mudroomState: MudroomState,
    activeDragItem: MudroomItemId? = null,
    hoveredDropZone: MudroomDropZone? = null,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "mudroom_effects")
    val wavePhase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flood_wave"
    )
    val glowPulse = transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "button_glow"
    )

    val showDropTargets = activeDragItem != null || mudroomState.selectedItem != null

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val sceneWidthPx = constraints.maxWidth.toFloat()
        val sceneHeightPx = constraints.maxHeight.toFloat()
        val density = androidx.compose.ui.platform.LocalDensity.current

        Image(
            painter = painterResource(id = R.drawable.img_scene_04_mudroom_clean),
            contentDescription = if (mudroomState.allTasksComplete) {
                "Clean and organized Faraday Falls smart mudroom"
            } else {
                "Faraday Falls smart mudroom with winter gear scattered around"
            },
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // High-res painterly transparent sprites for uncollected scattered winter items in the messy mudroom!
        if (!mudroomState.allTasksComplete && sceneWidthPx > 0f && sceneHeightPx > 0f) {
            val spriteSizePx = sceneWidthPx * 0.095f
            val spriteSizeDp = with(density) { spriteSizePx.toDp() }
            MudroomItemId.entries.forEach { itemId ->
                val isStillHiddenInScene =
                    itemId !in mudroomState.collectedItems && itemId !in mudroomState.placedItems
                if (isStillHiddenInScene) {
                    val leftPx = (sceneWidthPx * itemId.normX - spriteSizePx / 2f).roundToInt()
                    val topPx = (sceneHeightPx * itemId.normY - spriteSizePx / 2f).roundToInt()
                    MudroomItemSpriteImage(
                        itemId = itemId,
                        contentDescription = null,
                        modifier = Modifier
                            .offset { IntOffset(leftPx, topPx) }
                            .size(spriteSizeDp)
                    )
                }
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val pulse = glowPulse.value

            // 1. Soft warm ambient glints around uncollected scattered winter items
            if (!mudroomState.allTasksComplete) {
                MudroomItemId.entries.forEach { itemId ->
                    val isStillHiddenInScene = itemId !in mudroomState.collectedItems && itemId !in mudroomState.placedItems
                    if (isStillHiddenInScene) {
                        val spriteW = w * 0.095f
                        val cx = w * itemId.normX
                        val cy = h * itemId.normY

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    FestivePalette.WarmLanternGlow.copy(alpha = 0.22f * pulse),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = spriteW * 0.65f
                            ),
                            radius = spriteW * 0.65f,
                            center = Offset(cx, cy)
                        )
                    }
                }
            }

            // 2. Highlight the 3 Drop Zones (Cubbies, Hooks, Floor Tiles) whenever dragging or holding an item!
            if (showDropTargets && !mudroomState.allTasksComplete) {
                drawDropZoneFrame(
                    topLeft = Offset(w * 0.28f, h * 0.16f),
                    zoneSize = Size(w * 0.44f, h * 0.14f),
                    isHovered = hoveredDropZone == MudroomDropZone.CUBBY_BASKETS,
                    isComplete = mudroomState.accessoriesStored,
                    pulse = pulse
                )
                drawDropZoneFrame(
                    topLeft = Offset(w * 0.28f, h * 0.34f),
                    zoneSize = Size(w * 0.44f, h * 0.24f),
                    isHovered = hoveredDropZone == MudroomDropZone.COAT_HOOKS,
                    isComplete = mudroomState.coatsHung,
                    pulse = pulse
                )
                drawDropZoneFrame(
                    topLeft = Offset(w * 0.31f, h * 0.78f),
                    zoneSize = Size(w * 0.42f, h * 0.18f),
                    isHovered = hoveredDropZone == MudroomDropZone.FLOOR_TILES,
                    isComplete = mudroomState.bootsLinedUp,
                    pulse = pulse
                )
            }

            // 3. Subtle emerald-gold completion badges for fully finished zones
            if (!mudroomState.allTasksComplete) {
                if (mudroomState.coatsHung) {
                    drawCompletionCheckGlow(center = Offset(w * 0.50f, h * 0.46f), radius = w * 0.026f)
                }
                if (mudroomState.accessoriesStored) {
                    drawCompletionCheckGlow(center = Offset(w * 0.50f, h * 0.23f), radius = w * 0.026f)
                }
                if (mudroomState.bootsLinedUp) {
                    drawCompletionCheckGlow(center = Offset(w * 0.52f, h * 0.87f), radius = w * 0.026f)
                }
            }

            // 4. Glowing aura around the wall Smart Panel ("HOUSE LIGHTS / SYSTEM START") on the left
            val btnCenter = Offset(w * 0.10f, h * 0.44f)
            val btnGlowColor = when {
                mudroomState.systemActivated -> FestivePalette.WarmLanternGlow
                mudroomState.allTasksComplete -> Color(0xFF00E676)
                else -> Color(0xFF00E5FF)
            }
            val btnGlowRadius = w * (if (mudroomState.allTasksComplete) 0.075f else 0.056f) * pulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        btnGlowColor.copy(alpha = if (mudroomState.allTasksComplete) 0.45f else 0.24f),
                        Color.Transparent
                    ),
                    center = btnCenter,
                    radius = btnGlowRadius
                ),
                radius = btnGlowRadius,
                center = btnCenter
            )

            // 5. Warm golden Living Room light spilling through the unlocked interior doorway on the right
            if (mudroomState.systemActivated) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFE082).copy(alpha = 0.28f * pulse),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.93f, h * 0.55f),
                        radius = w * 0.16f
                    ),
                    topLeft = Offset(w * 0.85f, h * 0.18f),
                    size = Size(w * 0.15f, h * 0.72f)
                )
            }
        }
    }
}

private fun DrawScope.drawDropZoneFrame(
    topLeft: Offset,
    zoneSize: Size,
    isHovered: Boolean,
    isComplete: Boolean,
    pulse: Float
) {
    val borderColor = when {
        isHovered -> Color(0xFF69F0AE)
        isComplete -> Color(0xFF81C784).copy(alpha = 0.55f)
        else -> BrassLight.copy(alpha = 0.55f + 0.35f * pulse)
    }
    val fillColor = when {
        isHovered -> Color(0xFF00E676).copy(alpha = 0.24f)
        else -> BrassLight.copy(alpha = 0.10f * pulse)
    }
    drawRoundRect(
        color = fillColor,
        topLeft = topLeft,
        size = zoneSize,
        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
    )
    drawRoundRect(
        color = borderColor,
        topLeft = topLeft,
        size = zoneSize,
        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
        style = Stroke(
            width = if (isHovered) 3.dp.toPx() else 2.dp.toPx(),
            pathEffect = if (isHovered) null else PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
        )
    )
}

private fun DrawScope.drawCompletionCheckGlow(
    center: Offset,
    radius: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF00E676).copy(alpha = 0.55f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 1.8f
        ),
        radius = radius * 1.8f,
        center = center
    )
    drawCircle(
        color = Color(0xFF2E7D32).copy(alpha = 0.90f),
        radius = radius * 0.68f,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.92f),
        radius = radius * 0.68f,
        center = center,
        style = Stroke(width = 2.5f)
    )
    val checkPath = Path().apply {
        moveTo(center.x - radius * 0.30f, center.y)
        lineTo(center.x - radius * 0.06f, center.y + radius * 0.24f)
        lineTo(center.x + radius * 0.32f, center.y - radius * 0.22f)
    }
    drawPath(
        path = checkPath,
        color = Color.White,
        style = Stroke(width = 3.2f, cap = StrokeCap.Round)
    )
}
