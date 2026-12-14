package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.ExpressRegion
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Architectural normalized polygon & bounding masks derived directly from the 10 canonical
 * Faraday Falls room backgrounds so falling snow stays strictly inside glass window panes,
 * fireplace/oven flames stay strictly inside hearth openings, and every particle emitter stays
 * aligned to its exact prop.
 */
object SceneArchitecturalMasks {
    /** Exact glass pane polygons (normalized 0..1) for Sterling Living Room (17595.png) left cathedral windows. */
    val livingRoomWindowPolygons: List<List<Offset>> = listOf(
        // Upper cathedral tier
        listOf(Offset(0.025f, 0.005f), Offset(0.048f, 0.005f), Offset(0.048f, 0.095f), Offset(0.025f, 0.080f)),
        listOf(Offset(0.068f, 0.005f), Offset(0.152f, 0.005f), Offset(0.152f, 0.175f), Offset(0.068f, 0.115f)),
        listOf(Offset(0.174f, 0.015f), Offset(0.210f, 0.060f), Offset(0.238f, 0.130f), Offset(0.238f, 0.235f), Offset(0.174f, 0.192f)),
        // Middle cathedral tier
        listOf(Offset(0.020f, 0.138f), Offset(0.045f, 0.155f), Offset(0.045f, 0.305f), Offset(0.020f, 0.295f)),
        listOf(Offset(0.068f, 0.170f), Offset(0.152f, 0.228f), Offset(0.152f, 0.358f), Offset(0.068f, 0.318f)),
        listOf(Offset(0.176f, 0.244f), Offset(0.238f, 0.288f), Offset(0.238f, 0.400f), Offset(0.176f, 0.370f)),
        // Lower mountain-view tier (stopping strictly above sofa & wood sill)
        listOf(Offset(0.018f, 0.372f), Offset(0.044f, 0.382f), Offset(0.044f, 0.720f), Offset(0.018f, 0.728f)),
        listOf(Offset(0.070f, 0.395f), Offset(0.152f, 0.422f), Offset(0.152f, 0.715f), Offset(0.070f, 0.735f)),
        listOf(Offset(0.176f, 0.432f), Offset(0.238f, 0.452f), Offset(0.238f, 0.695f), Offset(0.176f, 0.710f))
    )

    /** Exact stone firebox opening bounds (normalized) in Sterling Living Room (17595.png). */
    val livingRoomFireboxBounds: Rect = Rect(left = 0.530f, top = 0.628f, right = 0.626f, bottom = 0.726f)

    /** Exact glass pane polygons (normalized 0..1) for Sterling Kitchen (17594.png). */
    val kitchenWindowPolygons: List<List<Offset>> = listOf(
        // Slanted clerestory panes above timber beam
        listOf(Offset(0.268f, 0.002f), Offset(0.365f, 0.002f), Offset(0.365f, 0.064f), Offset(0.268f, 0.022f)),
        listOf(Offset(0.395f, 0.002f), Offset(0.498f, 0.002f), Offset(0.498f, 0.118f), Offset(0.395f, 0.076f)),
        listOf(Offset(0.520f, 0.002f), Offset(0.596f, 0.002f), Offset(0.596f, 0.160f), Offset(0.520f, 0.128f)),
        listOf(Offset(0.614f, 0.002f), Offset(0.674f, 0.002f), Offset(0.674f, 0.194f), Offset(0.614f, 0.168f)),
        listOf(Offset(0.692f, 0.032f), Offset(0.734f, 0.145f), Offset(0.734f, 0.222f), Offset(0.692f, 0.202f)),
        // Upper-right gable panes
        listOf(Offset(0.862f, 0.112f), Offset(0.935f, 0.002f), Offset(0.935f, 0.142f), Offset(0.862f, 0.165f)),
        listOf(Offset(0.958f, 0.002f), Offset(0.998f, 0.002f), Offset(0.998f, 0.120f), Offset(0.958f, 0.135f)),
        // Kitchen sink window glass
        listOf(Offset(0.708f, 0.382f), Offset(0.782f, 0.376f), Offset(0.782f, 0.578f), Offset(0.708f, 0.574f)),
        // Right bay dining nook panes (stopping strictly above cushions)
        listOf(Offset(0.868f, 0.354f), Offset(0.922f, 0.366f), Offset(0.922f, 0.605f), Offset(0.868f, 0.610f)),
        listOf(Offset(0.946f, 0.368f), Offset(0.998f, 0.368f), Offset(0.998f, 0.605f), Offset(0.946f, 0.605f))
    )

    /** Exact glass pane polygons for The Rising Spoon (17596.png): arched booth window + glass door. */
    val risingSpoonWindowPolygons: List<List<Offset>> = listOf(
        // Large arched bakery window strictly above red booth backrest
        listOf(
            Offset(0.758f, 0.456f),
            Offset(0.758f, 0.215f),
            Offset(0.785f, 0.165f),
            Offset(0.822f, 0.128f),
            Offset(0.862f, 0.112f),
            Offset(0.885f, 0.116f),
            Offset(0.885f, 0.456f)
        ),
        // Far-right glass door panes
        listOf(
            Offset(0.922f, 0.160f),
            Offset(0.978f, 0.140f),
            Offset(0.978f, 0.625f),
            Offset(0.922f, 0.605f)
        )
    )

    /** Exact arched brick oven firebox opening bounds (normalized) in The Rising Spoon (17596.png). */
    val risingSpoonOvenMouthBounds: Rect = Rect(left = 0.548f, top = 0.406f, right = 0.623f, bottom = 0.452f)

    /** Exact glass pane polygons for Faraday Falls General Grocery (17598.png). */
    val generalGroceryWindowPolygons: List<List<Offset>> = listOf(
        // Small back-wall arched clerestory window
        listOf(
            Offset(0.316f, 0.342f),
            Offset(0.335f, 0.296f),
            Offset(0.368f, 0.280f),
            Offset(0.388f, 0.292f),
            Offset(0.388f, 0.345f),
            Offset(0.316f, 0.352f)
        ),
        // Far-right arched door transom glass
        listOf(
            Offset(0.882f, 0.092f),
            Offset(0.925f, 0.018f),
            Offset(0.985f, 0.008f),
            Offset(0.994f, 0.085f),
            Offset(0.882f, 0.105f)
        ),
        // Far-right glass door panes (above wooden kick panel)
        listOf(
            Offset(0.912f, 0.155f),
            Offset(0.986f, 0.135f),
            Offset(0.986f, 0.685f),
            Offset(0.912f, 0.660f)
        )
    )

