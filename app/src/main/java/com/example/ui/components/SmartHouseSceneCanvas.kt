package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.model.SmartHousePuzzleState
import com.example.model.SmartHouseView
import com.example.ui.theme.FestivePalette

/**
 * Interactive multi-view Sterling Smart House stage smoothly crossfading between:
 * - Great Room (Kitchen Island, Bay-Window Dining Nook & Leather Sectional)
 * - Kitchen & Open Glowing Pantry
 * - Double-Height Living Room & Blazing Stone Fireplace
 */
@Composable
fun SmartHouseSceneCanvas(
    smartHouseState: SmartHousePuzzleState,
    brassKeyFound: Boolean,
    modifier: Modifier = Modifier
) {
    // Brief dramatic house-wide light-dim flicker ("every bulb dims and flickers as if holding its breath")
    val flickerDim = remember { Animatable(0f) }
    LaunchedEffect(smartHouseState.fireplaceFlickerNonce) {
        if (smartHouseState.fireplaceFlickerNonce > 0) {
            flickerDim.snapTo(0f)
            flickerDim.animateTo(0.54f, tween(95))
            flickerDim.animateTo(0.14f, tween(70))
            flickerDim.animateTo(0.40f, tween(80))
            flickerDim.animateTo(0f, tween(220))
        }
    }

    val infinite = rememberInfiniteTransition(label = "smart_house_glows")
    val pulse by infinite.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hearth_pulse"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(
            targetState = smartHouseState.activeView,
            animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
            label = "smart_house_view_crossfade",
            modifier = Modifier.fillMaxSize()
        ) { view ->
            val resId = when (view) {
                SmartHouseView.GREAT_ROOM -> R.drawable.img_room_smart_house_great_room
                SmartHouseView.KITCHEN_PANTRY -> R.drawable.img_room_smart_house_kitchen_pantry
                SmartHouseView.LIVING_HEARTH -> R.drawable.img_room_smart_house_living_hearth
                SmartHouseView.UPSTAIRS_HALLWAY -> R.drawable.img_room_smart_house_living_hearth
            }
            val desc = when (view) {
                SmartHouseView.GREAT_ROOM -> "Sterling Smart House Dining and Great Room with round wooden table"
                SmartHouseView.KITCHEN_PANTRY -> "Sterling Smart House Kitchen with narrow wooden pantry door"
                SmartHouseView.LIVING_HEARTH -> "Sterling Smart House Double-Height Living Room with stone fireplace and loft balcony"
                SmartHouseView.UPSTAIRS_HALLWAY -> "Sterling Smart House Upstairs Hallway with unlabeled wall switches and ceiling hatch"
            }
            Image(
                painter = painterResource(id = resId),
                contentDescription = desc,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Subtle live lighting cues aligned to whichever Smart House view is active
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            if (smartHouseState.activeView == SmartHouseView.LIVING_HEARTH && smartHouseState.fireplaceLit) {
                val hearthCenter = Offset(w * 0.58f, h * 0.62f)
                val hearthRadius = w * 0.16f * (0.92f + 0.08f * pulse)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFB300).copy(alpha = 0.22f * pulse),
                            Color.Transparent
                        ),
                        center = hearthCenter,
                        radius = hearthRadius
                    ),
                    radius = hearthRadius,
                    center = hearthCenter
                )
            }

            if (smartHouseState.activeView == SmartHouseView.KITCHEN_PANTRY && smartHouseState.pantryOpen && !brassKeyFound) {
                val keyCenter = Offset(w * 0.17f, h * 0.56f)
                val keyRadius = w * 0.07f * pulse
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            FestivePalette.WarmLanternGlow.copy(alpha = 0.36f * pulse),
                            Color.Transparent
                        ),
                        center = keyCenter,
                        radius = keyRadius
                    ),
                    radius = keyRadius,
                    center = keyCenter
                )
            }

            if (flickerDim.value > 0.005f) {
                drawRect(color = Color(0xFF0A0D14).copy(alpha = flickerDim.value))
            }
        }
    }
}
