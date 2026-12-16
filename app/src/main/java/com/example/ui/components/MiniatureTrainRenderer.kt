package com.example.ui.components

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
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.model.ExpressRegion
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Sample along one of the four painted U-bend miniature train tracks in Whistle-Stop World Kitchen
 * (`img_room_gravy_train.jpg` — México, Italia, Ireland, and China counters):
 * - [position]: normalized (0..1) x/y coordinate locked directly onto the painted silver rails
 * - [angleDeg]: screen-space heading tangent in degrees along the true travel direction
 * - [perspectiveScale]: depth scale (~0.48 near back brick tunnels -> ~1.14 rounding front U-bends)
 * - [tunnelAlpha]: smooth fade in/out as cars emerge from or enter the brick kitchen archways
 */
data class TrackPose(
    val position: Offset,
    val angleDeg: Float,
    val perspectiveScale: Float,
    val tunnelAlpha: Float
)

private data class ArcLengthSplineLut(
    val densePoints: List<Offset>,
    val normalizedArc: FloatArray
)

private fun catmullRom(p0: Offset, p1: Offset, p2: Offset, p3: Offset, u: Float): Offset {
    val u2 = u * u
    val u3 = u2 * u
    val x = 0.5f * (
        (2f * p1.x) +
            (-p0.x + p2.x) * u +
            (2f * p0.x - 5f * p1.x + 4f * p2.x - p3.x) * u2 +
            (-p0.x + 3f * p1.x - 3f * p2.x + p3.x) * u3
        )
    val y = 0.5f * (
        (2f * p1.y) +
            (-p0.y + p2.y) * u +
            (2f * p0.y - 5f * p1.y + 4f * p2.y - p3.y) * u2 +
            (-p0.y + 3f * p1.y - 3f * p2.y + p3.y) * u3
        )
    return Offset(x, y)
}

private fun buildArcLengthLut(waypoints: List<Offset>, subSteps: Int = 14): ArcLengthSplineLut {
    val dense = ArrayList<Offset>((waypoints.size - 1) * subSteps + 1)
    val n = waypoints.size
    for (i in 0 until n - 1) {
        val p0 = waypoints[maxOf(0, i - 1)]
        val p1 = waypoints[i]
        val p2 = waypoints[i + 1]
        val p3 = waypoints[minOf(n - 1, i + 2)]
        for (s in 0 until subSteps) {
            dense.add(catmullRom(p0, p1, p2, p3, s.toFloat() / subSteps))
        }
    }
    dense.add(waypoints.last())

    val aspect = 16f / 9f
    val arc = FloatArray(dense.size)
    var total = 0f
    for (i in 1 until dense.size) {
        val dx = (dense[i].x - dense[i - 1].x) * aspect
        val dy = dense[i].y - dense[i - 1].y
        total += hypot(dx.toDouble(), dy.toDouble()).toFloat()
        arc[i] = total
    }
    val safeTotal = total.coerceAtLeast(1e-5f)
    for (i in arc.indices) {
        arc[i] = arc[i] / safeTotal
    }
    return ArcLengthSplineLut(dense, arc)
}

/**
 * Pixel-verified waypoints traced directly along the painted silver rails in `img_room_gravy_train.jpg`.
 * Direction of travel matches the painted locomotives on every counter:
 * - México, Italia, Ireland: clockwise (inbound down right dish-car side, rounding front U-bend left, returning up left booth side)
 * - China: counter-clockwise (inbound down left bridge side, rounding front U-bend right, returning up right dish-car side)
 */
private val TRACK_LUTS: Map<ExpressRegion, ArcLengthSplineLut> = mapOf(
    ExpressRegion.MEXICO to buildArcLengthLut(
        listOf(
            Offset(0.270f, 0.464f),
            Offset(0.258f, 0.486f),
            Offset(0.247f, 0.516f),
            Offset(0.236f, 0.552f),
            Offset(0.224f, 0.592f),
            Offset(0.212f, 0.632f),
            Offset(0.202f, 0.670f),
            Offset(0.195f, 0.705f),
            Offset(0.183f, 0.729f),
            Offset(0.159f, 0.743f),
            Offset(0.128f, 0.749f),
            Offset(0.097f, 0.746f),
            Offset(0.072f, 0.733f),
            Offset(0.064f, 0.712f),
            Offset(0.073f, 0.688f),
            Offset(0.090f, 0.664f),
            Offset(0.111f, 0.636f),
            Offset(0.133f, 0.608f),
            Offset(0.157f, 0.576f),
            Offset(0.182f, 0.546f),
            Offset(0.208f, 0.516f),
            Offset(0.236f, 0.486f),
            Offset(0.264f, 0.464f)
        )
    ),
    ExpressRegion.ITALIA to buildArcLengthLut(
        listOf(
            Offset(0.415f, 0.456f),
            Offset(0.425f, 0.482f),
            Offset(0.435f, 0.514f),
            Offset(0.433f, 0.548f),
            Offset(0.428f, 0.584f),
            Offset(0.423f, 0.622f),
            Offset(0.417f, 0.660f),
            Offset(0.412f, 0.696f),
            Offset(0.404f, 0.722f),
            Offset(0.387f, 0.741f),
            Offset(0.358f, 0.750f),
            Offset(0.328f, 0.746f),
            Offset(0.303f, 0.732f),
            Offset(0.295f, 0.710f),
            Offset(0.300f, 0.686f),
            Offset(0.312f, 0.648f),
            Offset(0.324f, 0.610f),
            Offset(0.336f, 0.572f),
            Offset(0.349f, 0.536f),
            Offset(0.368f, 0.500f),
            Offset(0.391f, 0.468f),
            Offset(0.408f, 0.454f)
        )
    ),
    ExpressRegion.IRELAND to buildArcLengthLut(
        listOf(
            Offset(0.614f, 0.460f),
            Offset(0.632f, 0.488f),
            Offset(0.650f, 0.518f),
            Offset(0.662f, 0.550f),
            Offset(0.674f, 0.584f),
            Offset(0.688f, 0.618f),
            Offset(0.704f, 0.654f),
            Offset(0.717f, 0.688f),
            Offset(0.718f, 0.712f),
            Offset(0.703f, 0.733f),
            Offset(0.676f, 0.746f),
            Offset(0.640f, 0.750f),
            Offset(0.604f, 0.745f),
            Offset(0.577f, 0.732f),
            Offset(0.570f, 0.708f),
            Offset(0.576f, 0.678f),
            Offset(0.579f, 0.640f),
            Offset(0.581f, 0.598f),
            Offset(0.582f, 0.556f),
            Offset(0.585f, 0.514f),
            Offset(0.590f, 0.480f),
            Offset(0.596f, 0.456f)
        )
    ),
    ExpressRegion.CHINA to buildArcLengthLut(
        listOf(
            Offset(0.732f, 0.466f),
            Offset(0.750f, 0.490f),
            Offset(0.768f, 0.520f),
            Offset(0.782f, 0.556f),
            Offset(0.792f, 0.598f),
            Offset(0.799f, 0.642f),
            Offset(0.804f, 0.682f),
            Offset(0.806f, 0.712f),
            Offset(0.824f, 0.736f),
            Offset(0.850f, 0.747f),
            Offset(0.880f, 0.750f),
            Offset(0.914f, 0.746f),
            Offset(0.942f, 0.730f),
            Offset(0.948f, 0.706f),
            Offset(0.937f, 0.678f),
            Offset(0.918f, 0.648f),
            Offset(0.898f, 0.618f),
            Offset(0.876f, 0.588f),
            Offset(0.854f, 0.558f),
            Offset(0.828f, 0.530f),
            Offset(0.800f, 0.504f),
            Offset(0.770f, 0.482f),
            Offset(0.742f, 0.464f)
        )
    )
)

