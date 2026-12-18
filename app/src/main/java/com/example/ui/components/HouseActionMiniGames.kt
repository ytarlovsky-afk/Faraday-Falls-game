package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrassLight
import com.example.ui.theme.BrassMid
import com.example.ui.theme.ChampagneText
import com.example.ui.theme.CreamMutedText
import com.example.ui.theme.EvergreenPine
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodHighlight
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

// =========================================================================
// 3. SLEDDING HILL DOWNHILL RUN (Cozy, Untimed Scenic Cruise)
// =========================================================================

private enum class SledItemKind { SNOWFLAKE, COCOA_MUG, PINE_TREE, SNOWMAN }

private data class SledEntity(
    val id: Int,
    val lane: Int, // 0, 1, 2
    val yNorm: Float, // 0f top -> 1.15f bottom
    val kind: SledItemKind
)

@Composable
internal fun SleddingRunGameContent(
    bestScore: Int,
    onScoreChanged: (Int, Boolean) -> Unit,
    onExit: () -> Unit
) {
    var sledLane by remember { mutableIntStateOf(1) }
    var visualLaneX by remember { mutableFloatStateOf(1f) }
    var progress by remember { mutableFloatStateOf(0f) } // 0..1 scenic run to Frozen Lake
    var score by remember { mutableIntStateOf(0) }
    var snowflakesCollected by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var bumpFlash by remember { mutableFloatStateOf(0f) }
    var runComplete by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Glide left or right to collect snowflakes & cocoa on your way to the Frozen Lake!") }

    val entities = remember { mutableStateListOf<SledEntity>() }
    var nextEntityId by remember { mutableIntStateOf(1) }
    var spawnAccumulator by remember { mutableFloatStateOf(0f) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    fun resetRun() {
        sledLane = 1
        visualLaneX = 1f
        progress = 0f
        score = 0
        snowflakesCollected = 0
        streak = 0
        bumpFlash = 0f
        runComplete = false
        entities.clear()
        spawnAccumulator = 0f
        statusText = "Glide left or right to collect snowflakes & cocoa on your way to the Frozen Lake!"
        onScoreChanged(0, false)
    }

    LaunchedEffect(runComplete) {
        if (runComplete) return@LaunchedEffect
        val rng = Random(System.currentTimeMillis())
        while (!runComplete) {
            delay(32L)
            val dt = 0.032f
            // Smooth sled glide toward chosen lane
            visualLaneX += (sledLane.toFloat() - visualLaneX) * 0.28f
            if (bumpFlash > 0f) bumpFlash = (bumpFlash - dt * 2.4f).coerceAtLeast(0f)

            // Cozy unhurried cruise speed (~26 seconds down to the frozen lake)
            progress = (progress + dt * 0.038f).coerceAtMost(1f)
            spawnAccumulator += dt

            if (spawnAccumulator >= 0.72f && progress < 0.90f) {
                spawnAccumulator = 0f
                val obstacleLane = rng.nextInt(3)
                val rewardLane = (obstacleLane + 1 + rng.nextInt(2)) % 3
                val obstacleKind = if (rng.nextFloat() < 0.62f) SledItemKind.PINE_TREE else SledItemKind.SNOWMAN
                val rewardKind = if (rng.nextFloat() < 0.22f) SledItemKind.COCOA_MUG else SledItemKind.SNOWFLAKE
                entities.add(SledEntity(nextEntityId++, obstacleLane, -0.06f, obstacleKind))
                entities.add(SledEntity(nextEntityId++, rewardLane, -0.14f, rewardKind))
            }

            val sledY = 0.80f
            val toRemove = mutableListOf<SledEntity>()
            for (i in entities.indices) {
                val e = entities[i]
                val ny = e.yNorm + dt * 0.56f
                val updated = e.copy(yNorm = ny)
                entities[i] = updated

                val nearSled = abs(ny - sledY) < 0.068f && abs(e.lane - visualLaneX) < 0.42f
                if (nearSled) {
                    toRemove.add(updated)
                    when (e.kind) {
                        SledItemKind.SNOWFLAKE -> {
                            streak += 1
                            snowflakesCollected += 1
                            val pts = 25 + (streak.coerceAtMost(6) - 1) * 5
                            score += pts
                            statusText = "Sparkling snowflake caught! (+$pts pts)"
                            onScoreChanged(score, false)
                        }
                        SledItemKind.COCOA_MUG -> {
                            streak += 1
                            score += 60
                            statusText = "Warm hot cocoa boost! (+60 pts)"
                            onScoreChanged(score, false)
                        }
                        SledItemKind.PINE_TREE, SledItemKind.SNOWMAN -> {
                            streak = 0
                            bumpFlash = 1f
                            statusText = if (e.kind == SledItemKind.SNOWMAN) {
                                "Poof! Bumped a friendly snowman—keep cruising downhill!"
                            } else {
                                "Whoosh! Brushed a snowy pine branch—no worries, glide on!"
                            }
                        }
                    }
                } else if (ny > 1.12f) {
                    toRemove.add(updated)
                }
            }
            if (toRemove.isNotEmpty()) {
                entities.removeAll(toRemove.toSet())
            }

            if (progress >= 1f) {
                score += 100 // Scenic arrival bonus
                runComplete = true
                onScoreChanged(score, true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (runComplete) {
            HouseGameSummaryCard(
                headline = "Arrived at the Frozen Alpine Lake!",
                detail = "Zoey & Ayla cheered the whole way down! You collected $snowflakesCollected glowing snowflakes plus a +100 lakeside finish bonus.",
                score = score,
                bestScore = maxOf(bestScore, score),
                onPlayAgain = ::resetRun,
                onExit = onExit
            )
            return@Column
        }

        // Progress to Frozen Lake
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Trail to Frozen Lake",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF81D4FA)
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrassLight
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                color = Color(0xFF81D4FA),
                trackColor = Color(0xFF1A2A42),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )
        }

        // Interactive 3-Lane Alpine Slope Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.6.dp, BrassMid.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                .testTag("sledding_canvas")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val third = size.width / 3f
                            sledLane = when {
                                offset.x < third -> 0
                                offset.x < third * 2f -> 1
                                else -> 2
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = { dragAccumulator = 0f },
                            onHorizontalDrag = { _, dragAmount ->
                                dragAccumulator += dragAmount
                                if (dragAccumulator > 48f) {
                                    sledLane = (sledLane + 1).coerceAtMost(2)
                                    dragAccumulator = 0f
                                } else if (dragAccumulator < -48f) {
                                    sledLane = (sledLane - 1).coerceAtLeast(0)
                                    dragAccumulator = 0f
                                }
                            }
                        )
                    }
            ) {
                val w = size.width
                val h = size.height
                val laneWidth = w / 3f

                // Moonlit alpine snow slope
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1A3152), Color(0xFFDCEBF8), Color(0xFFF3F8FD))
                    )
                )

                // Soft snow-bank borders & lane divider tracks
                for (lane in 1..2) {
                    val x = lane * laneWidth
                    drawLine(
                        color = Color(0xFF8FB6D9).copy(alpha = 0.45f),
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 3f
                    )
                }

                // Scrolling runner snow tracks
                val trackOffset = ((progress * 18f) % 1f) * 44f
                for (lane in 0..2) {
                    val cx = laneWidth * (lane + 0.5f)
                    var ty = trackOffset - 44f
                    while (ty < h) {
                        drawLine(
                            color = Color(0xFFAAC9E6).copy(alpha = 0.4f),
                            start = Offset(cx - 12f, ty),
                            end = Offset(cx - 12f, ty + 20f),
                            strokeWidth = 2.2f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0xFFAAC9E6).copy(alpha = 0.4f),
                            start = Offset(cx + 12f, ty),
                            end = Offset(cx + 12f, ty + 20f),
                            strokeWidth = 2.2f,
                            cap = StrokeCap.Round
                        )
                        ty += 44f
                    }
                }

                // Draw entities (pine trees, snowmen, snowflakes, cocoa mugs)
                entities.forEach { e ->
                    val cx = laneWidth * (e.lane + 0.5f)
                    val cy = e.yNorm * h
                    when (e.kind) {
                        SledItemKind.SNOWFLAKE -> {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF4FC3F7).copy(alpha = 0.55f), Color.Transparent),
                                    center = Offset(cx, cy),
                                    radius = 24f
                                ),
                                radius = 24f,
                                center = Offset(cx, cy)
                            )
                            val r = 12f
                            drawLine(Color(0xFF0288D1), Offset(cx - r, cy), Offset(cx + r, cy), 3.2f, StrokeCap.Round)
                            drawLine(Color(0xFF0288D1), Offset(cx, cy - r), Offset(cx, cy + r), 3.2f, StrokeCap.Round)
                            drawLine(Color(0xFFE1F5FE), Offset(cx - r * 0.7f, cy - r * 0.7f), Offset(cx + r * 0.7f, cy + r * 0.7f), 2.5f, StrokeCap.Round)
                            drawLine(Color(0xFFE1F5FE), Offset(cx + r * 0.7f, cy - r * 0.7f), Offset(cx - r * 0.7f, cy + r * 0.7f), 2.5f, StrokeCap.Round)
                        }

                        SledItemKind.COCOA_MUG -> {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFFFCA28).copy(alpha = 0.50f), Color.Transparent),
                                    center = Offset(cx, cy),
                                    radius = 26f
                                ),
                                radius = 26f,
                                center = Offset(cx, cy)
                            )
                            drawRoundRect(
                                color = Color(0xFFC62828),
                                topLeft = Offset(cx - 12f, cy - 10f),
                                size = Size(24f, 22f),
                                cornerRadius = CornerRadius(5f, 5f)
                            )
                            drawCircle(
                                color = Color(0xFFFFF8E1),
                                radius = 6f,
                                center = Offset(cx, cy - 8f)
                            )
                        }

                        SledItemKind.PINE_TREE -> {
                            drawRect(
                                color = Color(0xFF5D4037),
                                topLeft = Offset(cx - 5f, cy + 8f),
                                size = Size(10f, 12f)
                            )
                            val treePath = Path().apply {
                                moveTo(cx, cy - 26f)
                                lineTo(cx + 22f, cy + 12f)
                                lineTo(cx - 22f, cy + 12f)
                                close()
                            }
                            drawPath(treePath, color = EvergreenPine)
                            val capPath = Path().apply {
                                moveTo(cx, cy - 26f)
                                lineTo(cx + 11f, cy - 8f)
                                lineTo(cx - 11f, cy - 8f)
                                close()
                            }
                            drawPath(capPath, color = Color.White.copy(alpha = 0.90f))
                        }

                        SledItemKind.SNOWMAN -> {
                            drawCircle(Color.White, radius = 15f, center = Offset(cx, cy + 8f))
                            drawCircle(Color(0xFF90A4AE), radius = 15f, center = Offset(cx, cy + 8f), style = Stroke(1.5f))
                            drawCircle(Color.White, radius = 10f, center = Offset(cx, cy - 10f))
                            drawCircle(Color(0xFF90A4AE), radius = 10f, center = Offset(cx, cy - 10f), style = Stroke(1.5f))
                            // Red knit beanie + scarf
                            drawRect(Color(0xFFD32F2F), Offset(cx - 10f, cy - 2f), Size(20f, 5f))
                            drawArc(Color(0xFF1E88E5), 180f, 180f, true, Offset(cx - 9f, cy - 22f), Size(18f, 14f))
                        }
                    }
                }

                // Draw vintage wooden runner sled
                val sledX = laneWidth * (visualLaneX + 0.5f)
                val sledY = h * 0.80f
                val sledTilt = (sledLane.toFloat() - visualLaneX) * 10f

                // Steel runners
                drawLine(Color(0xFF546E7A), Offset(sledX - 18f, sledY - 22f), Offset(sledX - 18f, sledY + 24f), 4f, StrokeCap.Round)
                drawLine(Color(0xFF546E7A), Offset(sledX + 18f, sledY - 22f), Offset(sledX + 18f, sledY + 24f), 4f, StrokeCap.Round)
                // Varnished wood deck
                drawRoundRect(
                    color = if (bumpFlash > 0.2f) Color(0xFFFF8A65) else Color(0xFF8D4E2A),
                    topLeft = Offset(sledX - 16f + sledTilt * 0.3f, sledY - 20f),
                    size = Size(32f, 42f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = BrassLight,
                    topLeft = Offset(sledX - 16f + sledTilt * 0.3f, sledY - 20f),
                    size = Size(32f, 42f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 2.4f)
                )
                // Cozy scarf & rider hats
                drawCircle(Color(0xFFC62828), radius = 8f, center = Offset(sledX, sledY - 4f))
                drawCircle(Color(0xFF26A69A), radius = 6.5f, center = Offset(sledX, sledY + 10f))
            }
        }

        // Large 48dp accessible Left / Center / Right steering controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { sledLane = (sledLane - 1).coerceAtLeast(0) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WoodHighlight,
                    contentColor = ChampagneText
                ),
                border = BorderStroke(1.2.dp, BrassMid),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("sled_steer_left")
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Steer Left")
                Spacer(Modifier.width(4.dp))
                Text("Left", fontWeight = FontWeight.ExtraBold)
            }
            Button(
                onClick = { sledLane = (sledLane + 1).coerceAtMost(2) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WoodHighlight,
                    contentColor = ChampagneText
                ),
                border = BorderStroke(1.2.dp, BrassMid),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("sled_steer_right")
            ) {
                Text("Right", fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Steer Right")
            }
        }

        Text(
            text = statusText,
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// =========================================================================
// 4. OCEAN BATHROOM RAINBOW BUBBLE POP (Cozy & Untimed Endless/Goal)
// =========================================================================

private enum class BubbleHue(val color: Color, val label: String) {
    CORAL(Color(0xFFFF708D), "Coral"),
    AQUA(Color(0xFF4DD0E1), "Aqua"),
    EMERALD(Color(0xFF69F0AE), "Seafoam"),
    GOLD(Color(0xFFFFD54F), "Sunbeam"),
    PEARL(Color(0xFFE1BEE7), "Rainbow Pearl")
}

private data class FloatingBubble(
    val id: Int,
    val xNorm: Float,
    val yNorm: Float,
    val radiusNorm: Float,
    val speed: Float,
    val driftSeed: Float,
    val hue: BubbleHue
)

private data class PopSpark(
    val xNorm: Float,
    val yNorm: Float,
    val color: Color,
    val life: Float // 1f -> 0f
)

@Composable
internal fun BubblePopGameContent(
    bestScore: Int,
    onScoreChanged: (Int, Boolean) -> Unit,
    onExit: () -> Unit
) {
    var score by remember { mutableIntStateOf(0) }
    var poppedCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var statusTip by remember {
        mutableStateOf("Tap bioluminescent bubbles! Nearby matching colors chain-pop for bonus resonance.")
    }

    val bubbles = remember { mutableStateListOf<FloatingBubble>() }
    val sparks = remember { mutableStateListOf<PopSpark>() }
    var nextId by remember { mutableIntStateOf(1) }
    var timeAcc by remember { mutableFloatStateOf(0f) }

    fun spawnBubble(rng: Random, startY: Float = 1.08f): FloatingBubble {
        val isPearl = rng.nextFloat() < 0.12f
        val hue = if (isPearl) {
            BubbleHue.PEARL
        } else {
            val std = listOf(BubbleHue.CORAL, BubbleHue.AQUA, BubbleHue.EMERALD, BubbleHue.GOLD)
            std[rng.nextInt(std.size)]
        }
        return FloatingBubble(
            id = nextId++,
            xNorm = 0.12f + rng.nextFloat() * 0.76f,
            yNorm = startY,
            radiusNorm = if (isPearl) 0.082f else (0.068f + rng.nextFloat() * 0.022f),
            speed = 0.11f + rng.nextFloat() * 0.07f,
            driftSeed = rng.nextFloat() * 6.28f,
            hue = hue
        )
    }

    fun resetPop() {
        score = 0
        poppedCount = 0
        finished = false
        bubbles.clear()
        sparks.clear()
        statusTip = "Tap bioluminescent bubbles! Nearby matching colors chain-pop for bonus resonance."
        onScoreChanged(0, false)
    }

    LaunchedEffect(finished) {
        if (finished) return@LaunchedEffect
        val rng = Random(System.currentTimeMillis())
        if (bubbles.isEmpty()) {
            repeat(9) { idx ->
                bubbles.add(spawnBubble(rng, startY = 0.25f + (idx % 5) * 0.16f))
            }
        }
        var spawnTimer = 0f
        while (!finished) {
            delay(32L)
            val dt = 0.032f
            timeAcc += dt
            spawnTimer += dt
            if (spawnTimer >= 0.65f && bubbles.size < 13) {
                spawnTimer = 0f
                bubbles.add(spawnBubble(rng))
            }

            for (i in bubbles.indices) {
                val b = bubbles[i]
                val nextY = b.yNorm - b.speed * dt
                val swayX = (b.xNorm + sin(timeAcc * 1.8f + b.driftSeed) * 0.0014f).coerceIn(0.09f, 0.91f)
                bubbles[i] = if (nextY < -0.10f) {
                    b.copy(xNorm = 0.12f + rng.nextFloat() * 0.76f, yNorm = 1.08f)
                } else {
                    b.copy(xNorm = swayX, yNorm = nextY)
                }
            }

            val expired = mutableListOf<PopSpark>()
            for (i in sparks.indices) {
                val s = sparks[i].copy(life = sparks[i].life - dt * 2.5f)
                if (s.life <= 0f) expired.add(s) else sparks[i] = s
            }
            if (expired.isNotEmpty()) sparks.removeAll(expired.toSet())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (finished) {
            HouseGameSummaryCard(
                headline = "Ocean Bathroom Sparkling Calm!",
                detail = "You popped $poppedCount bioluminescent bubbles—Ayla's glowing coral tub is peaceful and shimmering!",
                score = score,
                bestScore = maxOf(bestScore, score),
                onPlayAgain = ::resetPop,
                onExit = onExit
            )
            return@Column
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Bubbles Popped: $poppedCount (Goal: 25+)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (poppedCount >= 25) Color(0xFF81C784) else Color(0xFF80DEEA)
            )
            if (poppedCount >= 25) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF81C784), modifier = Modifier.size(16.dp))
                    Text("Cozy Goal Met!", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF81C784))
                }
            }
        }

        // Bioluminescent Bubble Tank Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.6.dp, Color(0xFF80DEEA).copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                .testTag("bubble_pop_canvas")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { tap ->
                            if (size.width <= 0 || size.height <= 0) return@detectTapGestures
                            val tx = tap.x / size.width
                            val ty = tap.y / size.height
                            val hit = bubbles.lastOrNull { b ->
                                val dx = (tx - b.xNorm)
                                val dy = (ty - b.yNorm) * (size.height.toFloat() / size.width.toFloat())
                                hypot(dx, dy) <= b.radiusNorm * 1.45f
                            } ?: return@detectTapGestures

                            val poppedSet = mutableSetOf(hit)
                            if (hit.hue == BubbleHue.PEARL) {
                                // Rainbow pearl cascades into all nearby bubbles!
                                bubbles.forEach { other ->
                                    if (hypot(other.xNorm - hit.xNorm, other.yNorm - hit.yNorm) <= 0.36f) {
                                        poppedSet.add(other)
                                    }
                                }
                            } else {
                                // BFS cluster pop of matching nearby hues
                                val queue = ArrayDeque<FloatingBubble>()
                                queue.add(hit)
                                while (queue.isNotEmpty()) {
                                    val curr = queue.removeFirst()
                                    bubbles.forEach { other ->
                                        if (other !in poppedSet && other.hue == hit.hue &&
                                            hypot(other.xNorm - curr.xNorm, other.yNorm - curr.yNorm) <= 0.28f
                                        ) {
                                            poppedSet.add(other)
                                            queue.add(other)
                                        }
                                    }
                                }
                            }

                            bubbles.removeAll(poppedSet)
                            poppedSet.forEach { b ->
                                sparks.add(PopSpark(b.xNorm, b.yNorm, b.hue.color, 1f))
                            }
                            val n = poppedSet.size
                            poppedCount += n
                            val pts = if (hit.hue == BubbleHue.PEARL) {
                                n * 35
                            } else {
                                n * 20 + if (n > 1) (n - 1) * 15 else 0
                            }
                            score += pts
                            statusTip = when {
                                hit.hue == BubbleHue.PEARL -> "Rainbow Pearl Cascade! Popped $n bubbles (+$pts pts)!"
                                n > 1 -> "${hit.hue.label} Resonance Chain ×$n! (+$pts pts)"
                                else -> "Popped a glowing ${hit.hue.label} bubble (+$pts pts)!"
                            }
                            onScoreChanged(score, false)
                        }
                    }
            ) {
                val w = size.width
                val h = size.height

                // Deep bioluminescent twilight bath backdrop
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF19123B), Color(0xFF1D2452), Color(0xFF0E344D))
                    )
                )

                // Soft glowing coral floor aura
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xFF26C6DA).copy(alpha = 0.22f)),
                        startY = h * 0.72f,
                        endY = h
                    )
                )

                // Pop ripple sparks
                sparks.forEach { s ->
                    val cx = s.xNorm * w
                    val cy = s.yNorm * h
                    val r = (1f - s.life) * 44f + 12f
                    drawCircle(
                        color = s.color.copy(alpha = s.life * 0.85f),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3f)
                    )
                }

                // Floating iridescent bubbles
                bubbles.forEach { b ->
                    val cx = b.xNorm * w
                    val cy = b.yNorm * h
                    val r = b.radiusNorm * w
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.35f),
                                b.hue.color.copy(alpha = 0.45f),
                                b.hue.color.copy(alpha = 0.82f)
                            ),
                            center = Offset(cx - r * 0.28f, cy - r * 0.28f),
                            radius = r * 1.15f
                        ),
                        radius = r,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = if (b.hue == BubbleHue.PEARL) Color(0xFFFFF59D) else Color.White.copy(alpha = 0.75f),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = if (b.hue == BubbleHue.PEARL) 3.2f else 2f)
                    )
                    // Specular bubble glint
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = r * 0.22f,
                        center = Offset(cx - r * 0.32f, cy - r * 0.32f)
                    )
                }
            }
        }

        Text(
            text = statusTip,
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = ::resetPop,
                border = BorderStroke(1.2.dp, BrassMid),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("bubble_reset_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = ChampagneText, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Fresh Bath", color = ChampagneText, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = {
                    finished = true
                    onScoreChanged(score, true)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassMid,
                    contentColor = ParchmentInk
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("bubble_finish_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Save & Finish", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
