package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.ExpressRegion
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sample along one of the four painted U-bend miniature train tracks in Whistle-Stop World Kitchen
 * (`17601.png`):
 * - [position]: normalized (0..1) x/y coordinate inside the background artwork
 * - [angleDeg]: heading tangent in degrees so locomotives and flatcars turn cleanly around U-bends
 * - [perspectiveScale]: depth scale (~0.48 near back brick tunnels -> ~1.12 rounding front booth curves)
 * - [tunnelAlpha]: smooth fade in/out right as cars emerge from or enter the brick kitchen archways
 */
data class TrackPose(
    val position: Offset,
    val angleDeg: Float,
    val perspectiveScale: Float,
    val tunnelAlpha: Float
)

private data class BoothTrackGeometry(
    val tunnelIn: Offset,
    val frontLeft: Offset,
    val uApex: Offset,
    val frontRight: Offset,
    val tunnelOut: Offset
)

private fun geometryFor(region: ExpressRegion): BoothTrackGeometry = when (region) {
    ExpressRegion.MEXICO -> BoothTrackGeometry(
        tunnelIn = Offset(0.255f, 0.450f),
        frontLeft = Offset(0.082f, 0.702f),
        uApex = Offset(0.140f, 0.746f),
        frontRight = Offset(0.200f, 0.702f),
        tunnelOut = Offset(0.264f, 0.450f)
    )
    ExpressRegion.ITALIA -> BoothTrackGeometry(
        tunnelIn = Offset(0.405f, 0.450f),
        frontLeft = Offset(0.308f, 0.704f),
        uApex = Offset(0.362f, 0.746f),
        frontRight = Offset(0.416f, 0.704f),
        tunnelOut = Offset(0.414f, 0.450f)
    )
    ExpressRegion.IRISH_PUB -> BoothTrackGeometry(
        tunnelIn = Offset(0.494f, 0.468f),
        frontLeft = Offset(0.460f, 0.706f),
        uApex = Offset(0.500f, 0.750f),
        frontRight = Offset(0.540f, 0.706f),
        tunnelOut = Offset(0.506f, 0.468f)
    )
    ExpressRegion.PARIS -> BoothTrackGeometry(
        tunnelIn = Offset(0.610f, 0.450f),
        frontLeft = Offset(0.584f, 0.704f),
        uApex = Offset(0.638f, 0.746f),
        frontRight = Offset(0.692f, 0.704f),
        tunnelOut = Offset(0.619f, 0.450f)
    )
    ExpressRegion.CHINA -> BoothTrackGeometry(
        tunnelIn = Offset(0.738f, 0.450f),
        frontLeft = Offset(0.800f, 0.702f),
        uApex = Offset(0.860f, 0.746f),
        frontRight = Offset(0.918f, 0.702f),
        tunnelOut = Offset(0.747f, 0.450f)
    )
}

/**
 * Evaluates a smooth continuous U-bend track coordinate at normalized progress `t in [0, 1]`:
 * - `0.00..0.41`: inbound rail emerging from back brick kitchen tunnel toward front booth
 * - `0.41..0.59`: smooth quadratic/circular U-bend turning around the front nose of the booth
 * - `0.59..1.00`: outbound return rail gliding back into the brick kitchen tunnel
 */
fun sampleWhistleStopTrackPoint(region: ExpressRegion, rawProgress: Float): Offset {
    val t = ((rawProgress % 1f) + 1f) % 1f
    val g = geometryFor(region)
    return when {
        t <= 0.41f -> {
            val u = t / 0.41f
            val bend = sin(u * PI).toFloat() * 0.008f
            Offset(
                x = g.tunnelIn.x + (g.frontLeft.x - g.tunnelIn.x) * u - bend,
                y = g.tunnelIn.y + (g.frontLeft.y - g.tunnelIn.y) * u
            )
        }
        t <= 0.59f -> {
            // Smooth quadratic Bezier rounding the curved front booth U-bend
            val u = (t - 0.41f) / 0.18f
            val inv = 1f - u
            // Control point slightly below apex so curve passes right through uApex at u = 0.5
            val ctrlX = 2f * g.uApex.x - 0.5f * (g.frontLeft.x + g.frontRight.x)
            val ctrlY = 2f * g.uApex.y - 0.5f * (g.frontLeft.y + g.frontRight.y)
            Offset(
                x = inv * inv * g.frontLeft.x + 2f * inv * u * ctrlX + u * u * g.frontRight.x,
                y = inv * inv * g.frontLeft.y + 2f * inv * u * ctrlY + u * u * g.frontRight.y
            )
        }
        else -> {
            val u = (t - 0.59f) / 0.41f
            val bend = sin(u * PI).toFloat() * 0.008f
            Offset(
                x = g.frontRight.x + (g.tunnelOut.x - g.frontRight.x) * u + bend,
                y = g.frontRight.y + (g.tunnelOut.y - g.frontRight.y) * u
            )
        }
    }
}

