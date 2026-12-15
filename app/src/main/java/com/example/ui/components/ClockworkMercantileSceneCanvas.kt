package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GeneralGroceryAisle
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

// Exact normalized bounds of the central rotating wooden cabinet bay on the 1672x941 artwork
private const val BAY_LEFT = 0.474f
private const val BAY_TOP = 0.236f
private const val BAY_WIDTH = 0.240f
private const val BAY_HEIGHT = 0.426f

private data class RegisterButtonSpec(
    val aisle: GeneralGroceryAisle,
    val centerX: Float,
    val centerY: Float,
    val width: Float,
    val height: Float
)

// Exact pixel-measured hitboxes covering each glowing lamp + painted serif label on the 1672x941 Aisle Control panel
private val REGISTER_BUTTONS = listOf(
    RegisterButtonSpec(GeneralGroceryAisle.CEREAL, 0.758f, 0.622f, 0.062f, 0.028f),
    RegisterButtonSpec(GeneralGroceryAisle.DRY_GOODS, 0.756f, 0.650f, 0.068f, 0.028f),
    RegisterButtonSpec(GeneralGroceryAisle.BAKING, 0.748f, 0.678f, 0.064f, 0.028f),
    RegisterButtonSpec(GeneralGroceryAisle.CANNED, 0.743f, 0.707f, 0.066f, 0.028f),
    RegisterButtonSpec(GeneralGroceryAisle.SNACKS, 0.738f, 0.737f, 0.066f, 0.028f),
    RegisterButtonSpec(GeneralGroceryAisle.HOUSEHOLD, 0.738f, 0.768f, 0.074f, 0.029f)
)

@DrawableRes
fun drawableForGroceryAisle(aisle: GeneralGroceryAisle): Int = when (aisle) {
    GeneralGroceryAisle.CEREAL -> R.drawable.img_mercantile_cereal
    GeneralGroceryAisle.DRY_GOODS -> R.drawable.img_mercantile_dry_goods
    GeneralGroceryAisle.BAKING -> R.drawable.img_mercantile_baking
    GeneralGroceryAisle.CANNED -> R.drawable.img_mercantile_canned
    GeneralGroceryAisle.SNACKS -> R.drawable.img_mercantile_snacks
    GeneralGroceryAisle.HOUSEHOLD -> R.drawable.img_mercantile_household
}

/**
 * Interactive painted canvas for Chapter 10 (The Clockwork Mercantile / Faraday Falls General Grocery).
 * Displays the exact painted scene matching [selectedAisle] (including the illuminated brass Aisle Control
 * lamp, "Today's Selection" chalkboard, and warm store lighting) while performing a smooth 3D cylindrical
 * horizontal rotation inside the central rotating wooden cabinet bay whenever switching aisles.
 */
@Composable
fun ClockworkMercantileSceneCanvas(
    selectedAisle: GeneralGroceryAisle,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    var settledAisle by remember { mutableStateOf(selectedAisle) }
    var exitingAisle by remember { mutableStateOf<GeneralGroceryAisle?>(null) }
    var spinDirection by remember { mutableIntStateOf(1) }
    val spinProgress = remember { Animatable(1f) }

    LaunchedEffect(selectedAisle) {
        if (selectedAisle != settledAisle) {
            val prev = settledAisle
            val count = GeneralGroceryAisle.entries.size
            val diff = (selectedAisle.ordinal - prev.ordinal + count) % count
            spinDirection = if (diff <= count / 2) 1 else -1
            exitingAisle = prev
            settledAisle = selectedAisle
            spinProgress.snapTo(0f)
            spinProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing)
            )
            exitingAisle = null
        }
    }

    BoxWithConstraints(
        modifier = modifier.testTag("clockwork_mercantile_scene_canvas")
    ) {
        val fullW = constraints.maxWidth
        val fullH = constraints.maxHeight

        // Full-bleed painted scene for the active aisle (keeps register lamp, chalkboard, & lighting synced)
        Image(
            painter = painterResource(id = drawableForGroceryAisle(selectedAisle)),
            contentDescription = "Faraday Falls General Grocery showing the ${selectedAisle.label} rotating aisle",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Clipped 3D cylindrical drum turn strictly inside the central wooden shelf bay
        val fromAisle = exitingAisle
        val progress = spinProgress.value
        if (fromAisle != null && progress < 0.999f && fullW > 0 && fullH > 0) {
            val bayLeftPx = (fullW * BAY_LEFT).roundToInt()
            val bayTopPx = (fullH * BAY_TOP).roundToInt()
            val bayW = (fullW * BAY_WIDTH).roundToInt().coerceAtLeast(1)
            val bayH = (fullH * BAY_HEIGHT).roundToInt().coerceAtLeast(1)
            val inv = 1f - progress
            val dir = spinDirection.toFloat()

            Box(
                modifier = Modifier
                    .layout { measurable, _ ->
                        val placeable = measurable.measure(Constraints.fixed(bayW, bayH))
                        layout(placeable.width, placeable.height) {
                            placeable.placeRelative(bayLeftPx, bayTopPx)
                        }
                    }
                    .clipToBounds()
                    .background(Color(0xFF1E1108))
            ) {
                // Exiting aisle shelf slice
                BayAlignedArtworkSlice(
                    drawableRes = drawableForGroceryAisle(fromAisle),
                    fullW = fullW,
                    fullH = fullH,
                    bayLeftPx = bayLeftPx,
                    bayTopPx = bayTopPx,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = -dir * progress * bayW * 0.94f
                            rotationY = -dir * progress * 52f
                            scaleX = 1f - 0.14f * progress
                            scaleY = 1f - 0.03f * progress
                            alpha = (1f - progress * 1.15f).coerceIn(0f, 1f)
                            cameraDistance = 14f * density
                        }
                )

                // Entering aisle shelf slice
                BayAlignedArtworkSlice(
                    drawableRes = drawableForGroceryAisle(selectedAisle),
                    fullW = fullW,
                    fullH = fullH,
                    bayLeftPx = bayLeftPx,
                    bayTopPx = bayTopPx,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = dir * inv * bayW * 0.94f
                            rotationY = dir * inv * 52f
                            scaleX = 1f - 0.14f * inv
                            scaleY = 1f - 0.03f * inv
                            alpha = ((progress - 0.06f) / 0.94f).coerceIn(0f, 1f)
                            cameraDistance = 14f * density
                        }
                )

                // Cylindrical cabinet depth shading while turning
                val shadeStrength = sin(progress * PI).toFloat().coerceIn(0f, 1f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.56f * shadeStrength),
                                0.16f to Color.Black.copy(alpha = 0.16f * shadeStrength),
                                0.50f to Color.Transparent,
                                0.84f to Color.Black.copy(alpha = 0.16f * shadeStrength),
                                1.0f to Color.Black.copy(alpha = 0.56f * shadeStrength)
                            )
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun BayAlignedArtworkSlice(
    @DrawableRes drawableRes: Int,
    fullW: Int,
    fullH: Int,
    bayLeftPx: Int,
    bayTopPx: Int,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.clipToBounds()) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.layout { measurable, _ ->
                val placeable = measurable.measure(Constraints.fixed(fullW, fullH))
                layout(placeable.width, placeable.height) {
                    placeable.placeRelative(-bayLeftPx, -bayTopPx)
                }
            }
        )
    }
}

