package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FaradayStoryData
import com.example.data.FaradayWorldData
import com.example.model.ActiveOverlay
import com.example.model.GameUiState
import com.example.model.HouseMiniGameType
import com.example.model.RoomId
import com.example.model.SceneGeometry
import com.example.model.WorldDiscoverySpot
import com.example.model.WorldLocationPin
import com.example.ui.components.DominiAdaptiveCabinet
import com.example.ui.components.ExplorerPassportDialog
import com.example.ui.components.StoryJournalDialog
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassLight
import com.example.ui.theme.BrassMid
import com.example.ui.theme.ChampagneText
import com.example.ui.theme.CreamMutedText
import com.example.ui.theme.DominiGlassPalette
import com.example.ui.theme.EvergreenPine
import com.example.ui.theme.FestivePalette
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.SlateMid
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodMid
import com.example.ui.theme.WoodVoid
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun FaradayWorldScreen(
    state: GameUiState,
    onUpdatePlayerPosition: (Float, Float, Boolean) -> Unit,
    onUpdateWorldZoom: (Float) -> Unit = {},
    onEnterRoomFromWorld: (RoomId) -> Unit,
    onDiscoverWorldSpot: (WorldDiscoverySpot) -> Unit,
    onDismissDiscovery: () -> Unit,
    onOpenJournal: () -> Unit,
    onOpenPassport: () -> Unit = {},
    onOpenHouseMiniGame: (HouseMiniGameType) -> Unit = {},
    onQuickPlayExpress: () -> Unit = {},
    onReopenDialogue: (String) -> Unit = {},
    onDismissOverlay: () -> Unit,
    onToggleOrientation: () -> Unit,
    onReturnToTitle: () -> Unit
) {
    BackHandler {
        when {
            state.worldMapState.activeDiscovery != null -> onDismissDiscovery()
            state.activeOverlay != ActiveOverlay.None -> onDismissOverlay()
            else -> onReturnToTitle()
        }
    }

    val scope = rememberCoroutineScope()
    var focusedPin by remember { mutableStateOf<WorldLocationPin?>(null) }
    var focusedDiscovery by remember { mutableStateOf<WorldDiscoverySpot?>(null) }

    val animFocusX = remember { Animatable(state.worldMapState.playerX.coerceIn(0.05f, 0.95f)) }
    val animFocusY = remember { Animatable(state.worldMapState.playerY.coerceIn(0.08f, 0.92f)) }

    LaunchedEffect(state.worldMapState.playerX, state.worldMapState.playerY) {
        if (!animFocusX.isRunning && !animFocusY.isRunning) {
            animFocusX.snapTo(state.worldMapState.playerX.coerceIn(0.05f, 0.95f))
            animFocusY.snapTo(state.worldMapState.playerY.coerceIn(0.08f, 0.92f))
        }
    }

    val animTransition = rememberInfiniteTransition(label = "world_atmosphere")
    val snowPhase by animTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "snow_phase"
    )
    val glowPulse by animTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_pulse"
    )

    DominiAdaptiveCabinet { isLandscape ->
        Column(modifier = Modifier.fillMaxSize()) {
            // Ornate Top World Header
            WorldOverworldHeader(
                state = state,
                compact = isLandscape,
                onOpenJournal = onOpenJournal,
                onOpenPassport = onOpenPassport,
                onToggleOrientation = onToggleOrientation,
                onReturnToTitle = onReturnToTitle
            )

            // Smooth Pan & Pinch-to-Zoom Interactive Overworld Map
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(WoodVoid)
                    .clipToBounds()
            ) {
                val viewportW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val viewportH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                val imageRatio = SceneGeometry.WORLD_MAP_SIZE.aspectRatio
                val viewportRatio = viewportW / viewportH

                val fitW: Float
                val fitH: Float
                if (viewportRatio > imageRatio) {
                    fitH = viewportH
                    fitW = viewportH * imageRatio
                } else {
                    fitW = viewportW
                    fitH = viewportW / imageRatio
                }

                val fillScale = max(viewportW / fitW, viewportH / fitH)
                val minZoom = 1f
                val defaultZoom = if (isLandscape) max(fillScale, 1.15f) else max(fillScale * 0.92f, 1.18f)
                val closeUpZoom = max(fillScale * 1.48f, 1.95f)
                val maxZoom = max(fillScale * 2.4f, 3.2f)

                val initialZoom = state.worldMapState.zoomScale?.coerceIn(minZoom, maxZoom) ?: defaultZoom
                val animZoom = remember(isLandscape) { Animatable(initialZoom) }

                val currentZoom = animZoom.value.coerceIn(minZoom, maxZoom)
                val contentW = (fitW * currentZoom).roundToInt().coerceAtLeast(1)
                val contentH = (fitH * currentZoom).roundToInt().coerceAtLeast(1)

                fun clampFocusForZoom(fx: Float, fy: Float, z: Float): Pair<Float, Float> {
                    val cw = (fitW * z).coerceAtLeast(1f)
                    val ch = (fitH * z).coerceAtLeast(1f)
                    val halfVisibleX = min(0.5f, viewportW / (2f * cw))
                    val halfVisibleY = min(0.5f, viewportH / (2f * ch))
                    val clampedX = if (halfVisibleX >= 0.5f) 0.5f else fx.coerceIn(halfVisibleX, 1f - halfVisibleX)
                    val clampedY = if (halfVisibleY >= 0.5f) 0.5f else fy.coerceIn(halfVisibleY, 1f - halfVisibleY)
                    return clampedX to clampedY
                }

                fun smoothFlyTo(targetX: Float, targetY: Float, targetZoom: Float) {
                    val z = targetZoom.coerceIn(minZoom, maxZoom)
                    val (cx, cy) = clampFocusForZoom(targetX, targetY, z)
                    onUpdatePlayerPosition(cx, cy, true)
                    onUpdateWorldZoom(z)
                    scope.launch {
                        launch {
                            animZoom.animateTo(z, tween(durationMillis = 360, easing = FastOutSlowInEasing))
                        }
                        launch {
                            animFocusX.animateTo(cx, tween(durationMillis = 360, easing = FastOutSlowInEasing))
                        }
                        launch {
                            animFocusY.animateTo(cy, tween(durationMillis = 360, easing = FastOutSlowInEasing))
                        }
                    }
                }

                fun smoothZoomTo(targetZoom: Float) {
                    smoothFlyTo(animFocusX.value, animFocusY.value, targetZoom)
                }

                val maxPanX = max(0f, (contentW - viewportW) / 2f)
                val maxPanY = max(0f, (contentH - viewportH) / 2f)
                val cameraPanX = ((0.5f - animFocusX.value) * contentW).coerceIn(-maxPanX, maxPanX)
                val cameraPanY = ((0.5f - animFocusY.value) * contentH).coerceIn(-maxPanY, maxPanY)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        // Direct 1-finger pan & 2-finger pinch-to-zoom anywhere on the map
                        .pointerInput(fitW, fitH, viewportW, viewportH, minZoom, maxZoom) {
                            detectTransformGestures { centroid, pan, gestureZoom, _ ->
                                val oldZoom = animZoom.value
                                val newZoom = (oldZoom * gestureZoom).coerceIn(minZoom, maxZoom)
                                val oldW = (fitW * oldZoom).coerceAtLeast(1f)
                                val oldH = (fitH * oldZoom).coerceAtLeast(1f)
                                val newW = (fitW * newZoom).coerceAtLeast(1f)
                                val newH = (fitH * newZoom).coerceAtLeast(1f)

                                // Keep the pinch focal point steady under the user's fingers while panning
                                val offsetFromCenterX = centroid.x - viewportW / 2f
                                val offsetFromCenterY = centroid.y - viewportH / 2f
                                val zoomShiftX = if (oldZoom != newZoom) {
                                    offsetFromCenterX * (1f / oldW - 1f / newW)
                                } else 0f
                                val zoomShiftY = if (oldZoom != newZoom) {
                                    offsetFromCenterY * (1f / oldH - 1f / newH)
                                } else 0f

                                val rawFocusX = animFocusX.value - pan.x / newW + zoomShiftX
                                val rawFocusY = animFocusY.value - pan.y / newH + zoomShiftY
                                val (clampedX, clampedY) = clampFocusForZoom(rawFocusX, rawFocusY, newZoom)

                                scope.launch {
                                    animZoom.snapTo(newZoom)
                                    animFocusX.snapTo(clampedX)
                                    animFocusY.snapTo(clampedY)
                                }
                                onUpdatePlayerPosition(clampedX, clampedY, true)
                                onUpdateWorldZoom(newZoom)
                            }
                        }
                        // Double-tap to zoom smoothly in/out; single-tap empty snow clears preview card
                        .pointerInput(fitW, fitH, viewportW, viewportH, minZoom, closeUpZoom) {
                            detectTapGestures(
                                onTap = {
                                    focusedPin = null
                                    focusedDiscovery = null
                                },
                                onDoubleTap = { tapOffset ->
                                    val z = animZoom.value
                                    if (z > minZoom + 0.35f) {
                                        smoothFlyTo(0.5f, 0.5f, minZoom)
                                    } else {
                                        val cw = (fitW * z).coerceAtLeast(1f)
                                        val ch = (fitH * z).coerceAtLeast(1f)
                                        val tappedNormX = animFocusX.value + (tapOffset.x - viewportW / 2f) / cw
                                        val tappedNormY = animFocusY.value + (tapOffset.y - viewportH / 2f) / ch
                                        smoothFlyTo(tappedNormX, tappedNormY, closeUpZoom)
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(cameraPanX.roundToInt(), cameraPanY.roundToInt()) }
                            .layout { measurable, _ ->
                                val placeable = measurable.measure(Constraints.fixed(contentW, contentH))
                                layout(placeable.width, placeable.height) {
                                    placeable.placeRelative(0, 0)
                                }
                            }
                            .testTag("faraday_world_canvas")
                    ) {
                        // Winter Aerial Photograph of Faraday Falls Valley
                        Image(
                            painter = painterResource(id = R.drawable.img_world_faraday_map),
                            contentDescription = "Winter aerial view of Faraday Falls Valley",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Subtle ambient valley shimmer, focused-pin beacon, and gentle snowfall (no cartoon sprite)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Subtle sapphire crystal shimmer over waterfall bend, Secret Lab hillside, and Observatory crest
                            val crystalSpots = listOf(
                                Offset(w * 0.51f, h * 0.45f),
                                Offset(w * 0.74f, h * 0.48f),
                                Offset(w * 0.78f, h * 0.18f)
                            )
                            crystalSpots.forEach { spot ->
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            FestivePalette.FrostBlueBell.copy(alpha = 0.12f + glowPulse * 0.14f),
                                            Color.Transparent
                                        ),
                                        center = spot,
                                        radius = w * 0.055f
                                    ),
                                    radius = w * 0.055f,
                                    center = spot
                                )
                            }

                            // Soft golden beacon ring around a focused destination
                            val beaconPos = when {
                                focusedPin != null -> Offset(focusedPin!!.normX * w, focusedPin!!.normY * h)
                                focusedDiscovery != null -> Offset(focusedDiscovery!!.normX * w, focusedDiscovery!!.normY * h)
                                else -> null
                            }
                            beaconPos?.let { pos ->
                                val outerR = (16f + glowPulse * 12f).dp.toPx()
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            FestivePalette.WarmLanternGlow.copy(alpha = 0.32f),
                                            Color.Transparent
                                        ),
                                        center = pos,
                                        radius = outerR
                                    ),
                                    radius = outerR,
                                    center = pos
                                )
                                drawCircle(
                                    color = BrassLight.copy(alpha = 0.85f - glowPulse * 0.35f),
                                    radius = (11f + glowPulse * 7f).dp.toPx(),
                                    center = pos,
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }

                            // Gentle snowfall across the valley
                            val flakeCount = 24
                            for (i in 0 until flakeCount) {
                                val seedX = ((i * 137) % 100) / 100f
                                val seedY = ((i * 73) % 100) / 100f
                                val fy = ((seedY + snowPhase * (0.4f + (i % 3) * 0.2f)) % 1f) * h
                                val fx = ((seedX + sin(snowPhase * 2.0 * PI + i).toFloat() * 0.014f + 1f) % 1f) * w
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.50f),
                                    radius = (1.4f + (i % 3) * 0.7f).dp.toPx(),
                                    center = Offset(fx, fy)
                                )
                            }
                        }

                        // Outdoor World Discovery Labeled Pins (Tap opens immediately!)
                        FaradayWorldData.discoverySpots.forEach { spot ->
                            val isDiscovered = spot.id in state.worldMapState.discoveredSpots
                            val isFocused = focusedDiscovery?.id == spot.id
                            val shortBadgeTitle = when (spot.id) {
                                "disc_think_tank" -> "Think Tank & Observatory"
                                "disc_waterfall_lake" -> "Falls & Skating Pond"
                                else -> spot.title
                            }
                            Box(
                                modifier = Modifier
                                    .layout { measurable, _ ->
                                        val placeable = measurable.measure(Constraints(minWidth = 0, maxWidth = contentW))
                                        val x = (spot.normX * contentW - placeable.width / 2f).roundToInt()
                                            .coerceIn(4, (contentW - placeable.width - 4).coerceAtLeast(4))
                                        val y = (spot.normY * contentH - placeable.height / 2f).roundToInt()
                                            .coerceIn(4, (contentH - placeable.height - 4).coerceAtLeast(4))
                                        layout(placeable.width, placeable.height) {
                                            placeable.placeRelative(x, y)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    onClick = {
                                        focusedPin = null
                                        focusedDiscovery = spot
                                        onUpdatePlayerPosition(spot.normX, spot.normY, true)
                                        onUpdateWorldZoom(animZoom.value)
                                        onDiscoverWorldSpot(spot)
                                    },
                                    modifier = Modifier.testTag("world_discovery_${spot.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isDiscovered) EvergreenPine.copy(alpha = 0.90f) else SlateDeep.copy(alpha = 0.92f),
                                    border = BorderStroke(
                                        width = if (isFocused) 2.2.dp else 1.4.dp,
                                        color = if (isFocused) FestivePalette.WarmLanternGlow else BrassLight
                                    ),
                                    shadowElevation = if (isFocused) 8.dp else 4.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isDiscovered) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                            contentDescription = "Discover ${spot.title}",
                                            tint = if (isDiscovered) Color(0xFFA5D6A7) else FestivePalette.WarmLanternGlow,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = shortBadgeTitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            color = ChampagneText,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Enterable Faraday Falls Location Pins (Tap enters smoothly right away!)
                        FaradayWorldData.locationPins.forEach { pin ->
                            val isFocused = focusedPin?.id == pin.id
                            val isSolved = FaradayStoryData.roomFor(pin.roomId).puzzleType?.let {
                                it in state.solvedPuzzles
                            } ?: (pin.roomId in state.visitedRooms)
                            Box(
                                modifier = Modifier
                                    .layout { measurable, _ ->
                                        val placeable = measurable.measure(Constraints(minWidth = 0, maxWidth = contentW))
                                        val x = (pin.normX * contentW - placeable.width / 2f).roundToInt()
                                            .coerceIn(4, (contentW - placeable.width - 4).coerceAtLeast(4))
                                        val y = (pin.normY * contentH - placeable.height - 6).roundToInt()
                                            .coerceIn(4, (contentH - placeable.height - 4).coerceAtLeast(4))
                                        layout(placeable.width, placeable.height) {
                                            placeable.placeRelative(x, y)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    onClick = {
                                        focusedDiscovery = null
                                        focusedPin = pin
                                        onUpdatePlayerPosition(pin.normX, pin.normY, true)
                                        onUpdateWorldZoom(animZoom.value)
                                        onEnterRoomFromWorld(pin.roomId)
                                    },
                                    modifier = Modifier.testTag("world_pin_${pin.roomId.name.lowercase()}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isFocused) EvergreenPine.copy(alpha = 0.95f) else WoodDark.copy(alpha = 0.90f),
                                    border = BorderStroke(
                                        width = if (isFocused) 2.2.dp else 1.4.dp,
                                        color = if (isFocused) FestivePalette.WarmLanternGlow else Color(pin.accentHex)
                                    ),
                                    shadowElevation = if (isFocused) 8.dp else 4.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSolved) Icons.Rounded.CheckCircle else Icons.Rounded.Place,
                                            contentDescription = pin.title,
                                            tint = if (isSolved) Color(0xFF81C784) else Color(pin.accentHex),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = pin.title,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp
                                            ),
                                            color = ChampagneText,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Top-left Clean Map Navigation Hint Pill (no cartoon sprite)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WoodVoid.copy(alpha = 0.86f),
                    border = BorderStroke(1.2.dp, BrassMid),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = BrassLight,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Pinch or drag map • Tap any place to visit",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = ChampagneText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Top-right Simple, Smooth Zoom Controls (- | Full / Zoom% | +)
                val isAtFullOverview = currentZoom <= minZoom + 0.08f
                val zoomLabel = if (isAtFullOverview) {
                    "Full"
                } else {
                    "${((currentZoom / minZoom) * 100f).roundToInt()}%"
                }
                Surface(
                    shape = CircleShape,
                    color = WoodDark.copy(alpha = 0.90f),
                    border = BorderStroke(1.3.dp, BrassLight.copy(alpha = 0.85f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { smoothZoomTo(currentZoom / 1.35f) },
                            enabled = !isAtFullOverview,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("world_zoom_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Zoom out map",
                                tint = if (isAtFullOverview) CreamMutedText.copy(alpha = 0.45f) else ChampagneText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    if (isAtFullOverview) {
                                        smoothZoomTo(closeUpZoom)
                                    } else {
                                        smoothFlyTo(0.5f, 0.5f, minZoom)
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("world_zoom_fit_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = zoomLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = BrassLight
                            )
                        }
                        IconButton(
                            onClick = { smoothZoomTo(currentZoom * 1.35f) },
                            enabled = currentZoom < maxZoom - 0.05f,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("world_zoom_in_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Zoom in map",
                                tint = if (currentZoom >= maxZoom - 0.05f) CreamMutedText.copy(alpha = 0.45f) else ChampagneText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Bottom-Right Focused Destination Quick-Enter Card (sits cleanly above bottom bar)
                androidx.compose.animation.AnimatedVisibility(
                    visible = focusedPin != null || focusedDiscovery != null,
                    enter = fadeIn(tween(220)),
                    exit = fadeOut(tween(180)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 12.dp, bottom = 68.dp)
                ) {
                    val pin = focusedPin
                    val disc = focusedDiscovery
                    if (pin != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SlateDeep.copy(alpha = 0.94f),
                            border = BorderStroke(1.8.dp, BrassLight),
                            shadowElevation = 8.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${pin.chapterBadge} • ${pin.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrassLight
                                )
                                Text(
                                    text = pin.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CreamMutedText
                                )
                                Button(
                                    onClick = { onEnterRoomFromWorld(pin.roomId) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EvergreenPine,
                                        contentColor = ChampagneText
                                    ),
                                    border = BorderStroke(1.2.dp, BrassLight),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("world_enter_nearby_button")
                                ) {
                                    Text(text = "Visit Place", style = MaterialTheme.typography.labelLarge)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    } else if (disc != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SlateDeep.copy(alpha = 0.94f),
                            border = BorderStroke(1.8.dp, FestivePalette.WarmLanternGlow),
                            shadowElevation = 8.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${disc.chapterBadge} • ${disc.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = FestivePalette.WarmLanternGlow
                                )
                                Button(
                                    onClick = { onDiscoverWorldSpot(disc) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = WoodMid,
                                        contentColor = ChampagneText
                                    ),
                                    border = BorderStroke(1.2.dp, BrassLight),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("world_inspect_nearby_button")
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "Explore Spot", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                // Bottom Quick-Destination Bar is placed outside BoxWithConstraints; wire flyTo via local helper lambdas below
                // Attach bottom bar inside Column using the same smoothFlyTo scope!
                // (Wait: keep bottom bar cleanly inside BoxWithConstraints bottom OR hoist animZoom? Let's place it cleanly via overlay padding or hoist animZoom!)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(WoodMid.copy(alpha = 0.96f), WoodDark, WoodVoid)))
                        .border(1.dp, BrassDark)
                        .navigationBarsPadding()
                        .padding(vertical = 7.dp)
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(FaradayWorldData.locationPins, key = { it.id }) { pin ->
                            val isFocused = focusedPin?.id == pin.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isFocused) EvergreenPine else SlateMid,
                                border = BorderStroke(
                                    width = if (isFocused) 1.8.dp else 1.2.dp,
                                    color = if (isFocused) BrassLight else BrassMid.copy(alpha = 0.75f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        focusedDiscovery = null
                                        if (isFocused) {
                                            onEnterRoomFromWorld(pin.roomId)
                                        } else {
                                            focusedPin = pin
                                            smoothFlyTo(pin.normX, pin.normY, max(currentZoom, closeUpZoom))
                                        }
                                    }
                                    .testTag("world_quick_chip_${pin.roomId.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Place,
                                        contentDescription = null,
                                        tint = Color(pin.accentHex),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = pin.title,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ChampagneText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        items(FaradayWorldData.discoverySpots, key = { it.id }) { spot ->
                            val isFocused = focusedDiscovery?.id == spot.id
                            val isDiscovered = spot.id in state.worldMapState.discoveredSpots
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isFocused) EvergreenPine else SlateDeep,
                                border = BorderStroke(
                                    width = if (isFocused) 1.8.dp else 1.2.dp,
                                    color = if (isFocused) FestivePalette.WarmLanternGlow else BrassMid.copy(alpha = 0.75f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        focusedPin = null
                                        if (isFocused) {
                                            onDiscoverWorldSpot(spot)
                                        } else {
                                            focusedDiscovery = spot
                                            smoothFlyTo(spot.normX, spot.normY, max(currentZoom, closeUpZoom))
                                        }
                                    }
                                    .testTag("world_quick_spot_${spot.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDiscovered) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (isDiscovered) Color(0xFFA5D6A7) else FestivePalette.WarmLanternGlow,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = spot.title,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ChampagneText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Non-blocking World Discovery Lore Card (outer wrapper passes touches through to the map!)
        state.worldMapState.activeDiscovery?.let { spot ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 68.dp),
                contentAlignment = if (spot.normY > 0.55f) Alignment.TopCenter else Alignment.BottomCenter
            ) {
                val responsiveMaxHeight = (maxHeight * 0.45f).coerceIn(160.dp, 280.dp)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DominiGlassPalette.GlassBottom.copy(alpha = 0.95f),
                    border = BorderStroke(1.8.dp, DominiGlassPalette.GoldFiligree),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .heightIn(max = responsiveMaxHeight)
                        .testTag("world_discovery_dialog")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = DominiGlassPalette.GlassChip,
                                border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Text(
                                    text = "${spot.chapterBadge} • Faraday Falls World",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DominiGlassPalette.GoldTitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = onDismissDiscovery, modifier = Modifier.size(44.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = DominiGlassPalette.MistSubtext)
                            }
                        }
                        Text(
                            text = spot.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = DominiGlassPalette.GoldTitle
                        )
                        Text(
                            text = spot.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DominiGlassPalette.IvoryBody
                        )
                        Button(
                            onClick = onDismissDiscovery,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("world_discovery_close_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DominiGlassPalette.EmeraldButton)
                        ) {
                            Text("Keep Exploring Faraday Falls", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        if (state.activeOverlay == ActiveOverlay.JournalModal) {
            StoryJournalDialog(
                state = state,
                onReopenDialogue = onReopenDialogue,
                onDismiss = onDismissOverlay
            )
        } else if (state.activeOverlay == ActiveOverlay.PassportModal) {
            ExplorerPassportDialog(
                unlockedStamps = state.unlockedPassportStamps,
                unlockedBadges = state.unlockedPassportBadges,
                houseBestScores = state.houseMiniGameBestScores,
                expressHighScore = state.whistleStopExpress.highScore,
                onLaunchMiniGame = onOpenHouseMiniGame,
                onLaunchExpress = onQuickPlayExpress,
                onDismiss = onDismissOverlay
            )
        }
    }
}

@Composable
private fun WorldOverworldHeader(
    state: GameUiState,
    compact: Boolean,
    onOpenJournal: () -> Unit,
    onOpenPassport: () -> Unit,
    onToggleOrientation: () -> Unit,
    onReturnToTitle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(WoodDark, WoodMid, WoodDark)))
            .statusBarsPadding()
            .border(1.dp, BrassDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (compact) 5.dp else 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Open Town Map • ${state.unlockedPassportStamps.size}/8 Stamps • ${state.solvedPuzzles.size}/6 Puzzles",
                    style = MaterialTheme.typography.labelSmall,
                    color = CreamMutedText
                )
                Text(
                    text = "Faraday Falls Valley",
                    style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                    color = ChampagneText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenPassport,
                    modifier = Modifier.size(48.dp).testTag("world_passport_button")
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = "Open Explorer's Stamp Passport", tint = BrassLight, modifier = Modifier.size(21.dp))
                }
                IconButton(
                    onClick = onOpenJournal,
                    modifier = Modifier.size(48.dp).testTag("world_journal_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = stringResource(R.string.cd_journal), tint = BrassLight, modifier = Modifier.size(21.dp))
                }
                IconButton(
                    onClick = onToggleOrientation,
                    modifier = Modifier.size(48.dp).testTag("world_orientation_button")
                ) {
                    Icon(Icons.Rounded.ScreenRotation, contentDescription = "Toggle orientation", tint = BrassLight, modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = onReturnToTitle,
                    modifier = Modifier.size(48.dp).testTag("world_home_button")
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = "Return to title", tint = BrassLight, modifier = Modifier.size(21.dp))
                }
            }
        }
    }
}