/**
 * Evaluates full pose (position, screen-space tangent angle, perspective depth scale, and
 * tunnel doorway fade) for a locomotive or flatcar at normalized loop progress [rawProgress].
 */
fun sampleWhistleStopTrackPose(
    region: ExpressRegion,
    rawProgress: Float,
    aspectRatio: Float = 16f / 9f
): TrackPose {
    val t = ((rawProgress % 1f) + 1f) % 1f
    val p = sampleWhistleStopTrackPoint(region, t)
    val ahead = sampleWhistleStopTrackPoint(region, t + 0.012f)
    val behind = sampleWhistleStopTrackPoint(region, t - 0.012f)
    val dx = (ahead.x - behind.x) * aspectRatio
    val dy = ahead.y - behind.y
    val angleDeg = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
    val depth = ((p.y - 0.455f) / 0.295f).coerceIn(0f, 1f)
    val perspectiveScale = 0.48f + depth * 0.66f
    val tunnelAlpha = when {
        t < 0.045f -> (t / 0.045f).coerceIn(0f, 1f)
        t > 0.955f -> ((1f - t) / 0.045f).coerceIn(0f, 1f)
        else -> 1f
    }
    return TrackPose(
        position = p,
        angleDeg = angleDeg,
        perspectiveScale = perspectiveScale,
        tunnelAlpha = tunnelAlpha
    )
}

/**
 * Base loop phase stagger for each of the 5 regional trains so all 5 trains sit in varied,
 * picturesque positions around their booths at start.
 */
fun trainBasePhaseFor(region: ExpressRegion): Float = when (region) {
    ExpressRegion.MEXICO -> 0.72f
    ExpressRegion.ITALIA -> 0.56f
    ExpressRegion.IRISH_PUB -> 0.42f
    ExpressRegion.PARIS -> 0.84f
    ExpressRegion.CHINA -> 0.64f
}

/**
 * Draws the dark-oak & emerald Irish Pub central counter track deck and shamrock crest
 * seated cleanly in the central aisle between Italia and Paris (`x: 0.46..0.54`, `y: 0.47..0.79`).
 */