/**
 * Evaluates an arc-length-parameterized Catmull-Rom track point at normalized progress `t in [0, 1]`.
 */
fun sampleWhistleStopTrackPoint(region: ExpressRegion, rawProgress: Float): Offset {
    val t = ((rawProgress % 1f) + 1f) % 1f
    val lut = TRACK_LUTS.getValue(region)
    val arc = lut.normalizedArc
    var lo = 0
    var hi = arc.size - 1
    while (lo < hi - 1) {
        val mid = (lo + hi) ushr 1
        if (arc[mid] <= t) lo = mid else hi = mid
    }
    val span = (arc[hi] - arc[lo]).coerceAtLeast(1e-6f)
    val f = ((t - arc[lo]) / span).coerceIn(0f, 1f)
    val a = lut.densePoints[lo]
    val b = lut.densePoints[hi]
    return Offset(
        x = a.x + (b.x - a.x) * f,
        y = a.y + (b.y - a.y) * f
    )
}

/**
 * Evaluates full pose (position on rail, smooth screen-space tangent angle, perspective depth scale,
 * and tunnel doorway fade) for a locomotive or food carriage at normalized loop progress [rawProgress].
 */
fun sampleWhistleStopTrackPose(
    region: ExpressRegion,
    rawProgress: Float,
    aspectRatio: Float = 16f / 9f
): TrackPose {
    val t = ((rawProgress % 1f) + 1f) % 1f
    val p = sampleWhistleStopTrackPoint(region, t)
    val delta = 0.008f
    val ahead = sampleWhistleStopTrackPoint(region, (t + delta).coerceAtMost(0.9995f))
    val behind = sampleWhistleStopTrackPoint(region, (t - delta).coerceAtLeast(0.0005f))
    val dx = (ahead.x - behind.x) * aspectRatio
    val dy = ahead.y - behind.y
    val angleDeg = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
    val depth = ((p.y - 0.455f) / 0.295f).coerceIn(0f, 1f)
    val perspectiveScale = 0.46f + depth * 0.68f
    val tunnelAlpha = when {
        t < 0.075f -> (t / 0.075f).coerceIn(0f, 1f)
        t > 0.925f -> ((1f - t) / 0.075f).coerceIn(0f, 1f)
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
 * Computes upright 2.5D side-profile orientation `(facingSign, localTiltDeg)` from a screen-space
 * tangent angle so locomotives, cabs, smokestacks, and food cloches ALWAYS remain right-side-up
 * while facing their true direction of travel and pitching smoothly along the painted rail slope.
 */
private fun uprightProfileOrientation(angleDeg: Float, maxTiltDeg: Float = 32f): Pair<Float, Float> {
    val rad = angleDeg * PI / 180.0
    val dx = cos(rad).toFloat()
    val dy = sin(rad).toFloat()
    val facingSign = if (dx >= 0f) 1f else -1f
    val rawTiltDeg = (atan2(dy.toDouble(), abs(dx).toDouble()) * 180.0 / PI).toFloat()
    return facingSign to rawTiltDeg.coerceIn(-maxTiltDeg, maxTiltDeg)
}

/**
 * Base loop phase stagger for each of the 4 regional trains so all 4 trains start in picturesque
 * positions sweeping around their curved front brass counters just like the original illustration.
 */
fun trainBasePhaseFor(region: ExpressRegion): Float = when (region) {
    ExpressRegion.MEXICO -> 0.70f
    ExpressRegion.ITALIA -> 0.58f
    ExpressRegion.IRELAND -> 0.76f
    ExpressRegion.CHINA -> 0.64f
}

/**
 * Balanced arc-length trailing offsets behind the lead locomotive (`0f`) so cars stay closely
 * coupled along every curved U-bend while keeping interactive dish pills cleanly separated on phones.
 */
object TrainConsistOffsets {
    const val LOCOMOTIVE = 0.000f
    const val DISH_CAR_1 = 0.122f
    const val DISH_CAR_2 = 0.252f
    const val RETURN_FLATCAR = 0.382f
    const val CABOOSE = 0.486f
}

// Painterly palette sampled from the painted trains & food carriages in img_room_gravy_train.jpg
private val InkOutline = Color(0xFF1A0D08)
private val CastIronDark = Color(0xFF1E130E)
private val CastIronMid = Color(0xFF3A2419)
private val CastIronHighlight = Color(0xFF6B4732)
private val BrassBright = Color(0xFFFFE082)
private val BrassRich = Color(0xFFE5AE32)
private val BrassDeep = Color(0xFF9D6B14)
private val CabGoldTop = Color(0xFFF6BE44)
private val CabGoldMid = Color(0xFFDE9122)
private val CabGoldShade = Color(0xFFA85E10)
private val CrimsonLight = Color(0xFFDF3B26)
private val CrimsonMid = Color(0xFFA91F14)
private val CrimsonDeep = Color(0xFF6B110B)
private val WindowGlowCore = Color(0xFFFFF8C4)
private val WindowGlowEdge = Color(0xFFFFB52E)

/**
 * Helper to draw a crisp spoked miniature vintage brass-and-iron wheel matching the artwork.
 */
private fun DrawScope.drawSpokedTrainWheel(
    center: Offset,
    radius: Float,
    alpha: Float,
    strokeScale: Float
) {
    // Dark iron outer tire
    drawCircle(
        color = CastIronDark.copy(alpha = alpha),
        radius = radius,
        center = center
    )
    // Burnished brass inner rim
    drawCircle(
        color = BrassRich.copy(alpha = alpha),
        radius = radius * 0.78f,
        center = center,
        style = Stroke(width = (1.5f * strokeScale).coerceAtLeast(0.9f))
    )
    // Spokes (cross + X)
    val spokeW = (0.9f * strokeScale).coerceAtLeast(0.6f)
    val rIn = radius * 0.72f
    drawLine(
        color = BrassDeep.copy(alpha = 0.9f * alpha),
        start = Offset(center.x - rIn, center.y),
        end = Offset(center.x + rIn, center.y),
        strokeWidth = spokeW
    )
    drawLine(
        color = BrassDeep.copy(alpha = 0.9f * alpha),
        start = Offset(center.x, center.y - rIn),
        end = Offset(center.x, center.y + rIn),
        strokeWidth = spokeW
    )
    // Bright brass axle hub
    drawCircle(
        color = BrassBright.copy(alpha = alpha),
        radius = radius * 0.28f,
        center = center
    )
    // Outer ink contour
    drawCircle(
        color = InkOutline.copy(alpha = 0.92f * alpha),
        radius = radius,
        center = center,
        style = Stroke(width = (1.0f * strokeScale).coerceAtLeast(0.7f))
    )
}

/**
 * Draws the short dark-iron & burnished-brass coupler link between two closely coupled cars.
 */
fun DrawScope.drawTrainCouplingLink(
    frontPose: TrackPose,
    rearPose: TrackPose
) {
    val alpha = minOf(frontPose.tunnelAlpha, rearPose.tunnelAlpha)
    if (alpha <= 0.06f) return
    val avgScale = (frontPose.perspectiveScale + rearPose.perspectiveScale) * 0.5f
    val liftY = size.width * 0.0045f * avgScale
    val p1 = Offset(frontPose.position.x * size.width, frontPose.position.y * size.height - liftY)
    val p2 = Offset(rearPose.position.x * size.width, rearPose.position.y * size.height - liftY)
    val distSq = (p1.x - p2.x) * (p1.x - p2.x) + (p1.y - p2.y) * (p1.y - p2.y)
    if (distSq > size.width * size.width * 0.025f) return

    drawLine(
        color = InkOutline.copy(alpha = 0.90f * alpha),
        start = p1,
        end = p2,
        strokeWidth = (3.2f * avgScale).coerceAtLeast(1.4f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = BrassRich.copy(alpha = 0.92f * alpha),
        start = p1,
        end = p2,
        strokeWidth = (1.4f * avgScale).coerceAtLeast(0.8f),
        cap = StrokeCap.Round
    )
}

/**
 * Draws a painterly vintage miniature steam locomotive faithfully matching `img_room_gravy_train.jpg`:
 * dark bronze-iron boiler with gleaming brass boiler bands, domed brass bell, flared Victorian
 * smokestack puffing warm creamy steam, glowing amber headlamp, honey-gold wood engineer cab
 * with warm lit mullioned windows and bronze roof, spoked brass drivers with side connecting rod,
 * and wheel-base anchored strictly onto the painted rail line.
 */
fun DrawScope.drawVintageLocomotive(
    pose: TrackPose,
    regionAccent: Color,
    steamPhase: Float
) {
    if (pose.tunnelAlpha <= 0.04f) return
    val w = size.width
    val h = size.height
    val railContact = Offset(pose.position.x * w, pose.position.y * h)
    val s = pose.perspectiveScale
    val len = w * 0.056f * s
    val ht = w * 0.030f * s
    val alpha = pose.tunnelAlpha
    val outlineW = (1.25f * s).coerceAtLeast(0.8f)
    val (facingSign, localTiltDeg) = uprightProfileOrientation(pose.angleDeg, maxTiltDeg = 30f)

    // Soft grounded track shadow right on the painted rails
    drawOval(
        color = Color(0xFF140905).copy(alpha = 0.44f * alpha),
        topLeft = Offset(railContact.x - len * 0.56f, railContact.y - ht * 0.16f),
        size = Size(len * 1.12f, ht * 0.34f)
    )

    withTransform({
        translate(left = railContact.x, top = railContact.y)
        scale(scaleX = facingSign, scaleY = 1f, pivot = Offset.Zero)
        rotate(degrees = localTiltDeg, pivot = Offset.Zero)
    }) {
        // Local coordinates: (0, 0) = center of wheelbase resting on rail; +X = forward nose, -Y = up
        val left = -len * 0.50f
        val chassisTop = -ht * 0.36f
        val boilerTop = -ht * 0.84f
        val boilerH = ht * 0.50f
        val cabTop = -ht * 1.06f

        // 1. Dark iron cowcatcher with brass slats at nose (+X)
        val noseX = left + len * 0.90f
        val cowPath = Path().apply {
            moveTo(noseX, -ht * 0.32f)
            lineTo(noseX + len * 0.14f, -ht * 0.02f)
            lineTo(noseX - len * 0.02f, -ht * 0.02f)
            close()
        }
        drawPath(cowPath, color = CastIronDark.copy(alpha = alpha))
        drawPath(cowPath, color = InkOutline.copy(alpha = alpha), style = Stroke(width = outlineW, join = StrokeJoin.Round))
        drawLine(
            color = BrassRich.copy(alpha = 0.85f * alpha),
            start = Offset(noseX + len * 0.02f, -ht * 0.24f),
            end = Offset(noseX + len * 0.11f, -ht * 0.04f),
            strokeWidth = (1.1f * s).coerceAtLeast(0.7f)
        )

        // 2. Dark cast-iron undercarriage frame & red-brass buffer trim
        drawRoundRect(
            color = CastIronDark.copy(alpha = alpha),
            topLeft = Offset(left, chassisTop),
            size = Size(len * 0.92f, ht * 0.24f),
            cornerRadius = CornerRadius(ht * 0.08f, ht * 0.08f)
        )
        drawLine(
            color = BrassRich.copy(alpha = 0.90f * alpha),
            start = Offset(left + len * 0.02f, chassisTop + ht * 0.03f),
            end = Offset(left + len * 0.91f, chassisTop + ht * 0.03f),
            strokeWidth = (1.3f * s).coerceAtLeast(0.8f)
        )

        // 3. Cylindrical bronze-iron boiler with warm painterly shading
        val boilerLeft = left + len * 0.34f
        val boilerW = len * 0.56f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    CastIronHighlight.copy(alpha = alpha),
                    CastIronMid.copy(alpha = alpha),
                    CastIronDark.copy(alpha = alpha)
                ),
                startY = boilerTop,
                endY = boilerTop + boilerH
            ),
            topLeft = Offset(boilerLeft, boilerTop),
            size = Size(boilerW, boilerH),
            cornerRadius = CornerRadius(ht * 0.18f, ht * 0.18f)
        )
        // Warm top specular glint along boiler barrel
        drawLine(
            color = Color(0xFFFFE5A8).copy(alpha = 0.35f * alpha),
            start = Offset(boilerLeft + boilerW * 0.08f, boilerTop + boilerH * 0.20f),
            end = Offset(boilerLeft + boilerW * 0.88f, boilerTop + boilerH * 0.20f),
            strokeWidth = (1.8f * s).coerceAtLeast(1.0f),
            cap = StrokeCap.Round
        )
        // Three gleaming burnished-brass boiler bands
        for (bx in listOf(0.22f, 0.50f, 0.78f)) {
            val bandX = boilerLeft + boilerW * bx
            drawLine(
                color = BrassRich.copy(alpha = alpha),
                start = Offset(bandX, boilerTop + ht * 0.02f),
                end = Offset(bandX, boilerTop + boilerH - ht * 0.02f),
                strokeWidth = (2.0f * s).coerceAtLeast(1.0f)
            )
            drawLine(
                color = BrassBright.copy(alpha = 0.85f * alpha),
                start = Offset(bandX, boilerTop + ht * 0.05f),
                end = Offset(bandX, boilerTop + boilerH * 0.42f),
                strokeWidth = (1.0f * s).coerceAtLeast(0.6f)
            )
        }
        // Horizontal brass handrail along boiler side
        drawLine(
            color = BrassBright.copy(alpha = 0.82f * alpha),
            start = Offset(boilerLeft + boilerW * 0.05f, boilerTop + boilerH * 0.42f),
            end = Offset(boilerLeft + boilerW * 0.92f, boilerTop + boilerH * 0.42f),
            strokeWidth = (1.0f * s).coerceAtLeast(0.6f)
        )
        // Boiler contour outline
        drawRoundRect(
            color = InkOutline.copy(alpha = 0.92f * alpha),
            topLeft = Offset(boilerLeft, boilerTop),
            size = Size(boilerW, boilerH),
            cornerRadius = CornerRadius(ht * 0.18f, ht * 0.18f),
            style = Stroke(width = outlineW)
        )

        // 4. Burnished brass steam dome / bell atop middle of boiler
        val domeCenter = Offset(boilerLeft + boilerW * 0.36f, boilerTop - ht * 0.02f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(BrassBright.copy(alpha = alpha), BrassRich.copy(alpha = alpha), BrassDeep.copy(alpha = alpha)),
                center = Offset(domeCenter.x - ht * 0.04f, domeCenter.y - ht * 0.06f),
                radius = ht * 0.22f
            ),
            radius = ht * 0.17f,
            center = domeCenter
        )
        drawCircle(
            color = InkOutline.copy(alpha = 0.85f * alpha),
            radius = ht * 0.17f,
            center = domeCenter,
            style = Stroke(width = outlineW * 0.85f)
        )

        // 5. Flared Victorian cast-iron & brass smokestack at front of boiler
        val stackX = boilerLeft + boilerW * 0.78f
        val stackPath = Path().apply {
            moveTo(stackX - len * 0.042f, boilerTop + ht * 0.04f)
            lineTo(stackX - len * 0.068f, boilerTop - ht * 0.40f)
            lineTo(stackX + len * 0.068f, boilerTop - ht * 0.40f)
            lineTo(stackX + len * 0.042f, boilerTop + ht * 0.04f)
            close()
        }
        drawPath(
            path = stackPath,
            brush = Brush.horizontalGradient(
                colors = listOf(CastIronDark.copy(alpha = alpha), CastIronHighlight.copy(alpha = alpha), CastIronDark.copy(alpha = alpha)),
                startX = stackX - len * 0.068f,
                endX = stackX + len * 0.068f
            )
        )
        drawPath(stackPath, color = InkOutline.copy(alpha = alpha), style = Stroke(width = outlineW, join = StrokeJoin.Round))
        // Flared brass chimney crown
        drawRoundRect(
            color = BrassRich.copy(alpha = alpha),
            topLeft = Offset(stackX - len * 0.078f, boilerTop - ht * 0.46f),
            size = Size(len * 0.156f, ht * 0.11f),
            cornerRadius = CornerRadius(ht * 0.04f, ht * 0.04f)
        )
        drawRoundRect(
            color = InkOutline.copy(alpha = 0.88f * alpha),
            topLeft = Offset(stackX - len * 0.078f, boilerTop - ht * 0.46f),
            size = Size(len * 0.156f, ht * 0.11f),
            cornerRadius = CornerRadius(ht * 0.04f, ht * 0.04f),
            style = Stroke(width = outlineW * 0.8f)
        )

        // 6. Warm honey-gold engineer's cab matching the original painting!
        val cabLeft = left + len * 0.02f
        val cabW = len * 0.36f
        val cabH = ht * 0.72f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    CabGoldTop.copy(alpha = alpha),
                    CabGoldMid.copy(alpha = alpha),
                    CabGoldShade.copy(alpha = alpha)
                ),
                startY = cabTop,
                endY = cabTop + cabH
            ),
            topLeft = Offset(cabLeft, cabTop),
            size = Size(cabW, cabH),
            cornerRadius = CornerRadius(ht * 0.06f, ht * 0.06f)
        )
        // Subtle regional livery stripe along lower cab waist
        drawRect(
            color = regionAccent.copy(alpha = 0.72f * alpha),
            topLeft = Offset(cabLeft + cabW * 0.08f, cabTop + cabH * 0.72f),
            size = Size(cabW * 0.84f, cabH * 0.14f)
        )
        // Two glowing warm amber-lit mullioned cab windows
        val winY = cabTop + cabH * 0.16f
        val winH = cabH * 0.44f
        val winW = cabW * 0.33f
        for (wx in listOf(cabLeft + cabW * 0.12f, cabLeft + cabW * 0.55f)) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(WindowGlowCore.copy(alpha = 0.96f * alpha), WindowGlowEdge.copy(alpha = 0.92f * alpha)),
                    startY = winY,
                    endY = winY + winH
                ),
                topLeft = Offset(wx, winY),
                size = Size(winW, winH),
                cornerRadius = CornerRadius(ht * 0.04f, ht * 0.04f)
            )
            drawRoundRect(
                color = InkOutline.copy(alpha = 0.90f * alpha),
                topLeft = Offset(wx, winY),
                size = Size(winW, winH),
                cornerRadius = CornerRadius(ht * 0.04f, ht * 0.04f),
                style = Stroke(width = outlineW * 0.85f)
            )
        }
        // Dark walnut cab frame outline
        drawRoundRect(
            color = InkOutline.copy(alpha = 0.95f * alpha),
            topLeft = Offset(cabLeft, cabTop),
            size = Size(cabW, cabH),
            cornerRadius = CornerRadius(ht * 0.06f, ht * 0.06f),
            style = Stroke(width = outlineW)
        )
        // Curved bronze overhanging cab roof with gleaming brass rim
        val roofPath = Path().apply {
            moveTo(cabLeft - len * 0.045f, cabTop + ht * 0.03f)
            quadraticTo(cabLeft + cabW * 0.50f, cabTop - ht * 0.15f, cabLeft + cabW + len * 0.045f, cabTop + ht * 0.03f)
            lineTo(cabLeft + cabW + len * 0.03f, cabTop + ht * 0.10f)
            lineTo(cabLeft - len * 0.03f, cabTop + ht * 0.10f)
            close()
        }
        drawPath(roofPath, color = CastIronMid.copy(alpha = alpha))
        drawPath(roofPath, color = InkOutline.copy(alpha = alpha), style = Stroke(width = outlineW, join = StrokeJoin.Round))
        drawLine(
            color = BrassBright.copy(alpha = 0.90f * alpha),
            start = Offset(cabLeft - len * 0.03f, cabTop + ht * 0.08f),
            end = Offset(cabLeft + cabW + len * 0.03f, cabTop + ht * 0.08f),
            strokeWidth = (1.1f * s).coerceAtLeast(0.7f)
        )

        // 7. Glowing warm amber lantern headlamp on the boiler nose
        val lampCenter = Offset(noseX + len * 0.035f, boilerTop + boilerH * 0.44f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFFDE7).copy(alpha = 0.96f * alpha),
                    Color(0xFFFFCA28).copy(alpha = 0.56f * alpha),
                    Color(0xFFFF8F00).copy(alpha = 0.18f * alpha),
                    Color.Transparent
                ),
                center = lampCenter,
                radius = ht * 0.62f
            ),
            radius = ht * 0.62f,
            center = lampCenter
        )
        drawCircle(
            color = Color(0xFFFFFDE7).copy(alpha = alpha),
            radius = ht * 0.12f,
            center = lampCenter
        )
        drawCircle(
            color = BrassRich.copy(alpha = alpha),
            radius = ht * 0.14f,
            center = lampCenter,
            style = Stroke(width = (1.1f * s).coerceAtLeast(0.7f))
        )

        // 8. Spoked vintage brass-and-iron wheels resting strictly on rail y = 0 + connecting rod
        val rearR = ht * 0.21f
        val frontR = ht * 0.16f
        val w1 = Offset(left + len * 0.18f, -rearR)
        val w2 = Offset(left + len * 0.46f, -rearR)
        val w3 = Offset(left + len * 0.76f, -frontR)
        drawSpokedTrainWheel(w1, rearR, alpha, s)
        drawSpokedTrainWheel(w2, rearR, alpha, s)
        drawSpokedTrainWheel(w3, frontR, alpha, s)
        // Gleaming brass side connecting rod
        drawLine(
            color = BrassBright.copy(alpha = 0.92f * alpha),
            start = Offset(w1.x, w1.y + rearR * 0.22f),
            end = Offset(w3.x, w3.y + frontR * 0.10f),
            strokeWidth = (1.6f * s).coerceAtLeast(0.9f),
            cap = StrokeCap.Round
        )
    }

    // Rising warm creamy-white steam puffs drifting straight upward from the smokestack top
    val tiltRad = localTiltDeg * PI / 180.0
    val localStackX = (-len * 0.50f) + len * 0.34f + len * 0.56f * 0.78f
    val localStackY = -ht * 1.28f
    val rx = (localStackX * cos(tiltRad) - localStackY * sin(tiltRad)).toFloat()
    val ry = (localStackX * sin(tiltRad) + localStackY * cos(tiltRad)).toFloat()
    val stackOrigin = Offset(railContact.x + facingSign * rx, railContact.y + ry)

    for (p in 0 until 4) {
        val pt = (steamPhase * 2.1f + p * 0.25f) % 1f
        val driftBack = -facingSign * pt * len * 0.36f
        val px = stackOrigin.x + driftBack + sin((pt * 2.4 + p) * PI).toFloat() * w * 0.004f * s
        val py = stackOrigin.y - pt * h * 0.048f * s
        val pr = w * (0.0042f + pt * 0.0115f) * s
        val pAlpha = (1f - pt) * 0.60f * alpha * sin(pt * PI).toFloat().coerceAtLeast(0.18f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFFBF2).copy(alpha = pAlpha),
                    Color(0xFFF3E2C8).copy(alpha = pAlpha * 0.45f),
                    Color.Transparent
                ),
                center = Offset(px, py),
                radius = pr
            ),
            radius = pr,
            center = Offset(px, py)
        )
    }
}