/**
 * Transparent clickable hitboxes aligned directly over all 6 brass Aisle Control cash register rows
 * so players can tap any button or label on the register to immediately rotate the aisle.
 */
@Composable
fun ClockworkMercantileRegisterOverlay(
    selectedAisle: GeneralGroceryAisle,
    onSelectAisle: (GeneralGroceryAisle) -> Unit,
    debugHotspots: Boolean = false,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val fullW = constraints.maxWidth
        val fullH = constraints.maxHeight
        if (fullW <= 0 || fullH <= 0) return@BoxWithConstraints

        val density = LocalDensity.current
        REGISTER_BUTTONS.forEach { spec ->
            val isSelected = selectedAisle == spec.aisle
            val btnW = (spec.width * fullW).roundToInt().coerceAtLeast(1)
            val btnH = (spec.height * fullH).roundToInt().coerceAtLeast(1)
            val leftPx = (spec.centerX * fullW - btnW / 2f).roundToInt()
            val topPx = (spec.centerY * fullH - btnH / 2f).roundToInt()
            val btnWDp = with(density) { btnW.toDp() }
            val btnHDp = with(density) { btnH.toDp() }
            val interactionSource = remember(spec.aisle) { MutableInteractionSource() }
            val isHovered by interactionSource.collectIsHoveredAsState()
            val shape = RoundedCornerShape(percent = 50)

            Box(
                modifier = Modifier
                    .offset { IntOffset(leftPx, topPx) }
                    .size(btnWDp, btnHDp)
                    .clip(shape)
                    .hoverable(interactionSource = interactionSource)
                    .then(
                        when {
                            debugHotspots -> Modifier
                                .background(Color(0xFF00E5FF).copy(alpha = 0.28f))
                                .border(1.5.dp, Color(0xFFFFD875), RoundedCornerShape(4.dp))
                            isHovered -> Modifier
                                .background(Color(0xFFFFE082).copy(alpha = 0.16f))
                                .border(1.2.dp, Color(0xFFFFE082).copy(alpha = 0.85f), shape)
                            isSelected -> Modifier.border(
                                width = 1.dp,
                                color = Color(0xFFFFD875).copy(alpha = 0.55f),
                                shape = shape
                            )
                            else -> Modifier
                        }
                    )
                    .semantics {
                        contentDescription = "Rotate aisle to ${spec.aisle.label}"
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true, color = Color(0xFFFFE082)),
                        role = Role.Button,
                        onClick = { onSelectAisle(spec.aisle) }
                    )
                    .testTag("mercantile_register_btn_${spec.aisle.name.lowercase()}"),
                contentAlignment = Alignment.CenterStart
            ) {
                if (debugHotspots) {
                    Text(
                        text = "${spec.aisle.label} (${(spec.centerX * 100).roundToInt()}%,${(spec.centerY * 100).roundToInt()}%)",
                        fontSize = 6.sp,
                        lineHeight = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.78f))
                            .padding(horizontal = 2.dp)
                    )
                }
            }
        }
    }
}
