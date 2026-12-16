package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExpressDish
import com.example.model.ExpressRegion
import com.example.model.ExpressSpeed
import com.example.model.ExpressTrainCar
import com.example.model.WhistleStopExpressState
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassLight
import com.example.ui.theme.BrassMid
import com.example.ui.theme.ChampagneText
import com.example.ui.theme.EvergreenPine
import com.example.ui.theme.ParchmentEdge
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentMid
import com.example.ui.theme.ParchmentMutedInk
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodVoid
import java.util.Locale
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Computes the normalized loop progress `t in [0, 1)` for a specific [ExpressTrainCar] coupled
 * into its regional miniature train consist:
 * - Dish car 1 trails `TrainConsistOffsets.DISH_CAR_1` behind the vintage locomotive
 * - Dish car 2 trails `TrainConsistOffsets.DISH_CAR_2` behind the vintage locomotive
 * - Open empty-dish return flatcar trails `TrainConsistOffsets.RETURN_FLATCAR` behind the locomotive
 */
fun expressCarLoopProgress(
    car: ExpressTrainCar,
    allRegionCars: List<ExpressTrainCar>,
    globalPhase: Float
): Float {
    val headT = trainBasePhaseFor(car.region) + globalPhase
    val offset = if (car.isOutboundFlatcar) {
        TrainConsistOffsets.RETURN_FLATCAR
    } else {
        val inboundIndex = allRegionCars.filter { !it.isOutboundFlatcar }.indexOfFirst { it.id == car.id }
        if (inboundIndex <= 0) TrainConsistOffsets.DISH_CAR_1 else TrainConsistOffsets.DISH_CAR_2
    }
    return ((headT - offset) % 1f + 1f) % 1f
}

/**
 * Computes the live normalized (0..1) coordinate of a coupled flatcar along its curved U-bend
 * track in Whistle-Stop World Kitchen (`17601.png`).
 */
fun expressCarPosition(
    car: ExpressTrainCar,
    globalPhase: Float,
    allCars: List<ExpressTrainCar> = WhistleStopExpressState.defaultExpressCars()
): Offset {
    val regionCars = allCars.filter { it.region == car.region }
    val loopT = expressCarLoopProgress(car, regionCars, globalPhase)
    return sampleWhistleStopTrackPoint(car.region, loopT)
}

/**
 * Mounted directly inside the scaled `contentW x contentH` Whistle-Stop World Kitchen scene container.
 * Renders full perspective-scaled coupled miniature trains (vintage locomotive with puffing
 * smokestack + brass coupling bars + golden-cloche dish flatcars + empty return flatcar +
 * mini caboose) rounding the four curved U-bend booth tracks, plus compact clickable flatcar labels,
 * flying collected dish arcs, and mismatch steam puffs.
 */