    /** Exact clear-glass bay window polygon for Faraday Falls Apothecary (17597.png). */
    val apothecaryWindowPolygons: List<List<Offset>> = listOf(
        listOf(
            Offset(0.724f, 0.505f),
            Offset(0.724f, 0.245f),
            Offset(0.752f, 0.218f),
            Offset(0.806f, 0.202f),
            Offset(0.865f, 0.185f),
            Offset(0.885f, 0.195f),
            Offset(0.885f, 0.495f)
        )
    )
}

/**
 * Pure percentage-based DrawScope renderers for all 10 canonical Faraday Falls scenes.
 * Every coordinate is expressed as a fraction of [DrawScope.size] and strictly clipped to
 * architectural boundaries so animations align across all screen sizes and zoom/pan levels.
 */

// 1. Whistle-Stop World Kitchen (17601.png)
internal fun DrawScope.drawWhistleStopEffects(
    phase: Float,
    hideAmbientTrains: Boolean = false
) {
    val w = size.width
    val h = size.height

    // Emerald-and-oak central Irish Pub booth deck seated cleanly between Italia & Paris
    drawIrishPubBoothDeck()

    // Full coupled miniature trains (vintage locomotive with puffing smokestack + 4 coupled cars)
    // gliding smoothly around all 5 curved U-bend booth tracks in perspective
    if (!hideAmbientTrains) {
        val aspect = if (h > 0f) w / h else 16f / 9f
        clipRect(left = 0f, top = h * 0.42f, right = w, bottom = h * 0.82f) {
            ExpressRegion.entries.forEach { region ->
                val accent = Color(region.accentHex)
                val headT = (trainBasePhaseFor(region) + phase) % 1f
                val locoPose = sampleWhistleStopTrackPose(region, headT - TrainConsistOffsets.LOCOMOTIVE, aspect)
                val dish1Pose = sampleWhistleStopTrackPose(region, headT - TrainConsistOffsets.DISH_CAR_1, aspect)
                val dish2Pose = sampleWhistleStopTrackPose(region, headT - TrainConsistOffsets.DISH_CAR_2, aspect)
                val flatcarPose = sampleWhistleStopTrackPose(region, headT - TrainConsistOffsets.RETURN_FLATCAR, aspect)
                val caboosePose = sampleWhistleStopTrackPose(region, headT - TrainConsistOffsets.CABOOSE, aspect)

                // Draw brass coupling bars first underneath cars
                drawTrainCouplingLink(locoPose, dish1Pose)
                drawTrainCouplingLink(dish1Pose, dish2Pose)
                drawTrainCouplingLink(dish2Pose, flatcarPose)
                drawTrainCouplingLink(flatcarPose, caboosePose)

                // Sort consist units back-to-front by screen Y for authentic 2.5D perspective overlap
                val units = listOf(
                    Triple(caboosePose.position.y, 4, caboosePose),
                    Triple(flatcarPose.position.y, 3, flatcarPose),
                    Triple(dish2Pose.position.y, 2, dish2Pose),
                    Triple(dish1Pose.position.y, 1, dish1Pose),
                    Triple(locoPose.position.y, 0, locoPose)
                ).sortedBy { it.first }

                units.forEach { (_, kind, pose) ->
                    when (kind) {
                        0 -> drawVintageLocomotive(pose = pose, regionAccent = accent, steamPhase = phase)
                        1, 2 -> drawDishFlatcar(pose = pose, regionAccent = accent, clocheLifted = false)
                        3 -> drawReturnFlatcar(pose = pose, plateLoaded = false, highlighted = false)
                        4 -> drawMiniCaboose(pose = pose, regionAccent = accent)
                    }
                }
            }
        }
    }

    // Golden shimmer strictly clipped to the Dessert World chocolate fountain tiers (upper-right alcove)
    val fountainRect = Rect(w * 0.798f, h * 0.362f, w * 0.858f, h * 0.468f)
    clipRect(fountainRect.left, fountainRect.top, fountainRect.right, fountainRect.bottom) {
        val fCx = w * 0.828f
        val fTopY = h * 0.368f
        val fBotY = h * 0.464f
        val fountainPulse = 0.5f + 0.5f * sin(phase * 4.0 * PI).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD54F).copy(alpha = 0.24f + fountainPulse * 0.14f),
                    Color.Transparent
                ),
                center = Offset(fCx, (fTopY + fBotY) * 0.5f),
                radius = w * 0.036f
            ),
            radius = w * 0.036f,
            center = Offset(fCx, (fTopY + fBotY) * 0.5f)
        )
        for (i in 0 until 9) {
            val dropT = (phase * 1.6f + i * 0.11f) % 1f
            val spread = ((i % 5) - 2) * w * 0.0055f * (0.35f + dropT * 0.85f)
            val dx = fCx + spread
            val dy = fTopY + (fBotY - fTopY) * dropT
            val sparkA = (1f - abs(dropT - 0.5f) * 1.6f).coerceIn(0.15f, 0.85f)
            drawCircle(
                color = Color(0xFFFFECB3).copy(alpha = sparkA),
                radius = w * 0.0026f,
                center = Offset(dx, dy)
            )
        }
    }
}