/**
 * Draws a crimson-and-gold lacquered miniature food carriage topped with a gilded serving platter,
 * warmly lit gourmet dish, and translucent glossy glass warming cloche — faithfully matching the
 * glowing food cars lining all four counters in `img_room_gravy_train.jpg`.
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
    val railContact = Offset(pose.position.x * w, pose.position.y * h)
    val s = pose.perspectiveScale
    val carLen = w * 0.048f * s
    val carHt = w * 0.022f * s
    val alpha = pose.tunnelAlpha
    val outlineW = (1.15f * s).coerceAtLeast(0.75f)
    val (facingSign, localTiltDeg) = uprightProfileOrientation(pose.angleDeg, maxTiltDeg = 28f)

    // Rail contact shadow
    drawOval(
        color = Color(0xFF140905).copy(alpha = 0.40f * alpha),
        topLeft = Offset(railContact.x - carLen * 0.54f, railContact.y - carHt * 0.16f),
        size = Size(carLen * 1.08f, carHt * 0.36f)
    )

    // 1. Crimson & burnished-gold rounded carriage chassis resting on the painted rails
    withTransform({
        translate(left = railContact.x, top = railContact.y)
        scale(scaleX = facingSign, scaleY = 1f, pivot = Offset.Zero)
        rotate(degrees = localTiltDeg, pivot = Offset.Zero)
    }) {
        val wheelR = carHt * 0.21f
        val left = -carLen * 0.50f
        val hullTop = -carHt * 0.62f
        val hullH = carHt * 0.44f

        // Two dark-iron & brass spoked wheels touching y = 0
        drawSpokedTrainWheel(Offset(left + carLen * 0.24f, -wheelR), wheelR, alpha, s)
        drawSpokedTrainWheel(Offset(left + carLen * 0.76f, -wheelR), wheelR, alpha, s)

        // Lacquered crimson rounded carriage hull (just like the painting's red-and-gold food cars!)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    CrimsonLight.copy(alpha = alpha),
                    CrimsonMid.copy(alpha = alpha),
                    CrimsonDeep.copy(alpha = alpha)
                ),
                startY = hullTop,
                endY = hullTop + hullH
            ),
            topLeft = Offset(left, hullTop),
            size = Size(carLen, hullH),
            cornerRadius = CornerRadius(carHt * 0.24f, carHt * 0.24f)
        )
        // Subtle regional accent trim ribbon near lower belly
        drawLine(
            color = regionAccent.copy(alpha = 0.78f * alpha),
            start = Offset(left + carLen * 0.12f, hullTop + hullH * 0.76f),
            end = Offset(left + carLen * 0.88f, hullTop + hullH * 0.76f),
            strokeWidth = (1.4f * s).coerceAtLeast(0.8f),
            cap = StrokeCap.Round
        )
        // Polished gold top collar molding
        drawLine(
            color = BrassBright.copy(alpha = alpha),
            start = Offset(left + carLen * 0.05f, hullTop + carHt * 0.04f),
            end = Offset(left + carLen * 0.95f, hullTop + carHt * 0.04f),
            strokeWidth = (2.0f * s).coerceAtLeast(1.0f),
            cap = StrokeCap.Round
        )
        // Iconic 3 golden brass studs along the crimson hull side
        for (rx in listOf(0.24f, 0.50f, 0.76f)) {
            drawCircle(
                color = BrassBright.copy(alpha = 0.95f * alpha),
                radius = carHt * 0.068f,
                center = Offset(left + carLen * rx, hullTop + hullH * 0.44f)
            )
        }
        // Crisp dark ink outline
        drawRoundRect(
            color = InkOutline.copy(alpha = 0.92f * alpha),
            topLeft = Offset(left, hullTop),
            size = Size(carLen, hullH),
            cornerRadius = CornerRadius(carHt * 0.24f, carHt * 0.24f),
            style = Stroke(width = outlineW)
        )
    }

    // 2. Gilded serving platter, warmly illuminated food dish, and glossy clear glass warming cloche
    val platterY = railContact.y - carHt * 0.62f
    val domeR = carLen * 0.39f
    val gentleTilt = localTiltDeg * 0.22f * facingSign

    withTransform({
        translate(left = railContact.x, top = platterY)
        rotate(degrees = gentleTilt, pivot = Offset.Zero)
    }) {
        // Warm golden halo beneath/around cloche matching the painting's lantern-lit glow
        val haloR = domeR * if (isTargetHintGlow) 1.80f else 1.38f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFE57F).copy(alpha = (if (isTargetHintGlow) 0.58f else 0.36f) * alpha),
                    Color(0xFFFFB74D).copy(alpha = (if (isTargetHintGlow) 0.24f else 0.13f) * alpha),
                    Color.Transparent
                ),
                center = Offset(0f, -domeR * 0.30f),
                radius = haloR
            ),
            radius = haloR,
            center = Offset(0f, -domeR * 0.30f)
        )

        // Gilded brass serving platter base
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(BrassBright.copy(alpha = alpha), BrassRich.copy(alpha = alpha), BrassDeep.copy(alpha = alpha)),
                startY = -domeR * 0.18f,
                endY = domeR * 0.24f
            ),
            topLeft = Offset(-domeR * 1.12f, -domeR * 0.18f),
            size = Size(domeR * 2.24f, domeR * 0.40f)
        )
        drawOval(
            color = InkOutline.copy(alpha = 0.80f * alpha),
            topLeft = Offset(-domeR * 1.12f, -domeR * 0.18f),
            size = Size(domeR * 2.24f, domeR * 0.40f),
            style = Stroke(width = outlineW * 0.8f)
        )

        if (!clocheLifted) {
            // Warmly illuminated gourmet dish visible INSIDE the clear glass cloche
            val foodW = domeR * 1.24f
            val foodH = domeR * 0.72f
            drawArc(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFB74D).copy(alpha = 0.96f * alpha),
                        Color(0xFFD86B1A).copy(alpha = 0.96f * alpha),
                        Color(0xFF8C360B).copy(alpha = 0.96f * alpha)
                    ),
                    startY = -foodH * 0.82f,
                    endY = domeR * 0.06f
                ),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(-foodW * 0.50f, -foodH * 0.76f),
                size = Size(foodW, foodH * 1.52f)
            )
            // Warm cream highlight & herb garnish fleck on the dish
            drawOval(
                color = Color(0xFFFFF3C4).copy(alpha = 0.75f * alpha),
                topLeft = Offset(-domeR * 0.26f, -domeR * 0.42f),
                size = Size(domeR * 0.42f, domeR * 0.18f)
            )
            drawCircle(
                color = Color(0xFF4CAF50).copy(alpha = 0.85f * alpha),
                radius = domeR * 0.09f,
                center = Offset(domeR * 0.14f, -domeR * 0.36f)
            )

            // Translucent clear domed glass warming cloche (NOT an opaque yellow blob!)
            drawArc(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFDF5).copy(alpha = 0.38f * alpha),
                        Color(0xFFFFE7A3).copy(alpha = 0.20f * alpha),
                        Color(0xFFFFD56B).copy(alpha = 0.34f * alpha)
                    ),
                    startY = -domeR * 0.98f,
                    endY = domeR * 0.08f
                ),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(-domeR, -domeR * 0.96f),
                size = Size(domeR * 2f, domeR * 1.92f)
            )
            // Crisp glass dome edge rim
            drawArc(
                color = Color(0xFFFFF8E1).copy(alpha = 0.86f * alpha),
                startAngle = 182f,
                sweepAngle = 176f,
                useCenter = false,
                topLeft = Offset(-domeR, -domeR * 0.96f),
                size = Size(domeR * 2f, domeR * 1.92f),
                style = Stroke(width = (1.35f * s).coerceAtLeast(0.85f), cap = StrokeCap.Round)
            )
            // Bold curved glossy white glass reflection on upper-left
            drawArc(
                color = Color.White.copy(alpha = 0.88f * alpha),
                startAngle = 198f,
                sweepAngle = 52f,
                useCenter = false,
                topLeft = Offset(-domeR * 0.78f, -domeR * 0.78f),
                size = Size(domeR * 1.56f, domeR * 1.56f),
                style = Stroke(width = (1.9f * s).coerceAtLeast(1.0f), cap = StrokeCap.Round)
            )
            // Subtle secondary glass glint on upper-right
            drawArc(
                color = Color(0xFFFFF8E1).copy(alpha = 0.52f * alpha),
                startAngle = 312f,
                sweepAngle = 28f,
                useCenter = false,
                topLeft = Offset(-domeR * 0.80f, -domeR * 0.80f),
                size = Size(domeR * 1.60f, domeR * 1.60f),
                style = Stroke(width = (1.2f * s).coerceAtLeast(0.7f), cap = StrokeCap.Round)
            )
            // Polished silver-brass finial knob on crown of glass dome
            drawCircle(
                color = BrassRich.copy(alpha = alpha),
                radius = domeR * 0.15f,
                center = Offset(0f, -domeR * 1.02f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f * alpha),
                radius = domeR * 0.06f,
                center = Offset(-domeR * 0.04f, -domeR * 1.05f)
            )
            drawCircle(
                color = InkOutline.copy(alpha = 0.82f * alpha),
                radius = domeR * 0.15f,
                center = Offset(0f, -domeR * 1.02f),
                style = Stroke(width = outlineW * 0.7f)
            )
        } else {
            // Cloche lifted — clean cream porcelain plate resting on the gilded platter
            drawOval(
                color = Color(0xFFFFFBF0).copy(alpha = 0.90f * alpha),
                topLeft = Offset(-domeR * 0.76f, -domeR * 0.12f),
                size = Size(domeR * 1.52f, domeR * 0.26f)
            )
        }
    }
}

/**
 * Draws an ornate mahogany-and-brass miniature return flatcar for sending empty plates back
 * into the kitchen tunnels, styled to blend seamlessly with the Victorian restaurant trains.
 */