@Composable
fun WhistleStopExpressTracksLayer(
    expressState: WhistleStopExpressState,
    contentW: Int,
    contentH: Int,
    globalPhase: Float,
    isDraggingPlate: Boolean,
    onTapCar: (carId: String, normX: Float, normY: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    // Animate flying dish from lifted cloche toward the bottom table tray
    val flyProgress = remember { Animatable(1f) }
    LaunchedEffect(expressState.flyingDish?.id) {
        if (expressState.flyingDish != null) {
            flyProgress.snapTo(0f)
            flyProgress.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
        }
    }

    // Animate soft white steam puff on mismatch
    val puffProgress = remember { Animatable(1f) }
    LaunchedEffect(expressState.steamPuff?.id) {
        if (expressState.steamPuff != null) {
            puffProgress.snapTo(0f)
            puffProgress.animateTo(1f, tween(durationMillis = 680, easing = FastOutSlowInEasing))
        }
    }

    val aspect = if (contentH > 0) contentW.toFloat() / contentH.toFloat() else 16f / 9f
    val plateArmed = isDraggingPlate || expressState.selectedPlateFromTray

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("whistle_stop_express_tracks_layer")
    ) {
        // Canvas layer: curved U-bend rail highlights + full coupled miniature trains + flying dish arc + steam puff
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // Subtle curved U-bend rail highlights aligned directly to all 4 painted tracks
            ExpressRegion.entries.forEach { region ->
                val accent = Color(region.accentHex)
                val fullLoop = Path().apply {
                    val steps = 96
                    for (step in 0..steps) {
                        val t = 0.04f + (step.toFloat() / steps) * 0.92f
                        val pt = sampleWhistleStopTrackPoint(region, t)
                        if (step == 0) moveTo(pt.x * w, pt.y * h) else lineTo(pt.x * w, pt.y * h)
                    }
                }
                drawPath(
                    path = fullLoop,
                    color = if (plateArmed) Color(0xFF40E8FF).copy(alpha = 0.34f) else accent.copy(alpha = 0.20f),
                    style = Stroke(width = if (plateArmed) 3.0f else 1.8f, cap = StrokeCap.Round)
                )
            }

            // Render all 4 complete coupled miniature trains (locomotive + 3 interactive flatcars + mini caboose)
            ExpressRegion.entries.forEach { region ->
                val accent = Color(region.accentHex)
                val regionCars = expressState.cars.filter { it.region == region }
                val inboundCars = regionCars.filter { !it.isOutboundFlatcar }
                val returnCar = regionCars.firstOrNull { it.isOutboundFlatcar }
                val headT = (trainBasePhaseFor(region) + globalPhase) % 1f

                val locoPose = sampleWhistleStopTrackPose(region, headT - TrainConsistOffsets.LOCOMOTIVE, aspect)
                val dish1Pose = sampleWhistleStopTrackPose(region, headT - TrainConsistOffsets.DISH_CAR_1, aspect)
                val dish2Pose = sampleWhistleStopTrackPose(region, headT - TrainConsistOffsets.DISH_CAR_2, aspect)
                val flatcarPose = sampleWhistleStopTrackPose(region, headT - TrainConsistOffsets.RETURN_FLATCAR, aspect)
                val caboosePose = sampleWhistleStopTrackPose(region, headT - TrainConsistOffsets.CABOOSE, aspect)

                // Brass couplings linking every car in the consist
                drawTrainCouplingLink(locoPose, dish1Pose)
                drawTrainCouplingLink(dish1Pose, dish2Pose)
                drawTrainCouplingLink(dish2Pose, flatcarPose)
                drawTrainCouplingLink(flatcarPose, caboosePose)

                // Depth-sort back-to-front along Y for natural 2.5D perspective overlap on U-bends
                val dish1 = inboundCars.getOrNull(0)
                val dish2 = inboundCars.getOrNull(1)
                val sortedUnits = listOf(
                    Triple(caboosePose.position.y, 4, caboosePose),
                    Triple(flatcarPose.position.y, 3, flatcarPose),
                    Triple(dish2Pose.position.y, 2, dish2Pose),
                    Triple(dish1Pose.position.y, 1, dish1Pose),
                    Triple(locoPose.position.y, 0, locoPose)
                ).sortedBy { it.first }

                sortedUnits.forEach { (_, slot, pose) ->
                    when (slot) {
                        0 -> drawVintageLocomotive(
                            pose = pose,
                            regionAccent = accent,
                            steamPhase = globalPhase * 2f
                        )
                        1 -> drawDishFlatcar(
                            pose = pose,
                            regionAccent = accent,
                            clocheLifted = dish1?.clocheLifted == true,
                            isTargetHintGlow = dish1?.dish != null &&
                                dish1.dish in expressState.targetDishes &&
                                dish1.dish !in expressState.collectedDishes
                        )
                        2 -> drawDishFlatcar(
                            pose = pose,
                            regionAccent = accent,
                            clocheLifted = dish2?.clocheLifted == true,
                            isTargetHintGlow = dish2?.dish != null &&
                                dish2.dish in expressState.targetDishes &&
                                dish2.dish !in expressState.collectedDishes
                        )
                        3 -> drawReturnFlatcar(
                            pose = pose,
                            plateLoaded = returnCar?.plateLoaded == true,
                            highlighted = plateArmed && returnCar?.plateLoaded == false
                        )
                        4 -> drawMiniCaboose(pose = pose, regionAccent = accent)
                    }
                }
            }

            // Flying dish cloche arc toward bottom tray
            val flying = expressState.flyingDish
            if (flying != null && flyProgress.value < 0.99f) {
                val p = flyProgress.value
                val startX = flying.startNormX * w
                val startY = flying.startNormY * h
                val targetX = w * 0.50f
                val targetY = h * 0.92f
                val curX = startX + (targetX - startX) * p
                val curY = startY + (targetY - startY) * p - sin(p * PI).toFloat() * h * 0.14f
                val r = w * (0.020f * (1f - p * 0.35f))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF59D), Color(0xFFFFB74D).copy(alpha = 0.5f), Color.Transparent),
                        center = Offset(curX, curY),
                        radius = r * 1.6f
                    ),
                    radius = r * 1.6f,
                    center = Offset(curX, curY)
                )
                drawCircle(color = Color(0xFFFFE082), radius = r * 0.72f, center = Offset(curX, curY))
            }

            // Soft white steam puff on mismatch
            val puff = expressState.steamPuff
            if (puff != null && puffProgress.value < 0.99f) {
                val p = puffProgress.value
                val baseX = puff.normX * w
                val baseY = puff.normY * h
                for (i in 0 until 4) {
                    val driftX = ((i - 1.5f) * w * 0.015f) * (0.4f + p)
                    val driftY = -p * h * (0.06f + i * 0.012f)
                    val radius = w * (0.012f + p * 0.024f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = (1f - p) * 0.75f), Color.Transparent),
                            center = Offset(baseX + driftX, baseY + driftY),
                            radius = radius
                        ),
                        radius = radius,
                        center = Offset(baseX + driftX, baseY + driftY)
                    )
                }
            }
        }

        // Compact, perspective-scaled interactive click targets & crisp dish labels anchored to each flatcar
        val density = LocalDensity.current
        val baseHitWDp = with(density) { (contentW * 0.095f).toDp().coerceIn(38.dp, 68.dp) }
        val baseHitHDp = with(density) { (contentH * 0.078f).toDp().coerceIn(18.dp, 28.dp) }
        val hitWpx = with(density) { baseHitWDp.roundToPx() }
        val hitHpx = with(density) { baseHitHDp.roundToPx() }

        expressState.cars.forEach { car ->
            val regionCars = expressState.cars.filter { it.region == car.region }
            val loopT = expressCarLoopProgress(car, regionCars, globalPhase)
            val pose = sampleWhistleStopTrackPose(car.region, loopT, aspect)
            if (pose.tunnelAlpha <= 0.06f) return@forEach

            val pos = pose.position
            val accent = Color(car.region.accentHex)
            val highlightFlatcar = car.isOutboundFlatcar && !car.plateLoaded && plateArmed
            val isNeededDish = !car.isOutboundFlatcar &&
                !car.clocheLifted &&
                car.dish != null &&
                car.dish in expressState.targetDishes &&
                car.dish !in expressState.collectedDishes
            val pillZ = when {
                highlightFlatcar -> 3.5f
                isNeededDish -> 3.0f
                else -> 1.0f + pos.y
            }
            // Anchor compact dish tag right above the painted glass cloche / flatcar bed
            val cx = (pos.x * contentW - hitWpx / 2f).roundToInt()
                .coerceIn(0, (contentW - hitWpx).coerceAtLeast(0))
            val cy = (pos.y * contentH - hitHpx * 0.85f).roundToInt()
                .coerceIn(0, (contentH - hitHpx).coerceAtLeast(0))

            Box(
                modifier = Modifier
                    .zIndex(pillZ)
                    .offset { IntOffset(cx, cy) }
                    .size(width = baseHitWDp, height = baseHitHDp)
                    .graphicsLayer {
                        val s = (0.76f + (pose.perspectiveScale - 0.48f) * 0.44f).coerceIn(0.76f, 1.06f)
                        scaleX = s
                        scaleY = s
                        alpha = pose.tunnelAlpha
                    }
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onTapCar(car.id, pos.x, pos.y) }
                    .testTag("express_car_${car.id}"),
                contentAlignment = Alignment.Center
            ) {
                if (car.isOutboundFlatcar) {
                    FlatcarLabelPill(
                        label = if (car.plateLoaded) "Loaded" else "Return",
                        accent = if (car.plateLoaded) Color(0xFF69F0AE) else if (highlightFlatcar) Color(0xFF40E8FF) else BrassLight,
                        highlighted = highlightFlatcar || car.plateLoaded
                    )
                } else {
                    FlatcarLabelPill(
                        label = if (car.clocheLifted) "Served" else (car.dish?.shortLabel ?: ""),
                        accent = if (car.clocheLifted) BrassMid else accent,
                        highlighted = !car.clocheLifted,
                        dish = if (car.clocheLifted) null else car.dish
                    )
                }
            }
        }
    }
}