// 2. Sterling Rock Lab (17602.png)
internal fun DrawScope.drawRockLabEffects(phase: Float) {
    val w = size.width
    val h = size.height

    // Rhythmic bioluminescent cyan energy pulse clipped strictly to the cavern crystal vein fissure
    val crystalVeinPolygon = polygonPath(
        listOf(
            Offset(0.360f, 0.118f),
            Offset(0.320f, 0.280f),
            Offset(0.285f, 0.425f),
            Offset(0.222f, 0.535f),
            Offset(0.188f, 0.510f),
            Offset(0.224f, 0.355f),
            Offset(0.282f, 0.220f),
            Offset(0.335f, 0.115f)
        )
    )
    clipPath(crystalVeinPolygon) {
        val veinPoints = listOf(
            Offset(w * 0.345f, h * 0.140f),
            Offset(w * 0.302f, h * 0.258f),
            Offset(w * 0.260f, h * 0.372f),
            Offset(w * 0.232f, h * 0.448f),
            Offset(w * 0.208f, h * 0.508f)
        )
        val basePulse = 0.5f + 0.5f * sin(phase * 2.0 * PI).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF40E8FF).copy(alpha = 0.28f + basePulse * 0.18f),
                    Color(0xFF0091EA).copy(alpha = 0.12f + basePulse * 0.08f),
                    Color.Transparent
                ),
                center = Offset(w * 0.260f, h * 0.372f),
                radius = w * 0.085f
            ),
            radius = w * 0.085f,
            center = Offset(w * 0.260f, h * 0.372f)
        )
        veinPoints.forEachIndexed { idx, pt ->
            val segWave = 0.5f + 0.5f * sin((phase * 2.0 * PI) - idx * 0.95).toFloat()
            val r = w * (0.018f + segWave * 0.015f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFB2F5FF).copy(alpha = 0.46f * segWave),
                        Color(0xFF00B8D4).copy(alpha = 0.18f * segWave),
                        Color.Transparent
                    ),
                    center = pt,
                    radius = r
                ),
                radius = r,
                center = pt
            )
        }
    }

    // Gentle bubbles clipped strictly inside each circular/cylindrical distillation glass flask
    val flaskBounds = listOf(
        Rect(w * 0.075f, h * 0.600f, w * 0.112f, h * 0.672f), // Lower-left round-bottom flask
        Rect(w * 0.346f, h * 0.502f, w * 0.371f, h * 0.556f), // Mid-left bench flask
        Rect(w * 0.422f, h * 0.588f, w * 0.442f, h * 0.630f), // Center workbench flask
        Rect(w * 0.742f, h * 0.492f, w * 0.773f, h * 0.556f)  // Right counter bell flask
    )
    flaskBounds.forEachIndexed { fIdx, rect ->
        val bulbClip = Path().apply { addOval(rect) }
        clipPath(bulbClip) {
            for (b in 0 until 4) {
                val t = (phase * 1.4f + b * 0.25f + fIdx * 0.19f) % 1f
                val bx = rect.center.x + sin((t * 3.0 + b) * PI).toFloat() * rect.width * 0.22f
                val by = rect.bottom - t * rect.height
                val br = w * (0.0020f + (b % 2) * 0.0010f)
                drawCircle(
                    color = Color(0xFFFFF3C4).copy(alpha = (1f - t) * 0.78f),
                    radius = br,
                    center = Offset(bx, by)
                )
            }
        }
    }

    // Warm flame flicker strictly clipped to the glass burner wick beneath the left round flask
    clipRect(left = w * 0.080f, top = h * 0.688f, right = w * 0.108f, bottom = h * 0.734f) {
        val burner = Offset(w * 0.094f, h * 0.713f)
        val flameWave = 0.5f + 0.5f * sin(phase * 10.0 * PI).toFloat()
        val flameR = w * (0.013f + flameWave * 0.005f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF176).copy(alpha = 0.72f),
                    Color(0xFFFF9800).copy(alpha = 0.36f + flameWave * 0.14f),
                    Color.Transparent
                ),
                center = burner,
                radius = flameR
            ),
            radius = flameR,
            center = burner
        )
    }
}

// 3. The Little Sprouts Depot (17599.png)
internal fun DrawScope.drawLittleSproutsEffects(phase: Float) {
    val w = size.width
    val h = size.height

    // Sparkling water ripples strictly clipped inside the stone Sensory Garden water basin
    val basinRect = Rect(w * 0.556f, h * 0.580f, w * 0.630f, h * 0.636f)
    clipPath(Path().apply { addOval(basinRect) }) {
        val poolCenter = basinRect.center
        for (ring in 0 until 3) {
            val t = (phase + ring * 0.33f) % 1f
            val rx = basinRect.width * (0.14f + t * 0.38f)
            val ry = basinRect.height * (0.14f + t * 0.38f)
            drawOval(
                color = Color(0xFFB3E5FC).copy(alpha = (1f - t) * 0.58f),
                topLeft = Offset(poolCenter.x - rx, poolCenter.y - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 1.6f)
            )
        }
    }
    // Falling water mist strictly clipped to the stone waterfall cascade
    clipRect(left = w * 0.570f, top = h * 0.492f, right = w * 0.614f, bottom = h * 0.618f) {
        for (m in 0 until 8) {
            val t = (phase * 1.5f + m * 0.125f) % 1f
            val mx = w * (0.578f + (m % 4) * 0.0085f)
            val my = h * (0.496f + t * 0.118f)
            drawCircle(
                color = Color(0xFFE1F5FE).copy(alpha = sin(t * PI).toFloat() * 0.72f),
                radius = w * 0.0028f,
                center = Offset(mx, my)
            )
        }
    }

    // Soft twinkling fairy lights strictly aligned to the canopy string wires
    val canopyLights = listOf(
        Offset(0.28f, 0.14f), Offset(0.35f, 0.18f), Offset(0.42f, 0.15f),
        Offset(0.49f, 0.19f), Offset(0.55f, 0.14f), Offset(0.62f, 0.18f),
        Offset(0.68f, 0.13f), Offset(0.75f, 0.21f), Offset(0.32f, 0.24f),
        Offset(0.46f, 0.26f), Offset(0.59f, 0.25f), Offset(0.79f, 0.14f)
    )
    canopyLights.forEachIndexed { idx, norm ->
        val twinkle = 0.25f + 0.75f * (0.5f + 0.5f * sin((phase * 2.0 + idx * 0.31) * PI).toFloat())
        val pt = Offset(w * norm.x, h * norm.y)
        val r = w * (0.005f + twinkle * 0.007f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF59D).copy(alpha = 0.75f * twinkle),
                    Color(0xFFFFB74D).copy(alpha = 0.24f * twinkle),
                    Color.Transparent
                ),
                center = pt,
                radius = r
            ),
            radius = r,
            center = pt
        )
    }

    // Subtle glowing pulse clipped tightly to the lower-right wooden train table track oval
    clipRect(left = w * 0.715f, top = h * 0.658f, right = w * 0.922f, bottom = h * 0.766f) {
        val trackCx = w * 0.818f
        val trackCy = h * 0.712f
        val trackRx = w * 0.095f
        val trackRy = h * 0.042f
        val trackAngle = phase * 2.0 * PI
        val pulsePt = Offset(
            trackCx + (cos(trackAngle) * trackRx).toFloat(),
            trackCy + (sin(trackAngle) * trackRy).toFloat()
        )
        drawOval(
            color = Color(0xFFFFE082).copy(alpha = 0.22f),
            topLeft = Offset(trackCx - trackRx, trackCy - trackRy),
            size = Size(trackRx * 2f, trackRy * 2f),
            style = Stroke(width = 2.0f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF176).copy(alpha = 0.72f),
                    Color(0xFFFFB74D).copy(alpha = 0.22f),
                    Color.Transparent
                ),
                center = pulsePt,
                radius = w * 0.020f
            ),
            radius = w * 0.020f,
            center = pulsePt
        )
    }
}