fun DrawScope.drawIrishPubBoothDeck() {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    // Dark-oak central track peninsula matching the perspective of Italia & Paris booths
    val deckPath = Path().apply {
        moveTo(w * 0.486f, h * 0.466f)
        lineTo(w * 0.448f, h * 0.712f)
        quadraticTo(w * 0.500f, h * 0.778f, w * 0.552f, h * 0.712f)
        lineTo(w * 0.514f, h * 0.466f)
        close()
    }
    drawPath(
        path = deckPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1F3B2B).copy(alpha = 0.90f), Color(0xFF2E1E14).copy(alpha = 0.96f)),
            startY = h * 0.466f,
            endY = h * 0.775f
        )
    )
    drawPath(
        path = deckPath,
        color = Color(0xFFD4AF37).copy(alpha = 0.82f),
        style = Stroke(width = (w * 0.0022f).coerceAtLeast(1.4f))
    )

    // Twin gleaming miniature steel-and-brass track rails along the Irish Pub U-bend
    val railPath = Path().apply {
        for (step in 0..32) {
            val pt = sampleWhistleStopTrackPoint(ExpressRegion.IRISH_PUB, step / 32f)
            if (step == 0) moveTo(pt.x * w, pt.y * h) else lineTo(pt.x * w, pt.y * h)
        }
    }
    drawPath(
        path = railPath,
        color = Color(0xFF1A120E).copy(alpha = 0.85f),
        style = Stroke(width = (w * 0.006f).coerceAtLeast(3f), cap = StrokeCap.Round)
    )
    drawPath(
        path = railPath,
        color = Color(0xFF7CE8A8).copy(alpha = 0.55f),
        style = Stroke(width = (w * 0.0022f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
    )

    // Emerald & brass front booth apron + shamrock crest medallion
    val badgeW = w * 0.098f
    val badgeH = h * 0.056f
    val badgeLeft = w * 0.500f - badgeW * 0.5f
    val badgeTop = h * 0.752f
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1B693D), Color(0xFF0E3F24)),
            startY = badgeTop,
            endY = badgeTop + badgeH
        ),
        topLeft = Offset(badgeLeft, badgeTop),
        size = Size(badgeW, badgeH),
        cornerRadius = CornerRadius(badgeH * 0.28f, badgeH * 0.28f)
    )
    drawRoundRect(
        color = Color(0xFFFFD54F),
        topLeft = Offset(badgeLeft, badgeTop),
        size = Size(badgeW, badgeH),
        cornerRadius = CornerRadius(badgeH * 0.28f, badgeH * 0.28f),
        style = Stroke(width = (w * 0.002f).coerceAtLeast(1.3f))
    )

    // Golden shamrock emblem centered on the emerald Irish Pub front plaque
    val cx = w * 0.500f
    val cy = badgeTop + badgeH * 0.48f
    val lr = badgeH * 0.22f
    drawCircle(color = Color(0xFF69F0AE), radius = lr, center = Offset(cx, cy - lr * 0.72f))
    drawCircle(color = Color(0xFF69F0AE), radius = lr, center = Offset(cx - lr * 0.82f, cy + lr * 0.16f))
    drawCircle(color = Color(0xFF69F0AE), radius = lr, center = Offset(cx + lr * 0.82f, cy + lr * 0.16f))
    drawLine(
        color = Color(0xFFFFD54F),
        start = Offset(cx, cy + lr * 0.25f),
        end = Offset(cx + lr * 0.32f, cy + lr * 1.15f),
        strokeWidth = (lr * 0.36f).coerceAtLeast(1.3f),
        cap = StrokeCap.Round
    )
}

/**
 * Trailing loop offsets along the U-bend track behind the lead locomotive (`0f`) so the entire
 * consist moves as one physically coupled miniature train (engine + 4 coupled cars).
 */
object TrainConsistOffsets {
    const val LOCOMOTIVE = 0.00f
    const val DISH_CAR_1 = 0.145f
    const val DISH_CAR_2 = 0.290f
    const val RETURN_FLATCAR = 0.435f
    const val CABOOSE = 0.545f
}

/**
 * Draws the brass coupling bar connecting two adjacent cars along the track.
 */
fun DrawScope.drawTrainCouplingLink(
    frontPose: TrackPose,
    rearPose: TrackPose
) {
    val alpha = minOf(frontPose.tunnelAlpha, rearPose.tunnelAlpha)
    if (alpha <= 0.05f) return
    val p1 = Offset(frontPose.position.x * size.width, frontPose.position.y * size.height)
    val p2 = Offset(rearPose.position.x * size.width, rearPose.position.y * size.height)
    // Skip drawing a link across the tunnel wraparound jump
    val distSq = (p1.x - p2.x) * (p1.x - p2.x) + (p1.y - p2.y) * (p1.y - p2.y)
    if (distSq > size.width * size.width * 0.04f) return
    val avgScale = (frontPose.perspectiveScale + rearPose.perspectiveScale) * 0.5f
    drawLine(
        color = Color(0xFF3E2723).copy(alpha = 0.85f * alpha),
        start = p1,
        end = p2,
        strokeWidth = (3.4f * avgScale).coerceAtLeast(1.5f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFD4AF37).copy(alpha = 0.90f * alpha),
        start = p1,
        end = p2,
        strokeWidth = (1.6f * avgScale).coerceAtLeast(1.0f),
        cap = StrokeCap.Round
    )
}

