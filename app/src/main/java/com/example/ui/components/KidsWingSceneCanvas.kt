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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.model.KidsWingSubRoom
import kotlin.math.PI
import kotlin.math.sin

/**
 * Interactive book-accurate canvas for Chapters 3 & 4 (Upstairs Kids' Wing):
 * smoothly crossfades across all three upstairs rooms:
 * - Aurora & Marine Science Lab Bedroom (with secret crawl tunnel)
 * - Starry Constellation Nest Bedroom (connected via the secret tunnel)
 * - Bioluminescent Ocean Jack-and-Jill Bathroom (with floating rainbow bubbles)
 */
@Composable
fun KidsWingSceneCanvas(
    subRoom: KidsWingSubRoom,
    auroraOn: Boolean,
    bubblesActive: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "kids_wing_fx")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "kids_fx_phase"
    )

    Box(modifier = modifier) {
        Crossfade(
            targetState = subRoom,
            animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
            label = "kids_wing_subroom_crossfade",
            modifier = Modifier.fillMaxSize()
        ) { activeRoom ->
            val resId = when (activeRoom) {
                KidsWingSubRoom.AURORA_LAB -> R.drawable.img_room_kids_ayla_aurora
                KidsWingSubRoom.STARRY_NEST -> R.drawable.img_room_kids_zoey_stars
                KidsWingSubRoom.OCEAN_BATHROOM -> R.drawable.img_room_kids_ocean_bath
            }
            val desc = when (activeRoom) {
                KidsWingSubRoom.AURORA_LAB -> "Upstairs Kids' Wing Aurora and Marine Science Bedroom with secret crawl tunnel"
                KidsWingSubRoom.STARRY_NEST -> "Upstairs Kids' Wing Starry Constellation Nest Bedroom with secret crawl tunnel"
                KidsWingSubRoom.OCEAN_BATHROOM -> "Upstairs Kids' Wing Bioluminescent Ocean Jack-and-Jill Bathroom"
            }
            Image(
                painter = painterResource(id = resId),
                contentDescription = desc,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (auroraOn && subRoom == KidsWingSubRoom.AURORA_LAB) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val pulse = 0.5f + 0.5f * sin(phase * 2.0 * PI).toFloat()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF5AE4A7).copy(alpha = 0.12f + pulse * 0.10f),
                            Color(0xFF9C6BFF).copy(alpha = 0.08f + pulse * 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.50f, h * 0.14f),
                        radius = w * 0.42f
                    ),
                    radius = w * 0.42f,
                    center = Offset(w * 0.50f, h * 0.14f)
                )
            }
        }
    }
}