// 4. Faraday Falls General Grocery (17598.png)
internal fun DrawScope.drawGeneralGroceryEffects(
    phase: Float,
    spinProgress: Float
) {
    val w = size.width
    val h = size.height
    val isSpinning = spinProgress > 0.001f && spinProgress < 0.999f

    // Falling snow clipped strictly inside the clerestory window & right glass front door panes
    drawSnowInWindowPolygons(
        phase = phase,
        polygons = SceneArchitecturalMasks.generalGroceryWindowPolygons,
        flakesPerWindow = 10
    )

    // Overhead brass gears + side drive gear rotating smoothly for 2 seconds when an Aisle button is pressed
    val spinDeg = if (isSpinning) spinProgress * 540f else phase * 18f
    val gearAlpha = if (isSpinning) 0.78f else 0.24f
    val gears = listOf(
        Triple(Offset(w * 0.470f, h * 0.160f), w * 0.033f, 1f),
        Triple(Offset(w * 0.578f, h * 0.130f), w * 0.038f, -1f),
        Triple(Offset(w * 0.674f, h * 0.116f), w * 0.037f, 1f),
        Triple(Offset(w * 0.412f, h * 0.415f), w * 0.036f, -1f),
        Triple(Offset(w * 0.802f, h * 0.718f), w * 0.020f, 1.3f)
    )
    gears.forEach { (center, radius, dir) ->
        drawBrassGearOverlay(
            center = center,
            radius = radius,
            angleDeg = spinDeg * dir,
            alpha = gearAlpha,
            highlightGlow = isSpinning
        )
    }

    // Glowing floor arrows tightly clipped to the Rotating Aisle System floor ring
    clipRect(left = w * 0.455f, top = h * 0.660f, right = w * 0.700f, bottom = h * 0.728f) {
        val arrowPulse = if (isSpinning) {
            0.55f + 0.45f * sin(spinProgress * 12.0 * PI).toFloat()
        } else {
            0.18f + 0.14f * (0.5f + 0.5f * sin(phase * 2.0 * PI).toFloat())
        }
        val arrowColor = Color(0xFFFFD54F).copy(alpha = arrowPulse)
        val leftArc = Path().apply {
            moveTo(w * 0.468f, h * 0.678f)
            quadraticTo(w * 0.525f, h * 0.708f, w * 0.576f, h * 0.714f)
        }
        val rightArc = Path().apply {
            moveTo(w * 0.610f, h * 0.712f)
            quadraticTo(w * 0.655f, h * 0.704f, w * 0.688f, h * 0.678f)
        }
        drawPath(leftArc, color = arrowColor, style = Stroke(width = if (isSpinning) 5.5f else 3f, cap = StrokeCap.Round))
        drawPath(rightArc, color = arrowColor, style = Stroke(width = if (isSpinning) 5.5f else 3f, cap = StrokeCap.Round))

        if (isSpinning) {
            val sweepT = (spinProgress * 3f) % 1f
            val orbX = w * (0.47f + sweepT * 0.22f)
            val orbY = h * (0.68f + sin(sweepT * PI).toFloat() * 0.032f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF59D).copy(alpha = 0.85f), Color.Transparent),
                    center = Offset(orbX, orbY),
                    radius = w * 0.030f
                ),
                radius = w * 0.030f,
                center = Offset(orbX, orbY)
            )
        }
    }
}

private fun DrawScope.drawBrassGearOverlay(
    center: Offset,
    radius: Float,
    angleDeg: Float,
    alpha: Float,
    highlightGlow: Boolean
) {
    if (highlightGlow) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFD54F).copy(alpha = 0.28f), Color.Transparent),
                center = center,
                radius = radius * 1.40f
            ),
            radius = radius * 1.40f,
            center = center
        )
    }
    rotate(degrees = angleDeg, pivot = center) {
        val rimColor = Color(0xFFFFE082).copy(alpha = alpha)
        drawCircle(
            color = rimColor,
            radius = radius * 0.78f,
            center = center,
            style = Stroke(width = 2.6f)
        )
        val teeth = 10
        for (i in 0 until teeth) {
            val rad = (i * 36.0) * PI / 180.0
            val p1 = Offset(
                center.x + (cos(rad) * radius * 0.78f).toFloat(),
                center.y + (sin(rad) * radius * 0.78f).toFloat()
            )
            val p2 = Offset(
                center.x + (cos(rad) * radius * 1.04f).toFloat(),
                center.y + (sin(rad) * radius * 1.04f).toFloat()
            )
            drawLine(color = rimColor, start = p1, end = p2, strokeWidth = 3.0f, cap = StrokeCap.Round)
        }
        for (s in 0 until 4) {
            val rad = (s * 45.0) * PI / 180.0
            drawLine(
                color = rimColor.copy(alpha = alpha * 0.8f),
                start = Offset(
                    center.x - (cos(rad) * radius * 0.72f).toFloat(),
                    center.y - (sin(rad) * radius * 0.72f).toFloat()
                ),
                end = Offset(
                    center.x + (cos(rad) * radius * 0.72f).toFloat(),
                    center.y + (sin(rad) * radius * 0.72f).toFloat()
                ),
                strokeWidth = 2f
            )
        }
    }
}