/**
 * Draws a detailed vintage miniature steam locomotive engine rotated along [pose.angleDeg]
 * and scaled in perspective by [pose.perspectiveScale], complete with boiler, cab, brass
 * dome, glowing warm headlamp, cowcatcher, driving wheels, and a live puffing smokestack.
 */
fun DrawScope.drawVintageLocomotive(
    pose: TrackPose,
    regionAccent: Color,
    steamPhase: Float
) {
    if (pose.tunnelAlpha <= 0.04f) return
    val w = size.width
    val h = size.height
    val center = Offset(pose.position.x * w, pose.position.y * h)
    val baseLen = w * 0.048f * pose.perspectiveScale
    val baseHt = w * 0.024f * pose.perspectiveScale
    val alpha = pose.tunnelAlpha

    // Soft track drop shadow underneath locomotive
    drawOval(
        color = Color.Black.copy(alpha = 0.38f * alpha),
        topLeft = Offset(center.x - baseLen * 0.54f, center.y - baseHt * 0.18f),
        size = Size(baseLen * 1.08f, baseHt * 0.65f)
    )

    rotate(degrees = pose.angleDeg, pivot = center) {
        val left = center.x - baseLen * 0.50f
        val top = center.y - baseHt * 0.55f

        // Brass chassis & undercarriage frame
        drawRoundRect(
            color = Color(0xFF211612).copy(alpha = alpha),
            topLeft = Offset(left, center.y + baseHt * 0.05f),
            size = Size(baseLen * 0.94f, baseHt * 0.34f),
            cornerRadius = CornerRadius(baseHt * 0.14f, baseHt * 0.14f)
        )

        // Brass cowcatcher at nose (+x is forward direction of travel)
        val noseX = left + baseLen * 0.92f
        val cowPath = Path().apply {
            moveTo(noseX, center.y + baseHt * 0.02f)
            lineTo(noseX + baseLen * 0.16f, center.y + baseHt * 0.36f)
            lineTo(noseX, center.y + baseHt * 0.38f)
            close()
        }
        drawPath(cowPath, color = Color(0xFFD4AF37).copy(alpha = alpha))

        // Cylindrical cast-iron boiler body
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF3A2C28).copy(alpha = alpha),
                    Color(0xFF1A1210).copy(alpha = alpha)
                ),
                startY = top,
                endY = center.y + baseHt * 0.14f
            ),
            topLeft = Offset(left + baseLen * 0.30f, top + baseHt * 0.10f),
            size = Size(baseLen * 0.64f, baseHt * 0.56f),
            cornerRadius = CornerRadius(baseHt * 0.22f, baseHt * 0.22f)
        )

        // Brass boiler bands & steam dome
        drawLine(
            color = Color(0xFFFFD54F).copy(alpha = alpha),
            start = Offset(left + baseLen * 0.52f, top + baseHt * 0.10f),
            end = Offset(left + baseLen * 0.52f, top + baseHt * 0.66f),
            strokeWidth = (1.6f * pose.perspectiveScale).coerceAtLeast(1f)
        )
        drawLine(
            color = Color(0xFFFFD54F).copy(alpha = alpha),
            start = Offset(left + baseLen * 0.72f, top + baseHt * 0.10f),
            end = Offset(left + baseLen * 0.72f, top + baseHt * 0.66f),
            strokeWidth = (1.6f * pose.perspectiveScale).coerceAtLeast(1f)
        )
        drawCircle(
            color = Color(0xFFFFCA28).copy(alpha = alpha),
            radius = baseHt * 0.18f,
            center = Offset(left + baseLen * 0.60f, top + baseHt * 0.06f)
        )

        // Flared vintage smokestack near front of boiler
        val stackX = left + baseLen * 0.80f
        drawRect(
            color = Color(0xFF261C19).copy(alpha = alpha),
            topLeft = Offset(stackX - baseLen * 0.055f, top - baseHt * 0.22f),
            size = Size(baseLen * 0.11f, baseHt * 0.34f)
        )
        drawRoundRect(
            color = Color(0xFFD4AF37).copy(alpha = alpha),
            topLeft = Offset(stackX - baseLen * 0.075f, top - baseHt * 0.28f),
            size = Size(baseLen * 0.15f, baseHt * 0.11f),
            cornerRadius = CornerRadius(2f, 2f)
        )

        // Engineer cab at rear with region-colored trim & glowing golden window
        drawRoundRect(
            color = regionAccent.copy(alpha = 0.92f * alpha),
            topLeft = Offset(left + baseLen * 0.02f, top - baseHt * 0.16f),
            size = Size(baseLen * 0.32f, baseHt * 0.80f),
            cornerRadius = CornerRadius(baseHt * 0.12f, baseHt * 0.12f)
        )
        drawRoundRect(
            color = Color(0xFFFFF176).copy(alpha = 0.88f * alpha),
            topLeft = Offset(left + baseLen * 0.09f, top + baseHt * 0.02f),
            size = Size(baseLen * 0.16f, baseHt * 0.30f),
            cornerRadius = CornerRadius(2f, 2f)
        )
        // Cab overhang roof
        drawLine(
            color = Color(0xFFFFD54F).copy(alpha = alpha),
            start = Offset(left - baseLen * 0.02f, top - baseHt * 0.16f),
            end = Offset(left + baseLen * 0.37f, top - baseHt * 0.16f),
            strokeWidth = (2.2f * pose.perspectiveScale).coerceAtLeast(1.2f),
            cap = StrokeCap.Round
        )

        // Glowing warm brass headlamp beam
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF9C4).copy(alpha = 0.90f * alpha),
                    Color(0xFFFFCA28).copy(alpha = 0.35f * alpha),
                    Color.Transparent
                ),
                center = Offset(noseX + baseLen * 0.06f, top + baseHt * 0.24f),
                radius = baseHt * 0.55f
            ),
            radius = baseHt * 0.55f,
            center = Offset(noseX + baseLen * 0.06f, top + baseHt * 0.24f)
        )

        // 3 Driving wheels with brass rims
        for (i in 0 until 3) {
            val wx = left + baseLen * (0.18f + i * 0.28f)
            val wy = center.y + baseHt * 0.34f
            val wr = baseHt * 0.22f
            drawCircle(color = Color(0xFF2B1D17).copy(alpha = alpha), radius = wr, center = Offset(wx, wy))
            drawCircle(
                color = Color(0xFFFFD54F).copy(alpha = alpha),
                radius = wr,
                center = Offset(wx, wy),
                style = Stroke(width = (1.5f * pose.perspectiveScale).coerceAtLeast(1f))
            )
        }
    }

    // Rising white steam puffs drifting straight upward in world-space from the smokestack
    val rad = pose.angleDeg * PI / 180.0
    val stackOffsetX = (cos(rad) * baseLen * 0.30f).toFloat()
    val stackOffsetY = (sin(rad) * baseLen * 0.30f).toFloat() - baseHt * 0.55f
    val stackOrigin = Offset(center.x + stackOffsetX, center.y + stackOffsetY)
    for (p in 0 until 3) {
        val pt = (steamPhase * 2.2f + p * 0.33f) % 1f
        val px = stackOrigin.x + sin((pt * 2.5 + p) * PI).toFloat() * w * 0.006f * pose.perspectiveScale
        val py = stackOrigin.y - pt * h * 0.052f * pose.perspectiveScale
        val pr = w * (0.005f + pt * 0.011f) * pose.perspectiveScale
        val pAlpha = (1f - pt) * 0.52f * alpha * sin(pt * PI).toFloat().coerceAtLeast(0.15f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = pAlpha), Color.Transparent),
                center = Offset(px, py),
                radius = pr
            ),
            radius = pr,
            center = Offset(px, py)
        )
    }
}