fun DrawScope.drawReturnFlatcar(
    pose: TrackPose,
    plateLoaded: Boolean,
    highlighted: Boolean
) {
    if (pose.tunnelAlpha <= 0.04f) return
    val w = size.width
    val h = size.height
    val railContact = Offset(pose.position.x * w, pose.position.y * h)
    val s = pose.perspectiveScale
    val carLen = w * 0.046f * s
    val carHt = w * 0.020f * s
    val alpha = pose.tunnelAlpha
    val outlineW = (1.1f * s).coerceAtLeast(0.7f)
    val (facingSign, localTiltDeg) = uprightProfileOrientation(pose.angleDeg, maxTiltDeg = 28f)

    if (highlighted && !plateLoaded) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF40E8FF).copy(alpha = 0.44f * alpha), Color.Transparent),
                center = Offset(railContact.x, railContact.y - carHt * 0.45f),
                radius = carLen * 0.82f
            ),
            radius = carLen * 0.82f,
            center = Offset(railContact.x, railContact.y - carHt * 0.45f)
        )
    }

    drawOval(
        color = Color(0xFF140905).copy(alpha = 0.36f * alpha),
        topLeft = Offset(railContact.x - carLen * 0.52f, railContact.y - carHt * 0.15f),
        size = Size(carLen * 1.04f, carHt * 0.34f)
    )

    withTransform({
        translate(left = railContact.x, top = railContact.y)
        scale(scaleX = facingSign, scaleY = 1f, pivot = Offset.Zero)
        rotate(degrees = localTiltDeg, pivot = Offset.Zero)
    }) {
        val wheelR = carHt * 0.22f
        val left = -carLen * 0.50f
        val deckTop = -carHt * 0.58f
        val deckH = carHt * 0.40f

        drawSpokedTrainWheel(Offset(left + carLen * 0.23f, -wheelR), wheelR, alpha, s)
        drawSpokedTrainWheel(Offset(left + carLen * 0.77f, -wheelR), wheelR, alpha, s)

        val bedTopColor = when {
            plateLoaded -> Color(0xFF3E6B52)
            highlighted -> Color(0xFF1E5869)
            else -> Color(0xFF6B3E26)
        }
        val bedBotColor = when {
            plateLoaded -> Color(0xFF214231)
            highlighted -> Color(0xFF113542)
            else -> Color(0xFF3D2012)
        }
        val railAccent = when {
            plateLoaded -> Color(0xFF7CF5B5)
            highlighted -> Color(0xFF40E8FF)
            else -> BrassRich
        }

        // Warm mahogany slatted flatcar deck
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(bedTopColor.copy(alpha = alpha), bedBotColor.copy(alpha = alpha)),
                startY = deckTop,
                endY = deckTop + deckH
            ),
            topLeft = Offset(left, deckTop),
            size = Size(carLen, deckH),
            cornerRadius = CornerRadius(carHt * 0.14f, carHt * 0.14f)
        )
        drawRoundRect(
            color = InkOutline.copy(alpha = 0.90f * alpha),
            topLeft = Offset(left, deckTop),
            size = Size(carLen, deckH),
            cornerRadius = CornerRadius(carHt * 0.14f, carHt * 0.14f),
            style = Stroke(width = outlineW)
        )
        // Brass/highlighted side guardrails & corner stanchions
        val railTopY = deckTop - carHt * 0.26f
        for (px in listOf(0.08f, 0.92f)) {
            val xPos = left + carLen * px
            drawLine(
                color = railAccent.copy(alpha = alpha),
                start = Offset(xPos, deckTop),
                end = Offset(xPos, railTopY),
                strokeWidth = (1.6f * s).coerceAtLeast(0.9f),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = BrassBright.copy(alpha = alpha),
                radius = carHt * 0.06f,
                center = Offset(xPos, railTopY)
            )
        }
        drawLine(
            color = railAccent.copy(alpha = 0.85f * alpha),
            start = Offset(left + carLen * 0.08f, railTopY + carHt * 0.06f),
            end = Offset(left + carLen * 0.92f, railTopY + carHt * 0.06f),
            strokeWidth = (1.2f * s).coerceAtLeast(0.75f)
        )
    }

    // Empty cream-white gold-rimmed ceramic dinner plate riding upright back into the kitchen
    if (plateLoaded) {
        val pr = carLen * 0.34f
        val py = railContact.y - carHt * 0.72f
        drawOval(
            color = Color(0xFFFFFDF8).copy(alpha = alpha),
            topLeft = Offset(railContact.x - pr, py - pr * 0.34f),
            size = Size(pr * 2f, pr * 0.68f)
        )
        drawOval(
            color = BrassRich.copy(alpha = 0.92f * alpha),
            topLeft = Offset(railContact.x - pr, py - pr * 0.34f),
            size = Size(pr * 2f, pr * 0.68f),
            style = Stroke(width = (1.3f * s).coerceAtLeast(0.8f))
        )
        drawOval(
            color = Color(0xFFB0BEC5).copy(alpha = 0.85f * alpha),
            topLeft = Offset(railContact.x - pr * 0.58f, py - pr * 0.19f),
            size = Size(pr * 1.16f, pr * 0.38f),
            style = Stroke(width = (1.0f * s).coerceAtLeast(0.7f))
        )
    }
}