// 5. Faraday Falls Apothecary (17597.png)
internal fun DrawScope.drawApothecaryEffects(phase: Float) {
    val w = size.width
    val h = size.height

    // Falling snow clipped strictly inside the clear arched village window panes on the right
    drawSnowInWindowPolygons(
        phase = phase,
        polygons = SceneArchitecturalMasks.apothecaryWindowPolygons,
        flakesPerWindow = 16
    )

    // Swirling purple luminescence & micro-bubbles clipped strictly INSIDE the glass violet globe
    val violetRect = Rect(w * 0.446f, h * 0.342f, w * 0.514f, h * 0.448f)
    val swirl = 0.5f + 0.5f * sin(phase * 2.0 * PI).toFloat()
    clipPath(Path().apply { addOval(violetRect) }) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFE040FB).copy(alpha = 0.30f + swirl * 0.18f),
                    Color(0xFF7C4DFF).copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = violetRect.center,
                radius = violetRect.width * 0.60f
            ),
            radius = violetRect.width * 0.60f,
            center = violetRect.center
        )
        for (b in 0 until 7) {
            val t = (phase * 1.4f + b * 0.14f) % 1f
            val bx = violetRect.center.x + sin((t * 3.0 + b) * PI).toFloat() * violetRect.width * 0.24f
            val by = violetRect.bottom - t * violetRect.height
            drawCircle(
                color = Color(0xFFF3E5F5).copy(alpha = (1f - t) * 0.80f),
                radius = w * (0.0020f + (b % 2) * 0.0010f),
                center = Offset(bx, by)
            )
        }
    }

    // Cyan luminescence & micro-bubbles clipped strictly INSIDE the vertical cyan glass column
    val cyanRect = Rect(w * 0.556f, h * 0.362f, w * 0.577f, h * 0.436f)
    clipRect(cyanRect.left, cyanRect.top, cyanRect.right, cyanRect.bottom) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF40E8FF).copy(alpha = 0.32f + (1f - swirl) * 0.18f),
                    Color.Transparent
                ),
                center = cyanRect.center,
                radius = cyanRect.height * 0.58f
            ),
            radius = cyanRect.height * 0.58f,
            center = cyanRect.center
        )
        for (b in 0 until 5) {
            val t = (phase * 1.7f + b * 0.20f) % 1f
            val bx = cyanRect.center.x + sin((t * 2.0 + b) * PI).toFloat() * cyanRect.width * 0.26f
            val by = cyanRect.bottom - t * cyanRect.height
            drawCircle(
                color = Color(0xFFB2EBF2).copy(alpha = (1f - t) * 0.82f),
                radius = w * 0.0019f,
                center = Offset(bx, by)
            )
        }
    }

    // Soft shimmering sparkles clipped strictly inside the right glass crystal specimen case
    val crystalCasePoly = polygonPath(
        listOf(
            Offset(0.808f, 0.715f),
            Offset(0.852f, 0.500f),
            Offset(0.994f, 0.505f),
            Offset(0.994f, 0.780f)
        )
    )
    clipPath(crystalCasePoly) {
        val crystals = listOf(
            Offset(0.868f, 0.595f) to Color(0xFFE040FB),
            Offset(0.904f, 0.585f) to Color(0xFFE1BEE7),
            Offset(0.945f, 0.595f) to Color(0xFFFFE082),
            Offset(0.855f, 0.685f) to Color(0xFFFFF8E1),
            Offset(0.902f, 0.700f) to Color(0xFFCE93D8),
            Offset(0.942f, 0.715f) to Color(0xFF40E8FF)
        )
        crystals.forEachIndexed { idx, (norm, color) ->
            val tw = 0.5f + 0.5f * sin((phase * 2.0 + idx * 0.37) * PI).toFloat()
            drawSparkleStar(
                center = Offset(w * norm.x, h * norm.y),
                radius = w * (0.006f + tw * 0.008f),
                color = color.copy(alpha = 0.35f + tw * 0.55f)
            )
        }
    }
}

// 6. The Rising Spoon (17596.png)
internal fun DrawScope.drawRisingSpoonEffects(phase: Float) {
    val w = size.width
    val h = size.height

    // Falling snow clipped strictly inside the right arched bakery window & far-right glass door
    drawSnowInWindowPolygons(
        phase = phase,
        polygons = SceneArchitecturalMasks.risingSpoonWindowPolygons,
        flakesPerWindow = 14
    )

    // Warm dancing firelight & tiny embers STRICTLY CLIPPED inside the iron brick oven mouth
    val om = SceneArchitecturalMasks.risingSpoonOvenMouthBounds
    val ovenMouthRect = Rect(w * om.left, h * om.top, w * om.right, h * om.bottom)
    val ovenMouthArch = archedOpeningPath(ovenMouthRect, archFraction = 0.24f)
    clipPath(ovenMouthArch) {
        val flicker = 0.5f + 0.5f * sin(phase * 10.0 * PI).toFloat()
        val flicker2 = 0.5f + 0.5f * sin(phase * 6.0 * PI + 1.2).toFloat()
        val flameCenter = Offset(ovenMouthRect.center.x, ovenMouthRect.bottom - ovenMouthRect.height * 0.28f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF59D).copy(alpha = 0.45f + flicker * 0.22f),
                    Color(0xFFFF7043).copy(alpha = 0.26f + flicker2 * 0.14f),
                    Color.Transparent
                ),
                center = flameCenter,
                radius = ovenMouthRect.width * (0.55f + flicker * 0.10f)
            ),
            radius = ovenMouthRect.width * (0.55f + flicker * 0.10f),
            center = flameCenter
        )
        // Subtle inner flame tongues strictly contained inside the oven mouth
        for (f in 0 until 3) {
            val fWave = 0.5f + 0.5f * sin((phase * 12.0 + f * 1.1) * PI).toFloat()
            val fx = ovenMouthRect.left + ovenMouthRect.width * (0.28f + f * 0.22f)
            val fTop = ovenMouthRect.bottom - ovenMouthRect.height * (0.48f + fWave * 0.34f)
            drawOval(
                color = Color(0xFFFFE082).copy(alpha = 0.40f + fWave * 0.25f),
                topLeft = Offset(fx - ovenMouthRect.width * 0.08f, fTop),
                size = Size(ovenMouthRect.width * 0.16f, ovenMouthRect.bottom - fTop)
            )
        }
        // Micro embers rising strictly inside the oven mouth
        for (e in 0 until 4) {
            val et = (phase * 1.8f + e * 0.25f) % 1f
            val ex = ovenMouthRect.left + ovenMouthRect.width * (0.24f + (e * 0.18f)) +
                sin((et * 4.0 + e) * PI).toFloat() * ovenMouthRect.width * 0.06f
            val ey = ovenMouthRect.bottom - et * ovenMouthRect.height * 0.90f
            drawCircle(
                color = Color(0xFFFFCC80).copy(alpha = (1f - et) * 0.85f),
                radius = w * 0.0018f,
                center = Offset(ex, ey)
            )
        }
    }

    // Subtle wisps of steam clipped tightly above the teacups in the red corner booth
    clipRect(left = w * 0.774f, top = h * 0.425f, right = w * 0.858f, bottom = h * 0.512f) {
        val cups = listOf(
            Offset(w * 0.788f, h * 0.502f),
            Offset(w * 0.818f, h * 0.500f),
            Offset(w * 0.844f, h * 0.504f)
        )
        cups.forEachIndexed { cIdx, origin ->
            for (i in 0 until 3) {
                val t = (phase * 1.1f + i * 0.33f + cIdx * 0.22f) % 1f
                val sx = origin.x + sin((t * 3.0 + cIdx) * PI).toFloat() * w * 0.0045f
                val sy = origin.y - t * h * 0.062f
                val r = w * (0.0035f + t * 0.0075f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = (1f - t) * 0.34f), Color.Transparent),
                        center = Offset(sx, sy),
                        radius = r
                    ),
                    radius = r,
                    center = Offset(sx, sy)
                )
            }
        }
    }

    // Gentle twinkling string lights strictly along the ceiling beams & arched window frame
    val lights = listOf(
        Offset(0.15f, 0.025f), Offset(0.21f, 0.038f), Offset(0.27f, 0.060f),
        Offset(0.33f, 0.068f), Offset(0.38f, 0.048f),
        Offset(0.75f, 0.210f), Offset(0.79f, 0.145f), Offset(0.84f, 0.115f), Offset(0.74f, 0.320f)
    )
    lights.forEachIndexed { idx, norm ->
        val tw = 0.3f + 0.7f * (0.5f + 0.5f * sin((phase * 2.0 + idx * 0.41) * PI).toFloat())
        val pt = Offset(w * norm.x, h * norm.y)
        val r = w * (0.006f + tw * 0.007f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF59D).copy(alpha = 0.75f * tw),
                    Color(0xFFFFA726).copy(alpha = 0.22f * tw),
                    Color.Transparent
                ),
                center = pt,
                radius = r
            ),
            radius = r,
            center = pt
        )
    }
}