/**
 * Draws a coupled miniature flatcar carrying a gleaming golden dish cloche directly on its bed
 * (or showing the lifted served plate once collected!).
 */
fun DrawScope.drawDishFlatcar(
    pose: TrackPose,
    regionAccent: Color,
    clocheLifted: Boolean,
    isTargetHintGlow: Boolean = false
) {
    if (pose.tunnelAlpha <= 0.04f) return
    val w = size.width
    val h = size.height
    val center = Offset(pose.position.x * w, pose.position.y * h)
    val carLen = w * 0.042f * pose.perspectiveScale
    val carHt = w * 0.018f * pose.perspectiveScale
    val alpha = pose.tunnelAlpha

    // Drop shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.34f * alpha),
        topLeft = Offset(center.x - carLen * 0.52f, center.y - carHt * 0.12f),
        size = Size(carLen * 1.04f, carHt * 0.72f)
    )

    // Flatcar wooden deck & brass rails rotated along track tangent
    rotate(degrees = pose.angleDeg, pivot = center) {
        val left = center.x - carLen * 0.50f
        val deckY = center.y - carHt * 0.05f

        drawRoundRect(
            color = Color(0xFF4E342E).copy(alpha = alpha),
            topLeft = Offset(left, deckY),
            size = Size(carLen, carHt * 0.44f),
            cornerRadius = CornerRadius(carHt * 0.18f, carHt * 0.18f)
        )
        // Region livery stripe along side of flatcar
        drawLine(
            color = regionAccent.copy(alpha = 0.92f * alpha),
            start = Offset(left + carLen * 0.08f, deckY + carHt * 0.22f),
            end = Offset(left + carLen * 0.92f, deckY + carHt * 0.22f),
            strokeWidth = (2.2f * pose.perspectiveScale).coerceAtLeast(1.1f),
            cap = StrokeCap.Round
        )
        // Brass top rail edge
        drawLine(
            color = Color(0xFFFFD54F).copy(alpha = alpha),
            start = Offset(left, deckY),
            end = Offset(left + carLen, deckY),
            strokeWidth = (1.6f * pose.perspectiveScale).coerceAtLeast(1f)
        )
        // Two wheel bogies
        for (i in listOf(0.22f, 0.78f)) {
            val wx = left + carLen * i
            val wy = deckY + carHt * 0.48f
            val wr = carHt * 0.24f
            drawCircle(color = Color(0xFF211612).copy(alpha = alpha), radius = wr, center = Offset(wx, wy))
            drawCircle(
                color = Color(0xFFD4AF37).copy(alpha = alpha),
                radius = wr,
                center = Offset(wx, wy),
                style = Stroke(width = (1.3f * pose.perspectiveScale).coerceAtLeast(0.9f))
            )
        }
    }

    // Dish & gleaming golden cloche sitting upright directly ON TOP of the moving flatcar bed
    val platterY = center.y - carHt * 0.14f
    val domeR = carLen * 0.34f
    if (!clocheLifted) {
        // Warm golden halo around cloche
        val haloR = domeR * if (isTargetHintGlow) 1.75f else 1.45f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFE57F).copy(alpha = (if (isTargetHintGlow) 0.56f else 0.42f) * alpha),
                    Color(0xFFFFB74D).copy(alpha = 0.16f * alpha),
                    Color.Transparent
                ),
                center = Offset(center.x, platterY - domeR * 0.32f),
                radius = haloR
            ),
            radius = haloR,
            center = Offset(center.x, platterY - domeR * 0.32f)
        )
        // Silver-brass serving platter
        drawOval(
            color = Color(0xFFFFE082).copy(alpha = alpha),
            topLeft = Offset(center.x - domeR * 1.12f, platterY - domeR * 0.18f),
            size = Size(domeR * 2.24f, domeR * 0.44f)
        )
        // Glowing golden cloche dome
        drawArc(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFF8E1).copy(alpha = alpha),
                    Color(0xFFFFCA28).copy(alpha = alpha),
                    Color(0xFFD48B1B).copy(alpha = alpha)
                ),
                startY = platterY - domeR * 1.05f,
                endY = platterY + domeR * 0.10f
            ),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - domeR, platterY - domeR * 0.96f),
            size = Size(domeR * 2f, domeR * 1.92f)
        )
        // Specular highlight arc & top handle finial
        drawArc(
            color = Color.White.copy(alpha = 0.72f * alpha),
            startAngle = 205f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = Offset(center.x - domeR * 0.78f, platterY - domeR * 0.78f),
            size = Size(domeR * 1.56f, domeR * 1.56f),
            style = Stroke(width = (1.6f * pose.perspectiveScale).coerceAtLeast(1f), cap = StrokeCap.Round)
        )
        drawCircle(
            color = Color(0xFFFFF59D).copy(alpha = alpha),
            radius = domeR * 0.16f,
            center = Offset(center.x, platterY - domeR * 1.02f)
        )
    } else {
        // Cloche lifted — flatcar carries a clean served brass platter
        drawOval(
            color = Color(0xFFD4AF37).copy(alpha = 0.75f * alpha),
            topLeft = Offset(center.x - domeR * 0.95f, platterY - domeR * 0.16f),
            size = Size(domeR * 1.90f, domeR * 0.36f)
        )
    }
}