/**
 * Draws the trailing miniature Victorian tail coach / caboose matching the golden-ochre, crimson,
 * and burnished-brass style of the locomotives in `img_room_gravy_train.jpg`.
 */
fun DrawScope.drawMiniCaboose(
    pose: TrackPose,
    regionAccent: Color
) {
    if (pose.tunnelAlpha <= 0.04f) return
    val w = size.width
    val h = size.height
    val railContact = Offset(pose.position.x * w, pose.position.y * h)
    val s = pose.perspectiveScale
    val carLen = w * 0.042f * s
    val carHt = w * 0.025f * s
    val alpha = pose.tunnelAlpha
    val outlineW = (1.15f * s).coerceAtLeast(0.75f)
    val (facingSign, localTiltDeg) = uprightProfileOrientation(pose.angleDeg, maxTiltDeg = 28f)

    drawOval(
        color = Color(0xFF140905).copy(alpha = 0.36f * alpha),
        topLeft = Offset(railContact.x - carLen * 0.50f, railContact.y - carHt * 0.14f),
        size = Size(carLen, carHt * 0.32f)
    )

    withTransform({
        translate(left = railContact.x, top = railContact.y)
        scale(scaleX = facingSign, scaleY = 1f, pivot = Offset.Zero)
        rotate(degrees = localTiltDeg, pivot = Offset.Zero)
    }) {
        val wheelR = carHt * 0.19f
        val left = -carLen * 0.50f
        val bodyLeft = left + carLen * 0.08f
        val bodyW = carLen * 0.84f
        val bodyTop = -carHt * 0.90f
        val bodyH = carHt * 0.66f

        // Spoked wheels resting on rail y = 0
        drawSpokedTrainWheel(Offset(left + carLen * 0.25f, -wheelR), wheelR, alpha, s)
        drawSpokedTrainWheel(Offset(left + carLen * 0.75f, -wheelR), wheelR, alpha, s)

        // Dark iron base platform
        drawRoundRect(
            color = CastIronDark.copy(alpha = alpha),
            topLeft = Offset(left, -carHt * 0.30f),
            size = Size(carLen, carHt * 0.16f),
            cornerRadius = CornerRadius(carHt * 0.06f, carHt * 0.06f)
        )

        // Warm honey-gold upper coach + crimson lower skirt
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(CabGoldTop.copy(alpha = alpha), CabGoldMid.copy(alpha = alpha)),
                startY = bodyTop,
                endY = bodyTop + bodyH * 0.65f
            ),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(carHt * 0.08f, carHt * 0.08f)
        )
        drawRect(
            color = CrimsonMid.copy(alpha = 0.92f * alpha),
            topLeft = Offset(bodyLeft, bodyTop + bodyH * 0.60f),
            size = Size(bodyW, bodyH * 0.40f)
        )
        drawLine(
            color = BrassBright.copy(alpha = alpha),
            start = Offset(bodyLeft, bodyTop + bodyH * 0.60f),
            end = Offset(bodyLeft + bodyW, bodyTop + bodyH * 0.60f),
            strokeWidth = (1.3f * s).coerceAtLeast(0.8f)
        )
        // Subtle region accent trim along lower edge
        drawLine(
            color = regionAccent.copy(alpha = 0.75f * alpha),
            start = Offset(bodyLeft + bodyW * 0.08f, bodyTop + bodyH * 0.86f),
            end = Offset(bodyLeft + bodyW * 0.92f, bodyTop + bodyH * 0.86f),
            strokeWidth = (1.2f * s).coerceAtLeast(0.75f)
        )

        // Glowing warm lantern-lit arched windows
        val winW = bodyW * 0.28f
        val winH = bodyH * 0.36f
        val winY = bodyTop + bodyH * 0.14f
        for (wx in listOf(bodyLeft + bodyW * 0.14f, bodyLeft + bodyW * 0.58f)) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(WindowGlowCore.copy(alpha = 0.95f * alpha), WindowGlowEdge.copy(alpha = 0.90f * alpha)),
                    startY = winY,
                    endY = winY + winH
                ),
                topLeft = Offset(wx, winY),
                size = Size(winW, winH),
                cornerRadius = CornerRadius(carHt * 0.04f, carHt * 0.04f)
            )
            drawRoundRect(
                color = InkOutline.copy(alpha = 0.88f * alpha),
                topLeft = Offset(wx, winY),
                size = Size(winW, winH),
                cornerRadius = CornerRadius(carHt * 0.04f, carHt * 0.04f),
                style = Stroke(width = outlineW * 0.8f)
            )
        }
        drawRoundRect(
            color = InkOutline.copy(alpha = 0.94f * alpha),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(carHt * 0.08f, carHt * 0.08f),
            style = Stroke(width = outlineW)
        )

        // Overhanging bronze roof + little Victorian clerestory cupola
        drawRoundRect(
            color = CastIronMid.copy(alpha = alpha),
            topLeft = Offset(bodyLeft - carLen * 0.06f, bodyTop - carHt * 0.10f),
            size = Size(bodyW + carLen * 0.12f, carHt * 0.14f),
            cornerRadius = CornerRadius(carHt * 0.05f, carHt * 0.05f)
        )
        drawRoundRect(
            color = CabGoldMid.copy(alpha = alpha),
            topLeft = Offset(bodyLeft + bodyW * 0.28f, bodyTop - carHt * 0.28f),
            size = Size(bodyW * 0.44f, carHt * 0.20f),
            cornerRadius = CornerRadius(carHt * 0.04f, carHt * 0.04f)
        )
        drawRoundRect(
            color = InkOutline.copy(alpha = 0.90f * alpha),
            topLeft = Offset(bodyLeft + bodyW * 0.28f, bodyTop - carHt * 0.28f),
            size = Size(bodyW * 0.44f, carHt * 0.20f),
            cornerRadius = CornerRadius(carHt * 0.04f, carHt * 0.04f),
            style = Stroke(width = outlineW * 0.8f)
        )
        // Warm ruby tail lantern at rear (-X)
        drawCircle(
            color = Color(0xFFFF5252).copy(alpha = 0.92f * alpha),
            radius = carHt * 0.085f,
            center = Offset(left + carLen * 0.04f, bodyTop + bodyH * 0.50f)
        )
    }
}