// 7. Sterling Living Room (17595.png)
internal fun DrawScope.drawLivingRoomEffects(phase: Float) {
    val w = size.width
    val h = size.height

    // Cozy flickering flames & tiny embers STRICTLY CLIPPED inside the arched stone firebox opening
    // (never escapes onto stone mantel, surround, or rug!)
    val fb = SceneArchitecturalMasks.livingRoomFireboxBounds
    val fireboxRect = Rect(w * fb.left, h * fb.top, w * fb.right, h * fb.bottom)
    val fireboxArch = archedOpeningPath(fireboxRect, archFraction = 0.28f)
    clipPath(fireboxArch) {
        val flicker = 0.5f + 0.5f * sin(phase * 10.0 * PI).toFloat()
        val hearthCenter = Offset(fireboxRect.center.x, fireboxRect.bottom - fireboxRect.height * 0.26f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF176).copy(alpha = 0.42f + flicker * 0.20f),
                    Color(0xFFFF7043).copy(alpha = 0.26f + flicker * 0.12f),
                    Color.Transparent
                ),
                center = hearthCenter,
                radius = fireboxRect.width * (0.62f + flicker * 0.08f)
            ),
            radius = fireboxRect.width * (0.62f + flicker * 0.08f),
            center = hearthCenter
        )
        // Subtle dancing inner flame tongues contained strictly inside the firebox opening
        for (f in 0 until 3) {
            val fWave = 0.5f + 0.5f * sin((phase * 11.0 + f * 1.3) * PI).toFloat()
            val fx = fireboxRect.left + fireboxRect.width * (0.30f + f * 0.20f)
            val fTop = fireboxRect.bottom - fireboxRect.height * (0.45f + fWave * 0.34f)
            drawOval(
                color = Color(0xFFFFE082).copy(alpha = 0.34f + fWave * 0.22f),
                topLeft = Offset(fx - fireboxRect.width * 0.08f, fTop),
                size = Size(fireboxRect.width * 0.16f, fireboxRect.bottom - fTop)
            )
        }
        // Tiny rising embers clipped strictly inside the firebox opening
        for (e in 0 until 6) {
            val t = (phase * 1.5f + e * 0.165f) % 1f
            val ex = fireboxRect.left + fireboxRect.width * (0.22f + (e % 5) * 0.14f) +
                sin((t * 4.0 + e) * PI).toFloat() * fireboxRect.width * 0.06f
            val ey = fireboxRect.bottom - t * fireboxRect.height * 0.92f
            drawCircle(
                color = Color(0xFFFFCC80).copy(alpha = (1f - t) * 0.85f),
                radius = w * 0.0020f,
                center = Offset(ex, ey)
            )
        }
    }

    // Falling snow clipped STRICTLY inside the 9 cathedral glass window panes on the left (zero indoor snow!)
    drawSnowInWindowPolygons(
        phase = phase,
        polygons = SceneArchitecturalMasks.livingRoomWindowPolygons,
        flakesPerWindow = 5
    )

    // Tight warm candle-flame shimmer on the 2 mantel candlesticks and coffee-table glass lantern
    val candles = listOf(
        Offset(w * 0.635f, h * 0.515f),
        Offset(w * 0.648f, h * 0.512f),
        Offset(w * 0.541f, h * 0.758f)
    )
    candles.forEachIndexed { idx, pt ->
        val cWave = 0.5f + 0.5f * sin((phase * 8.0 + idx * 0.8) * PI).toFloat()
        val r = w * (0.011f + cWave * 0.005f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF59D).copy(alpha = 0.68f),
                    Color(0xFFFFB74D).copy(alpha = 0.24f * cWave),
                    Color.Transparent
                ),
                center = pt,
                radius = r
            ),
            radius = r,
            center = pt
        )
    }
}