/**
 * Draws a coupled open empty-dish return flatcar. When [plateLoaded] is true, an empty white
 * ceramic dinner plate visibly rides on the flatcar bed back into the kitchen tunnels; when
 * [highlighted] is true, the flatcar bed glows cyan to invite tapping/dropping an empty plate.
 */
fun DrawScope.drawReturnFlatcar(
    pose: TrackPose,
    plateLoaded: Boolean,
    highlighted: Boolean
) {
    if (pose.tunnelAlpha <= 0.04f) return
    val w = size.width
    val h = size.height
    val center = Offset(pose.position.x * w, pose.position.y * h)
    val carLen = w * 0.042f * pose.perspectiveScale
    val carHt = w * 0.018f * pose.perspectiveScale
    val alpha = pose.tunnelAlpha

    if (highlighted && !plateLoaded) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF40E8FF).copy(alpha = 0.45f * alpha), Color.Transparent),
                center = center,
                radius = carLen * 0.85f
            ),
            radius = carLen * 0.85f,
            center = center
        )
    }

    drawOval(
        color = Color.Black.copy(alpha = 0.32f * alpha),
        topLeft = Offset(center.x - carLen * 0.50f, center.y - carHt * 0.10f),
        size = Size(carLen, carHt * 0.68f)
    )

    rotate(degrees = pose.angleDeg, pivot = center) {
        val left = center.x - carLen * 0.50f
        val deckY = center.y - carHt * 0.05f
        val bedColor = when {
            plateLoaded -> Color(0xFF2E5947)
            highlighted -> Color(0xFF1A4B5C)
            else -> Color(0xFF37474F)
        }
        val rimColor = when {
            plateLoaded -> Color(0xFF69F0AE)
            highlighted -> Color(0xFF40E8FF)
            else -> Color(0xFFD4AF37)
        }
        // Open slatted flatcar bed with low side bumpers
        drawRoundRect(
            color = bedColor.copy(alpha = 0.94f * alpha),
            topLeft = Offset(left, deckY),
            size = Size(carLen, carHt * 0.42f),
            cornerRadius = CornerRadius(carHt * 0.15f, carHt * 0.15f)
        )
        drawRoundRect(
            color = rimColor.copy(alpha = 0.95f * alpha),
            topLeft = Offset(left, deckY),
            size = Size(carLen, carHt * 0.42f),
            cornerRadius = CornerRadius(carHt * 0.15f, carHt * 0.15f),
            style = Stroke(width = (1.6f * pose.perspectiveScale).coerceAtLeast(1f))
        )
        // Low brass end stakes
        drawLine(
            color = rimColor.copy(alpha = alpha),
            start = Offset(left + carLen * 0.06f, deckY),
            end = Offset(left + carLen * 0.06f, deckY - carHt * 0.32f),
            strokeWidth = (1.6f * pose.perspectiveScale).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
        drawLine(
            color = rimColor.copy(alpha = alpha),
            start = Offset(left + carLen * 0.94f, deckY),
            end = Offset(left + carLen * 0.94f, deckY - carHt * 0.32f),
            strokeWidth = (1.6f * pose.perspectiveScale).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
        // Wheels
        for (i in listOf(0.22f, 0.78f)) {
            val wx = left + carLen * i
            val wy = deckY + carHt * 0.48f
            val wr = carHt * 0.24f
            drawCircle(color = Color(0xFF211612).copy(alpha = alpha), radius = wr, center = Offset(wx, wy))
            drawCircle(
                color = Color(0xFFD4AF37).copy(alpha = alpha),
                radius = wr,
                center = Offset(wx, wy),
                style = Stroke(width = (1.3f * pose.perspectiveScale).coerceAtLeast(0.9f))
            )
        }
    }

    // Empty white ceramic plate riding upright on the flatcar bed back into the kitchen tunnels!
    if (plateLoaded) {
        val pr = carLen * 0.34f
        val py = center.y - carHt * 0.20f
        drawOval(
            color = Color(0xFFFAFAFA).copy(alpha = alpha),
            topLeft = Offset(center.x - pr, py - pr * 0.42f),
            size = Size(pr * 2f, pr * 0.84f)
        )
        drawOval(
            color = Color(0xFF90A4AE).copy(alpha = alpha),
            topLeft = Offset(center.x - pr * 0.62f, py - pr * 0.24f),
            size = Size(pr * 1.24f, pr * 0.48f),
            style = Stroke(width = (1.3f * pose.perspectiveScale).coerceAtLeast(0.9f))
        )
    }
}

/**
 * Draws the trailing miniature vintage caboose (4th coupled car) finishing each regional train.
 */
fun DrawScope.drawMiniCaboose(
    pose: TrackPose,
    regionAccent: Color
) {
    if (pose.tunnelAlpha <= 0.04f) return
    val w = size.width
    val h = size.height
    val center = Offset(pose.position.x * w, pose.position.y * h)
    val carLen = w * 0.036f * pose.perspectiveScale
    val carHt = w * 0.020f * pose.perspectiveScale
    val alpha = pose.tunnelAlpha

    drawOval(
        color = Color.Black.copy(alpha = 0.30f * alpha),
        topLeft = Offset(center.x - carLen * 0.48f, center.y - carHt * 0.10f),
        size = Size(carLen * 0.96f, carHt * 0.62f)
    )

    rotate(degrees = pose.angleDeg, pivot = center) {
        val left = center.x - carLen * 0.50f
        val top = center.y - carHt * 0.46f
        // Caboose body
        drawRoundRect(
            color = regionAccent.copy(alpha = 0.90f * alpha),
            topLeft = Offset(left + carLen * 0.08f, top + carHt * 0.10f),
            size = Size(carLen * 0.84f, carHt * 0.66f),
            cornerRadius = CornerRadius(carHt * 0.14f, carHt * 0.14f)
        )
        // Little cupola on roof
        drawRoundRect(
            color = Color(0xFF3E2723).copy(alpha = alpha),
            topLeft = Offset(left + carLen * 0.32f, top - carHt * 0.12f),
            size = Size(carLen * 0.36f, carHt * 0.28f),
            cornerRadius = CornerRadius(2f, 2f)
        )
        // Glowing warm caboose windows & brass tail lantern
        drawRoundRect(
            color = Color(0xFFFFF59D).copy(alpha = 0.85f * alpha),
            topLeft = Offset(left + carLen * 0.24f, top + carHt * 0.24f),
            size = Size(carLen * 0.18f, carHt * 0.26f),
            cornerRadius = CornerRadius(1.5f, 1.5f)
        )
        drawRoundRect(
            color = Color(0xFFFFF59D).copy(alpha = 0.85f * alpha),
            topLeft = Offset(left + carLen * 0.56f, top + carHt * 0.24f),
            size = Size(carLen * 0.18f, carHt * 0.26f),
            cornerRadius = CornerRadius(1.5f, 1.5f)
        )
        // Brass wheels
        for (i in listOf(0.24f, 0.76f)) {
            val wx = left + carLen * i
            val wy = center.y + carHt * 0.34f
            val wr = carHt * 0.20f
            drawCircle(color = Color(0xFF211612).copy(alpha = alpha), radius = wr, center = Offset(wx, wy))
            drawCircle(
                color = Color(0xFFD4AF37).copy(alpha = alpha),
                radius = wr,
                center = Offset(wx, wy),
                style = Stroke(width = (1.2f * pose.perspectiveScale).coerceAtLeast(0.8f))
            )
        }
    }
}