@Composable
private fun FlatcarLabelPill(
    label: String,
    accent: Color,
    highlighted: Boolean,
    dish: ExpressDish? = null
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = WoodVoid.copy(alpha = if (highlighted) 0.88f else 0.66f),
        border = BorderStroke(if (highlighted) 1.2.dp else 0.8.dp, accent.copy(alpha = 0.92f)),
        shadowElevation = if (highlighted) 4.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (dish != null) {
                ExpressDishIcon(
                    dish = dish,
                    modifier = Modifier.size(13.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(accent, CircleShape)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = ChampagneText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Vintage Order Ticket HUD (top-right) + Bottom Table Tray with collected dishes &
 * 3 stackable empty ceramic plates (supporting click-to-arm AND drag-and-drop onto outbound flatcars).
 */
@Composable
fun WhistleStopExpressHudOverlay(
    expressState: WhistleStopExpressState,
    quarkEnergy: Int,
    sceneBoundsInRoot: Rect?,
    globalPhase: Float,
    onToggleSpeed: () -> Unit,
    onTogglePlateSelection: () -> Unit,
    onDropPlateOnFlatcar: (String) -> Unit,
    onDraggingPlateChanged: (Boolean) -> Unit,
    onStartNewOrder: () -> Unit,
    onResetRun: () -> Unit = {},
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var viewportTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var draggingPlateRootPos by remember { mutableStateOf<Offset?>(null) }

    fun findClosestOutboundFlatcar(rootPos: Offset): String? {
        val bounds = sceneBoundsInRoot ?: return null
        if (!bounds.contains(rootPos)) return null
        val normX = (rootPos.x - bounds.left) / bounds.width
        val normY = (rootPos.y - bounds.top) / bounds.height
        val candidates = expressState.cars.filter { it.isOutboundFlatcar && !it.plateLoaded }
        val match = candidates
            .map { car ->
                val p = expressCarPosition(car, globalPhase, expressState.cars)
                car.id to hypot((normX - p.x).toDouble(), (normY - p.y).toDouble())
            }
            .minByOrNull { it.second }
        return if (match != null && match.second <= 0.16) match.first else null
    }

    val speedMultLabel = remember(expressState.speedMultiplier) {
        val formatted = String.format(Locale.US, "%.2fx", expressState.speedMultiplier)
        if (expressState.speedMultiplier >= WhistleStopExpressState.MAX_SPEED_MULTIPLIER - 0.001f) {
            "$formatted MAX"
        } else {
            formatted
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { viewportTopLeftInRoot = it.positionInRoot() }
    ) {
        // 1. Compact Vintage Order Ticket HUD at Top-Right
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ParchmentLight.copy(alpha = 0.96f),
            border = BorderStroke(
                width = if (expressState.isNewHighScore) 2.2.dp else 1.8.dp,
                color = if (expressState.isNewHighScore) Color(0xFFFFD54F) else BrassDark
            ),
            shadowElevation = 10.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 8.dp)
                .widthIn(min = 186.dp, max = 224.dp)
                .testTag("express_order_ticket_hud")
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(listOf(ParchmentLight, ParchmentMid))
                    )
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Header: ORDER #X + Reset Run + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ORDER #${expressState.currentOrderNumber}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.7.sp
                        ),
                        color = ParchmentInk
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(ParchmentEdge.copy(alpha = 0.75f))
                                .clickable(onClick = onResetRun)
                                .testTag("express_reset_run_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = "Reset Run",
                                tint = ParchmentInk,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(ParchmentEdge.copy(alpha = 0.75f))
                                .clickable(onClick = onClose)
                                .testTag("express_close_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Whistle-Stop Express",
                                tint = ParchmentInk,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Diegetic Order Tally & Persistent High Score Counter Strip
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (expressState.isNewHighScore) Color(0xFF3A2910) else WoodVoid.copy(alpha = 0.92f),
                    border = BorderStroke(
                        width = if (expressState.isNewHighScore) 1.4.dp else 1.dp,
                        color = if (expressState.isNewHighScore) Color(0xFFFFD54F) else BrassMid
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Orders Completed: ${expressState.ordersCompleted}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = ChampagneText,
                                maxLines = 1,
                                modifier = Modifier.testTag("express_orders_completed_text")
                            )
                            if (expressState.isNewHighScore) {
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = Color(0xFFFFD54F),
                                    modifier = Modifier.testTag("express_new_high_score_badge")
                                ) {
                                    Text(
                                        text = "NEW BEST!",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 7.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = WoodVoid,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "High Score",
                                tint = if (expressState.isNewHighScore) Color(0xFFFFE57F) else BrassLight,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "Best / High Score: ${expressState.highScore}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = if (expressState.isNewHighScore) Color(0xFFFFE57F) else BrassLight,
                                maxLines = 1,
                                modifier = Modifier.testTag("express_high_score_text")
                            )
                        }
                    }
                }

                // Speed Toggle + Progressive Speed Multiplier Display
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (expressState.speed == ExpressSpeed.BULLET_TRAIN) Color(0xFF4E2620) else WoodDark,
                    border = BorderStroke(1.dp, BrassMid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleSpeed)
                        .testTag("express_speed_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = BrassLight,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${expressState.speed.label} • $speedMultLabel",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ChampagneText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Progressive Target Dishes (1-2 on Order 1 up to 6 max — scrollable for tall lists)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 112.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    expressState.targetDishes.forEach { dish ->
                        val done = dish in expressState.collectedDishes
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                ExpressDishIcon(
                                    dish = dish,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${dish.region.label}: ${dish.label}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (done) FontWeight.Normal else FontWeight.Bold,
                                        textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = if (done) ParchmentMutedInk else ParchmentInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (done) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Collected ${dish.label}",
                                    tint = EvergreenPine,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                // Empty Plates Returned: X/3 counter
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = WoodDark.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, if (expressState.emptyPlatesReturned >= 3) Color(0xFF69F0AE) else BrassMid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Empty Plates Returned: ${expressState.emptyPlatesReturned}/3",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (expressState.emptyPlatesReturned >= 3) Color(0xFF69F0AE) else BrassLight,
                        modifier = Modifier
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                            .testTag("express_plates_returned_text")
                    )
                }

                // Reward banner + Next Order button once complete
                if (expressState.isOrderComplete) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EvergreenPine,
                        border = BorderStroke(
                            width = 1.3.dp,
                            color = if (expressState.isNewHighScore) Color(0xFFFFE57F) else BrassLight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("express_reward_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = if (expressState.isNewHighScore) Icons.Rounded.EmojiEvents else Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = Color(0xFFFFF176),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (expressState.ordersCompleted == 1) {
                                        "+20 Quark ($quarkEnergy%) • Clue!"
                                    } else {
                                        "Order #${expressState.currentOrderNumber} Done • $speedMultLabel!"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = ChampagneText,
                                    maxLines = 1
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = WoodDark,
                                border = BorderStroke(1.dp, BrassLight),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onStartNewOrder)
                                    .testTag("express_play_again_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = BrassLight,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "Next Order",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = ChampagneText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Bottom Table Tray holding collected dishes & 3 stackable empty plates
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = WoodDark.copy(alpha = 0.94f),
            border = BorderStroke(1.5.dp, BrassLight),
            shadowElevation = 10.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp, start = 8.dp, end = 8.dp)
                .widthIn(max = 380.dp)
                .testTag("express_table_tray")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Collected dish tray slots (horizontally scrollable up to 6 dishes)
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    expressState.targetDishes.forEach { dish ->
                        val collected = dish in expressState.collectedDishes
                        val accent = Color(dish.region.accentHex)
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = if (collected) EvergreenPine.copy(alpha = 0.85f) else WoodVoid.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (collected) BrassLight else accent.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (collected) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        ExpressDishIcon(
                                            dish = dish,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Collected ${dish.label}",
                                            tint = BrassLight,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                } else {
                                    ExpressDishIcon(
                                        dish = dish,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = dish.shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (collected) ChampagneText else BrassMid,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Divider
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(30.dp)
                        .background(BrassMid.copy(alpha = 0.6f))
                )

                // 3 Stackable Dirty/Empty Ceramic Plates (Tap OR Drag onto an outbound flatcar!)
                var plateStackRootOrigin by remember { mutableStateOf(Offset.Zero) }
                val hasPlates = expressState.emptyPlatesRemaining > 0
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        expressState.selectedPlateFromTray -> Color(0xFF154252)
                        hasPlates -> SlateDeep
                        else -> WoodVoid.copy(alpha = 0.7f)
                    },
                    border = BorderStroke(
                        width = if (expressState.selectedPlateFromTray) 1.8.dp else 1.2.dp,
                        color = if (expressState.selectedPlateFromTray) Color(0xFF40E8FF) else BrassMid
                    ),
                    modifier = Modifier
                        .onGloballyPositioned { plateStackRootOrigin = it.positionInRoot() }
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = hasPlates, onClick = onTogglePlateSelection)
                        .pointerInput(hasPlates, expressState.cars, globalPhase) {
                            if (!hasPlates) return@pointerInput
                            detectDragGestures(
                                onDragStart = { localOffset ->
                                    draggingPlateRootPos = plateStackRootOrigin + localOffset
                                    onDraggingPlateChanged(true)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    draggingPlateRootPos = (draggingPlateRootPos ?: plateStackRootOrigin) + dragAmount
                                },
                                onDragEnd = {
                                    val dropPos = draggingPlateRootPos
                                    draggingPlateRootPos = null
                                    onDraggingPlateChanged(false)
                                    if (dropPos != null) {
                                        val hitFlatcar = findClosestOutboundFlatcar(dropPos)
                                        if (hitFlatcar != null) {
                                            onDropPlateOnFlatcar(hitFlatcar)
                                        }
                                    }
                                },
                                onDragCancel = {
                                    draggingPlateRootPos = null
                                    onDraggingPlateChanged(false)
                                }
                            )
                        }
                        .testTag("express_empty_plate_stack")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        // Stackable ceramic plates mini-graphic
                        Canvas(modifier = Modifier.size(width = 24.dp, height = 22.dp)) {
                            val count = expressState.emptyPlatesRemaining
                            for (i in 0 until count) {
                                val y = size.height * (0.76f - i * 0.22f)
                                drawOval(
                                    color = Color(0xFFECEFF1),
                                    topLeft = Offset(size.width * 0.08f, y - 4f),
                                    size = Size(size.width * 0.84f, 8f)
                                )
                                drawOval(
                                    color = Color(0xFF90A4AE),
                                    topLeft = Offset(size.width * 0.08f, y - 4f),
                                    size = Size(size.width * 0.84f, 8f),
                                    style = Stroke(width = 1.2f)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Plates ×${expressState.emptyPlatesRemaining}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (expressState.selectedPlateFromTray) Color(0xFF80DEEA) else ChampagneText,
                                maxLines = 1
                            )
                            Text(
                                text = if (hasPlates) "Drag / Tap" else "All Sent!",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                                color = BrassLight,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Floating dragged ceramic plate ghost tracking finger
        draggingPlateRootPos?.let { rootPos ->
            val density = LocalDensity.current
            val ghostPx = with(density) { 46.dp.roundToPx() }
            val lx = (rootPos.x - viewportTopLeftInRoot.x - ghostPx / 2f).roundToInt()
            val ly = (rootPos.y - viewportTopLeftInRoot.y - ghostPx / 2f).roundToInt()
            Canvas(
                modifier = Modifier
                    .offset { IntOffset(lx, ly) }
                    .size(46.dp)
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF40E8FF).copy(alpha = 0.45f), Color.Transparent),
                        center = center,
                        radius = size.minDimension * 0.5f
                    )
                )
                drawOval(
                    color = Color(0xFFFAFAFA),
                    topLeft = Offset(size.width * 0.12f, size.height * 0.28f),
                    size = Size(size.width * 0.76f, size.height * 0.44f)
                )
                drawOval(
                    color = Color(0xFF78909C),
                    topLeft = Offset(size.width * 0.24f, size.height * 0.36f),
                    size = Size(size.width * 0.52f, size.height * 0.28f),
                    style = Stroke(width = 2f)
                )
            }
        }
    }
}

/**
 * Continuous frame-delta track loop phase integrator (0f..1f) driven by [speed] ("Local Express"
 * vs. "Bullet Train") and the progressive [speedMultiplier]. Integrating frame deltas ensures that
 * speed-ups between orders accelerate smoothly without teleporting, snapping, or desyncing the
 * coupled food cars and empty-dish return flatcars on any of the four regional tracks.
 */
@Composable
fun rememberExpressTrackPhase(
    speed: ExpressSpeed,
    speedMultiplier: Float = 1f
): Float {
    var phase by remember { mutableFloatStateOf(0f) }
    val latestSpeed by rememberUpdatedState(speed)
    val latestMultiplier by rememberUpdatedState(speedMultiplier)

    LaunchedEffect(Unit) {
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSec = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val safeMult = latestMultiplier.coerceIn(0.5f, WhistleStopExpressState.MAX_SPEED_MULTIPLIER)
                    val effectiveDurationSec = (latestSpeed.loopDurationMs / safeMult)
                        .coerceAtLeast(WhistleStopExpressState.MIN_LOOP_DURATION_MS.toFloat()) / 1000f
                    phase = (phase + deltaSec / effectiveDurationSec) % 1f
                }
                lastFrameNanos = frameNanos
            }
        }
    }
    return phase
}