// 8. Sterling Kitchen (17594.png)
internal fun DrawScope.drawKitchenEffects(phase: Float) {
    val w = size.width
    val h = size.height

    // Subtle pulsing cyan glow tightly clipped to the island's inlaid water-droplet tile
    clipRect(left = w * 0.378f, top = h * 0.752f, right = w * 0.410f, bottom = h * 0.834f) {
        val droplet = Offset(w * 0.394f, h * 0.793f)
        val dropPulse = 0.5f + 0.5f * sin(phase * 2.0 * PI).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF42E8FF).copy(alpha = 0.34f + dropPulse * 0.26f),
                    Color(0xFF00B0FF).copy(alpha = 0.14f + dropPulse * 0.10f),
                    Color.Transparent
                ),
                center = droplet,
                radius = w * (0.024f + dropPulse * 0.008f)
            ),
            radius = w * (0.024f + dropPulse * 0.008f),
            center = droplet
        )
    }

    // Falling snow clipped STRICTLY inside the clerestory, gable, sink, and bay dining glass panes
    drawSnowInWindowPolygons(
        phase = phase,
        polygons = SceneArchitecturalMasks.kitchenWindowPolygons,
        flakesPerWindow = 5
    )

    // Warm pantry & under-cabinet backsplash shimmer clipped tightly to the pantry opening & tile strip
    val warmShimmer = 0.5f + 0.5f * sin(phase * 3.0 * PI).toFloat()
    clipRect(left = w * 0.152f, top = h * 0.345f, right = w * 0.228f, bottom = h * 0.765f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD54F).copy(alpha = 0.16f + warmShimmer * 0.10f),
                    Color.Transparent
                ),
                center = Offset(w * 0.188f, h * 0.52f),
                radius = w * 0.075f
            ),
            radius = w * 0.075f,
            center = Offset(w * 0.188f, h * 0.52f)
        )
    }
    clipRect(left = w * 0.365f, top = h * 0.526f, right = w * 0.690f, bottom = h * 0.592f) {
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFFFCA68).copy(alpha = 0.14f + warmShimmer * 0.09f),
                    Color.Transparent
                ),
                startX = w * 0.365f,
                endX = w * 0.690f
            ),
            topLeft = Offset(w * 0.365f, h * 0.526f),
            size = Size(w * 0.325f, h * 0.066f)
        )
    }
}

// 9. Sterling Mudroom (17588.png) — Ambient + Interactive 2.5s Flood & Drain Sequence
internal fun DrawScope.drawMudroomEffects(
    phase: Float,
    floodProgress: Float
) {
    val w = size.width
    val h = size.height
    val pulse = 0.5f + 0.5f * sin(phase * 2.0 * PI).toFloat()

    // Ambient: Soft pulsing glow clipped strictly to the upper-left etched constellation cabinet door
    clipRect(left = w * 0.128f, top = h * 0.060f, right = w * 0.198f, bottom = h * 0.300f) {
        val constellationCenter = Offset(w * 0.162f, h * 0.185f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFCA68).copy(alpha = 0.24f + pulse * 0.18f),
                    Color(0xFFA77BFF).copy(alpha = 0.10f + pulse * 0.08f),
                    Color.Transparent
                ),
                center = constellationCenter,
                radius = w * 0.055f
            ),
            radius = w * 0.055f,
            center = constellationCenter
        )
    }

    // Ambient: Soft pulsing glow clipped tightly to the floor star glyph tile
    clipRect(left = w * 0.464f, top = h * 0.854f, right = w * 0.546f, bottom = h * 0.920f) {
        val glyphCenter = Offset(w * 0.505f, h * 0.887f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD56A).copy(alpha = 0.32f + pulse * 0.22f),
                    Color(0xFF42E8FF).copy(alpha = 0.12f * pulse),
                    Color.Transparent
                ),
                center = glyphCenter,
                radius = w * 0.044f
            ),
            topLeft = Offset(glyphCenter.x - w * 0.044f, glyphCenter.y - h * 0.028f),
            size = Size(w * 0.088f, h * 0.056f)
        )
    }

    // Interactive Flood & Drain Sequence (clipped strictly inside the recessed tiled mudroom floor)
    if (floodProgress > 0.001f && floodProgress < 0.999f) {
        val mudroomFloorClip = polygonPath(
            listOf(
                Offset(0.242f, 0.798f),
                Offset(0.835f, 0.798f),
                Offset(0.935f, 1.000f),
                Offset(0.115f, 1.000f)
            )
        )
        clipPath(mudroomFloorClip) {
            val level = when {
                floodProgress < 0.32f -> (floodProgress / 0.32f)
                floodProgress < 0.68f -> 1f
                else -> (1f - (floodProgress - 0.68f) / 0.32f).coerceIn(0f, 1f)
            }
            val drainIntensity = if (floodProgress >= 0.52f) {
                ((floodProgress - 0.52f) / 0.48f).coerceIn(0f, 1f)
            } else 0f

            val topY = h * (0.985f - level * 0.175f)
            val waterPath = Path().apply {
                moveTo(w * 0.12f, topY)
                val steps = 18
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val x = w * (0.12f + 0.82f * t)
                    val ripple = sin((phase * 6.0 * PI) + i * 0.7).toFloat() * 4.2f * level
                    lineTo(x, topY + ripple)
                }
                lineTo(w * 0.94f, h)
                lineTo(w * 0.12f, h)
                close()
            }

            drawPath(
                path = waterPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4DD0E1).copy(alpha = 0.58f * level),
                        Color(0xFF0097A7).copy(alpha = 0.70f * level)
                    ),
                    startY = topY,
                    endY = h
                )
            )

            // Surface shimmer ripples across the tile floor
            for (r in 0 until 4) {
                val rx = w * (0.32f + r * 0.14f)
                val ry = topY + (h - topY) * (0.28f + (r % 2) * 0.26f)
                val rWave = (phase * 2f + r * 0.25f) % 1f
                drawOval(
                    color = Color(0xFFE0F7FA).copy(alpha = (1f - rWave) * 0.62f * level),
                    topLeft = Offset(rx - w * (0.015f + rWave * 0.030f), ry - h * (0.005f + rWave * 0.009f)),
                    size = Size(w * (0.030f + rWave * 0.060f), h * (0.010f + rWave * 0.018f)),
                    style = Stroke(width = 2f)
                )
            }

            // Swirling drainage vortexes aligned directly over the left and right brass floor grates
            if (drainIntensity > 0.01f) {
                val grates = listOf(
                    Offset(w * 0.220f, h * 0.870f),
                    Offset(w * 0.848f, h * 0.870f)
                )
                grates.forEachIndexed { gIdx, center ->
                    val dir = if (gIdx == 0) 1f else -1f
                    rotate(degrees = floodProgress * 960f * dir, pivot = center) {
                        for (arm in 0 until 3) {
                            drawArc(
                                color = Color(0xFFB2EBF2).copy(alpha = 0.82f * level),
                                startAngle = arm * 120f,
                                sweepAngle = 72f,
                                useCenter = false,
                                topLeft = Offset(center.x - w * 0.032f, center.y - h * 0.020f),
                                size = Size(w * 0.064f, h * 0.040f),
                                style = Stroke(width = 3.0f, cap = StrokeCap.Round)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 10. Sterling Bathroom (17587.png)
internal fun DrawScope.drawBathroomEffects(
    phase: Float,
    bubblesActive: Boolean
) {
    val w = size.width
    val h = size.height
    val pulse = 0.5f + 0.5f * sin(phase * 2.0 * PI).toFloat()

    // Bioluminescent aurora shimmer clipped strictly inside the trapezoidal ceiling skylight
    val skylightPoly = polygonPath(
        listOf(
            Offset(0.225f, 0.002f),
            Offset(0.775f, 0.002f),
            Offset(0.735f, 0.236f),
            Offset(0.265f, 0.236f)
        )
    )
    clipPath(skylightPoly) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF40E8FF).copy(alpha = 0.16f + pulse * 0.12f),
                    Color(0xFFB388FF).copy(alpha = 0.11f + (1f - pulse) * 0.10f),
                    Color.Transparent
                ),
                center = Offset(w * (0.49f + sin(phase * 2.0 * PI).toFloat() * 0.06f), h * 0.10f),
                radius = w * 0.28f
            ),
            topLeft = Offset(w * 0.22f, 0f),
            size = Size(w * 0.56f, h * 0.24f)
        )
    }

    // Bioluminescent shimmer strictly along the three jellyfish chandelier tentacles
    val jellies = listOf(
        Triple(Offset(w * 0.443f, h * 0.185f), h * 0.095f, Color(0xFFD580FF)),
        Triple(Offset(w * 0.491f, h * 0.245f), h * 0.085f, Color(0xFF40E8FF)),
        Triple(Offset(w * 0.531f, h * 0.145f), h * 0.100f, Color(0xFFB388FF))
    )
    jellies.forEachIndexed { jIdx, (origin, len, tint) ->
        for (tentacle in -1..1) {
            val tx = origin.x + tentacle * w * 0.0075f
            val sway = sin((phase * 2.0 + jIdx * 0.6 + tentacle * 0.4) * PI).toFloat() * w * 0.0055f
            val tPath = Path().apply {
                moveTo(tx, origin.y)
                quadraticTo(tx + sway, origin.y + len * 0.5f, tx - sway * 0.7f, origin.y + len)
            }
            drawPath(
                path = tPath,
                color = tint.copy(alpha = 0.45f + pulse * 0.35f),
                style = Stroke(width = 2.0f, cap = StrokeCap.Round)
            )
        }
    }

    // Floating iridescent bubbles clipped cleanly inside the central tub & shower interior
    clipRect(left = w * 0.285f, top = h * 0.235f, right = w * 0.590f, bottom = h * 0.775f) {
        val bubbleCount = if (bubblesActive) 16 else 9
        for (i in 0 until bubbleCount) {
            val t = (phase + i / bubbleCount.toFloat()) % 1f
            val startX = w * (0.315f + (i % 6) * 0.046f)
            val bx = startX + sin((t * 4.0 + i) * PI).toFloat() * w * 0.018f
            val by = h * (0.765f - t * 0.520f)
            val r = w * (0.009f + (i % 4) * 0.0045f)
            val rimColor = when (i % 3) {
                0 -> Color(0xFF80DEEA)
                1 -> Color(0xFFF48FB1)
                else -> Color(0xFFFFE082)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.12f), rimColor.copy(alpha = 0.34f)),
                    center = Offset(bx, by),
                    radius = r
                ),
                radius = r,
                center = Offset(bx, by)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.76f),
                radius = r,
                center = Offset(bx, by),
                style = Stroke(width = 1.4f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = r * 0.24f,
                center = Offset(bx - r * 0.35f, by - r * 0.35f)
            )
        }
    }
}

private fun DrawScope.polygonPath(normPoints: List<Offset>): Path {
    val w = size.width
    val h = size.height
    return Path().apply {
        normPoints.forEachIndexed { idx, p ->
            val x = p.x * w
            val y = p.y * h
            if (idx == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

private fun archedOpeningPath(rect: Rect, archFraction: Float): Path {
    val archH = rect.height * archFraction
    return Path().apply {
        moveTo(rect.left, rect.bottom)
        lineTo(rect.left, rect.top + archH)
        quadraticTo(rect.center.x, rect.top - archH * 0.35f, rect.right, rect.top + archH)
        lineTo(rect.right, rect.bottom)
        close()
    }
}

private fun DrawScope.drawSnowInWindowPolygons(
    phase: Float,
    polygons: List<List<Offset>>,
    flakesPerWindow: Int
) {
    val w = size.width
    val h = size.height
    polygons.forEachIndexed { pIdx, normPts ->
        if (normPts.size < 3) return@forEachIndexed
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = Float.MIN_VALUE
        var maxY = Float.MIN_VALUE
        normPts.forEach { pt ->
            if (pt.x < minX) minX = pt.x
            if (pt.y < minY) minY = pt.y
            if (pt.x > maxX) maxX = pt.x
            if (pt.y > maxY) maxY = pt.y
        }
        val bounds = Rect(minX * w, minY * h, maxX * w, maxY * h)
        val clipPoly = polygonPath(normPts)
        clipPath(clipPoly) {
            drawSnowFlakes(
                phase = (phase + pIdx * 0.17f) % 1f,
                bounds = bounds,
                count = flakesPerWindow
            )
        }
    }
}

private fun DrawScope.drawSnowFlakes(
    phase: Float,
    bounds: Rect,
    count: Int
) {
    val spanW = bounds.width.coerceAtLeast(1f)
    val spanH = bounds.height.coerceAtLeast(1f)
    for (i in 0 until count) {
        val t = (phase + i / count.toFloat()) % 1f
        val baseX = bounds.left + ((i * 37 + 13) % 100) / 100f * spanW
        val drift = sin((t * 2.0 + i * 0.5) * PI).toFloat() * spanW * 0.045f
        val sx = baseX + drift
        val sy = bounds.top + t * spanH
        val sr = size.width * (0.0018f + (i % 3) * 0.0009f)
        drawCircle(
            color = Color(0xFFE3F2FD).copy(alpha = 0.58f + (i % 3) * 0.13f),
            radius = sr,
            center = Offset(sx, sy)
        )
    }
}

private fun DrawScope.drawSparkleStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    drawLine(
        color = color,
        start = Offset(center.x - radius, center.y),
        end = Offset(center.x + radius, center.y),
        strokeWidth = 1.8f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(center.x, center.y - radius),
        end = Offset(center.x, center.y + radius),
        strokeWidth = 1.8f,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = Color.White.copy(alpha = color.alpha),
        radius = radius * 0.22f,
        center = center
    )
}
