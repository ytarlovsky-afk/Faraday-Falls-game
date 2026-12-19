package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FaradayStoryData
import com.example.model.GameUiState
import com.example.model.ItemId
import com.example.model.MudroomItemId
import com.example.model.RoomId
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassLight
import com.example.ui.theme.BrassMid
import com.example.ui.theme.ChampagneText
import com.example.ui.theme.CreamMutedText
import com.example.ui.theme.EvergreenPine
import com.example.ui.theme.FestivePalette
import com.example.ui.theme.OrbDeep
import com.example.ui.theme.OrbLight
import com.example.ui.theme.OrbMid
import com.example.ui.theme.ParchmentEdge
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentMid
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.SlateMid
import com.example.ui.theme.SlateSlotFill
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodGrainLine
import com.example.ui.theme.WoodHighlight
import com.example.ui.theme.WoodMid
import com.example.ui.theme.WoodVoid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

sealed interface DragPayload {
    data class MudroomGear(val itemId: MudroomItemId) : DragPayload
    data class InventoryGear(val itemId: ItemId) : DragPayload
}

data class ActiveDrag(
    val payload: DragPayload,
    val rootPosition: Offset
)

/**
 * Adaptive dark-walnut Domini cabinet:
 * - Portrait screens: full-bleed mobile layout (zero plain white space).
 * - Landscape screens: expansive widescreen layout utilizing the full display.
 */
@Composable
fun DominiAdaptiveCabinet(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(isLandscape: Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(WoodDark, WoodVoid)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        val isLandscape = maxWidth > maxHeight
        val isUltraWide = maxWidth > maxHeight * 2.15f
        val containerModifier = if (isUltraWide) {
            Modifier
                .fillMaxHeight()
                .aspectRatio(16f / 9f, matchHeightConstraintsFirst = true)
                .border(2.dp, BrassDark)
        } else {
            Modifier.fillMaxSize()
        }

        Box(
            modifier = containerModifier.background(
                Brush.verticalGradient(listOf(WoodMid, WoodDark, WoodVoid))
            )
        ) {
            content(isLandscape)
        }
    }
}

/**
 * Centered portrait cabinet used on Title & Finale screens so text stays comfortably readable
 * on both phones and desktop viewports with zero plain white space.
 */
@Composable
fun DominiPortraitShell(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(WoodDark, WoodVoid)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        val isLandscape = maxWidth > maxHeight
        val cabinetModifier = if (isLandscape) {
            Modifier.fillMaxSize()
        } else {
            Modifier.fillMaxSize()
        }

        Box(
            modifier = cabinetModifier.background(
                Brush.verticalGradient(listOf(WoodMid, WoodDark, WoodVoid))
            ),
            content = content
        )
    }
}

/**
 * Compact ornate deep walnut wood header banner with carved brass scrollwork, warm amber fairy lights,
 * chapter/room title, gilded Map & Journal icons, one-tap Rotate/Landscape toggle, and Debug button.
 */
@Composable
fun DominiOrnateWoodHeader(
    state: GameUiState,
    compactLandscape: Boolean = false,
    onOpenWorld: () -> Unit = {},
    onOpenMap: () -> Unit,
    onOpenJournal: () -> Unit,
    onOpenPassport: () -> Unit = {},
    onToggleOrientation: () -> Unit,
    onToggleDebugHotspots: () -> Unit
) {
    val room = state.currentRoom
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WoodDark, WoodMid, WoodDark)
                )
            )
            .statusBarsPadding()
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            for (i in 1..5) {
                val y = h * (i / 6f)
                drawLine(
                    color = WoodGrainLine.copy(alpha = 0.25f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.4f
                )
            }

            if (!compactLandscape) {
                val crestY = 10.dp.toPx()
                val archPath = Path().apply {
                    moveTo(0f, crestY + 6.dp.toPx())
                    quadraticTo(w * 0.25f, 2.dp.toPx(), w * 0.5f, crestY + 3.dp.toPx())
                    quadraticTo(w * 0.75f, 2.dp.toPx(), w, crestY + 6.dp.toPx())
                }
                drawPath(archPath, color = BrassMid.copy(alpha = 0.85f), style = Stroke(width = 1.8.dp.toPx()))

                val cx = w * 0.5f
                val cy = 8.dp.toPx()
                val dSize = 5.5.dp.toPx()
                val diamond = Path().apply {
                    moveTo(cx, cy - dSize)
                    lineTo(cx + dSize * 0.75f, cy)
                    lineTo(cx, cy + dSize)
                    lineTo(cx - dSize * 0.75f, cy)
                    close()
                }
                drawPath(diamond, color = BrassLight)

                val wireY = 15.dp.toPx()
                val wirePath = Path().apply {
                    moveTo(0f, wireY)
                    quadraticTo(w * 0.25f, wireY + 7.dp.toPx(), w * 0.5f, wireY + 2.dp.toPx())
                    quadraticTo(w * 0.75f, wireY + 7.dp.toPx(), w, wireY)
                }
                drawPath(wirePath, color = WoodGrainLine.copy(alpha = 0.82f), style = Stroke(width = 1.3.dp.toPx()))

                val bulbCount = 9
                for (b in 0 until bulbCount) {
                    val t = (b + 0.5f) / bulbCount
                    val bx = w * t
                    val sag = sin(t * 2.0 * PI).toFloat()
                    val by = wireY + 4.dp.toPx() + kotlin.math.abs(sag) * 3.dp.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFE599).copy(alpha = 0.82f), Color.Transparent),
                            center = Offset(bx, by),
                            radius = 8.dp.toPx()
                        ),
                        radius = 8.dp.toPx(),
                        center = Offset(bx, by)
                    )
                    drawCircle(color = Color(0xFFFFF4CC), radius = 2.2.dp.toPx(), center = Offset(bx, by))
                }
            }

            drawLine(
                brush = Brush.horizontalGradient(listOf(BrassDark, BrassLight, BrassMid, BrassLight, BrassDark)),
                start = Offset(0f, h - 1.5.dp.toPx()),
                end = Offset(w, h - 1.5.dp.toPx()),
                strokeWidth = 2.2.dp.toPx()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = if (compactLandscape) 4.dp else 18.dp,
                    bottom = if (compactLandscape) 5.dp else 6.dp,
                    start = 12.dp,
                    end = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.room_progress, room.number, FaradayStoryData.rooms.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = CreamMutedText
                )
                Text(
                    text = state.activeSceneTitle,
                    style = if (compactLandscape) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                    color = ChampagneText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                IconButton(
                    onClick = onOpenWorld,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("hud_world_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = stringResource(R.string.cd_world),
                        tint = FestivePalette.WarmLanternGlow,
                        modifier = Modifier.size(21.dp)
                    )
                }
                IconButton(
                    onClick = onOpenMap,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("hud_map_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = stringResource(R.string.cd_map),
                        tint = BrassLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onOpenJournal,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("hud_journal_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = stringResource(R.string.cd_journal),
                        tint = BrassLight,
                        modifier = Modifier.size(21.dp)
                    )
                }
                IconButton(
                    onClick = onOpenPassport,
                    modifier = Modifier.testTag("hud_passport_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Open Explorer's Stamp Passport",
                        tint = BrassLight,
                        modifier = Modifier.size(21.dp)
                    )
                }
                IconButton(
                    onClick = onToggleOrientation,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("toggle_orientation_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ScreenRotation,
                        contentDescription = if (compactLandscape) "Switch to Portrait" else "Switch to Landscape",
                        tint = BrassLight,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (state.debugHotspots) Color(0xFF1A5A63) else Color(0xFF533A22),
                    border = BorderStroke(
                        width = 1.4.dp,
                        color = if (state.debugHotspots) Color(0xFF4DD0E1) else BrassMid
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleDebugHotspots)
                        .testTag("debug_hotspots_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Toggle Debug Hotspots",
                            tint = if (state.debugHotspots) Color(0xFF80DEEA) else BrassLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Debug",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (state.debugHotspots) Color(0xFFE0F7FA) else ChampagneText
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact antique parchment narrative frame seamlessly integrated below the scene in Portrait
 * or in the top of the right rail in Landscape.
 */
@Composable
fun DominiParchmentNarrativeFrame(
    state: GameUiState,
    onAdvanceNextRoom: () -> Unit,
    compactPortrait: Boolean = true,
    modifier: Modifier = Modifier
) {
    val room = state.currentRoom
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(WoodMid, WoodDark, WoodMid))
            )
            .padding(
                horizontal = if (compactPortrait) 10.dp else 8.dp,
                vertical = if (compactPortrait) 6.dp else 8.dp
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (compactPortrait) {
                        Modifier.heightIn(min = 66.dp, max = if (state.isCurrentRoomSolved) 142.dp else 104.dp)
                    } else {
                        Modifier.fillMaxHeight()
                    }
                )
                .clip(RoundedCornerShape(10.dp))
                .background(SlateMid)
                .border(1.5.dp, BrassMid, RoundedCornerShape(10.dp))
                .padding(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (!compactPortrait) Modifier.fillMaxHeight() else Modifier)
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(ParchmentLight, ParchmentMid, ParchmentEdge)
                        )
                    )
                    .border(1.2.dp, BrassDark.copy(alpha = 0.72f), RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCornerFiligree(color = BrassDark.copy(alpha = 0.40f))
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = if (compactPortrait) 14.dp else 10.dp,
                            vertical = if (compactPortrait) 8.dp else 10.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (state.fluffRescued) {
                        Surface(
                            shape = CircleShape,
                            color = SlateDeep.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, BrassMid)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                FluffAvatarCanvas(isGlowing = true, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "Fluff: ${state.fluffMood}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = ChampagneText
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Text(
                        text = state.storyBannerText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = if (compactPortrait) 13.5.sp else 13.sp,
                            lineHeight = 18.sp
                        ),
                        color = ParchmentInk,
                        textAlign = TextAlign.Center
                    )

                    AnimatedVisibility(
                        visible = state.isCurrentRoomSolved,
                        enter = fadeIn() + slideInVertically { it / 2 }
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = onAdvanceNextRoom,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .testTag("advance_next_room_button"),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EvergreenPine,
                                    contentColor = ChampagneText
                                ),
                                border = BorderStroke(1.4.dp, BrassLight)
                            ) {
                                Text(
                                    text = room.exitLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact dark slate & walnut bottom HUD bar for Portrait mode with drag-and-drop tray items!
 */
@Composable
fun DominiSlateBottomHud(
    state: GameUiState,
    onItemTapped: (ItemId) -> Unit,
    onSelectMudroomItem: (MudroomItemId) -> Unit,
    onStartDrag: (DragPayload, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onEndDrag: () -> Unit,
    onOpenMap: () -> Unit,
    onCheckFluff: () -> Unit,
    modifier: Modifier = Modifier
) {
    val promptText = rememberPromptText(state)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(WoodHighlight, WoodDark, WoodVoid))
            )
            .navigationBarsPadding()
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawLine(
                brush = Brush.horizontalGradient(listOf(BrassDark, BrassLight, BrassMid, BrassLight, BrassDark)),
                start = Offset(0f, 1.dp.toPx()),
                end = Offset(size.width, 1.dp.toPx()),
                strokeWidth = 2.dp.toPx()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(SlateMid, SlateDeep)))
                .border(1.4.dp, BrassMid.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCornerFiligree(color = BrassMid.copy(alpha = 0.30f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DominiCompassMedallion(
                        onClick = onOpenMap,
                        modifier = Modifier.size(50.dp)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        DominiItemOrTaskSlotsRow(
                            state = state,
                            slotSizeDp = 54,
                            onItemTapped = onItemTapped,
                            onSelectMudroomItem = onSelectMudroomItem,
                            onStartDrag = onStartDrag,
                            onDragMove = onDragMove,
                            onEndDrag = onEndDrag
                        )
                    }

                    DominiSapphireHintOrb(
                        onClick = onCheckFluff,
                        modifier = Modifier
                            .size(58.dp)
                            .testTag("hud_fluff_hint_button")
                    )
                }

                Text(
                    text = promptText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = CreamMutedText,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

/**
 * Sleek dedicated right-side HUD panel for Landscape mode with drag-and-drop tray items!
 */
@Composable
fun DominiLandscapeSideHud(
    state: GameUiState,
    onItemTapped: (ItemId) -> Unit,
    onSelectMudroomItem: (MudroomItemId) -> Unit,
    onStartDrag: (DragPayload, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onEndDrag: () -> Unit,
    onOpenMap: () -> Unit,
    onCheckFluff: () -> Unit,
    onAdvanceNextRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val promptText = rememberPromptText(state)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(Brush.verticalGradient(listOf(WoodMid, WoodDark, WoodVoid)))
            .border(1.5.dp, BrassDark)
            .statusBarsPadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        DominiParchmentNarrativeFrame(
            state = state,
            onAdvanceNextRoom = onAdvanceNextRoom,
            compactPortrait = false,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(SlateMid, SlateDeep)))
                .border(1.4.dp, BrassMid.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DominiItemOrTaskSlotsRow(
                    state = state,
                    slotSizeDp = 50,
                    onItemTapped = onItemTapped,
                    onSelectMudroomItem = onSelectMudroomItem,
                    onStartDrag = onStartDrag,
                    onDragMove = onDragMove,
                    onEndDrag = onEndDrag
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DominiCompassMedallion(
                        onClick = onOpenMap,
                        modifier = Modifier.size(48.dp)
                    )
                    DominiSapphireHintOrb(
                        onClick = onCheckFluff,
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("hud_fluff_hint_button")
                    )
                }

                Text(
                    text = promptText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CreamMutedText,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun rememberPromptText(state: GameUiState): String {
    val selectedName = state.selectedItemId?.let { FaradayStoryData.items[it]?.shortName }
    if (selectedName != null) {
        return "Drag or tap matching spot to use $selectedName"
    }
    if (state.isShowingBuildingExterior) {
        return "Tap the glowing front door to step inside ${state.currentRoom.title}!"
    }
    return when (state.currentRoomId) {
        RoomId.EXTERIOR -> "Drag to pan or pinch to zoom • Tap the front porch"
        RoomId.PORCH -> "Tap the open doorway to enter the mudroom"
        RoomId.MUDROOM -> {
            val mud = state.mudroomState
            val activeItem = mud.selectedItem ?: mud.trayItems.firstOrNull()
            when {
                mud.systemActivated -> "Lights on! Tap the glowing hallway door on the right"
                mud.allTasksComplete -> "All 6 organized! Press HOUSE LIGHTS / SYSTEM START"
                activeItem != null -> "Drag ${activeItem.shortName} onto ${activeItem.targetZone.label} (or tap zone)"
                else -> "Find 6 items (${mud.placedItems.size}/6 done) • Coats ${mud.coatsCount}/2 • Cubbies ${mud.accessoriesCount}/2 • Boots ${mud.bootsCount}/2"
            }
        }
        RoomId.SMART_HOUSE -> "Switch between Great Room, Kitchen & Pantry, or Fireplace Lounge — tap to explore!"
        RoomId.MASTER_SUITE -> "Explore the forest-canopy bed, heated slate floor, stone hearth, or copper soaking tub!"
        RoomId.KIDS_WING -> "Switch between Aurora Lab, Starry Nest, and Ocean Bath — tap details to explore!"
        RoomId.APOTHECARY -> "Inspect the glowing mineral shelf or mix Tom's two-rock salve!"
        RoomId.CLOCKWORK_MERCANTILE -> "Press Jasper's brass gear console to spin the rotating carousel shelves!"
        RoomId.LITTLE_SPROUTS_DEPOT -> "Explore the Sensory Garden, Music Wall, Mountain Train Table, and Nap Loft!"
        RoomId.FARADAY_ACADEMY -> "Explore Faraday Academy's Main Hall, Moon Lab dome, radio dish, and wildflower courtyard!"
        RoomId.SLEDDING_HILL -> "Check out the vintage runner sled, porch snowman, and snowy valley view!"
        else -> "Drag items onto spots or tap details to explore"
    }
}

@Composable
private fun DominiItemOrTaskSlotsRow(
    state: GameUiState,
    slotSizeDp: Int,
    onItemTapped: (ItemId) -> Unit,
    onSelectMudroomItem: (MudroomItemId) -> Unit,
    onStartDrag: (DragPayload, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onEndDrag: () -> Unit
) {
    if (state.currentRoomId == RoomId.MUDROOM) {
        val mud = state.mudroomState
        val tray = mud.trayItems
        if (tray.isNotEmpty()) {
            // Draggable collected winter items ready to drag-and-drop onto Hooks, Cubbies, or Floor Tiles!
            LazyRow(
                contentPadding = PaddingValues(horizontal = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(tray, key = { it.name }) { itemId ->
                    val isSelected = mud.selectedItem == itemId
                    var tileTopLeft by remember(itemId) { mutableStateOf(Offset.Zero) }

                    Box(
                        modifier = Modifier
                            .size(width = (slotSizeDp + 6).dp, height = slotSizeDp.dp)
                            .onGloballyPositioned { tileTopLeft = it.positionInRoot() }
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0xFF395066) else SlateSlotFill)
                            .border(
                                width = if (isSelected) 2.2.dp else 1.5.dp,
                                color = if (isSelected) BrassLight else BrassMid,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectMudroomItem(itemId) }
                            .pointerInput(itemId) {
                                detectDragGestures(
                                    onDragStart = { startOffset ->
                                        onStartDrag(DragPayload.MudroomGear(itemId), tileTopLeft + startOffset)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        onDragMove(dragAmount)
                                    },
                                    onDragEnd = { onEndDrag() },
                                    onDragCancel = { onEndDrag() }
                                )
                            }
                            .testTag("mudroom_tray_item_${itemId.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 3.dp, vertical = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            MudroomItemSpriteImage(
                                itemId = itemId,
                                contentDescription = itemId.displayName,
                                modifier = Modifier.size((slotSizeDp - 14).dp)
                            )
                            Text(
                                text = itemId.shortName,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                                color = ChampagneText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        } else {
            // Iconic 3 dark-slate Mudroom Goal Slots with live 0/2 -> 2/2 counters!
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MudroomGoalProgressSlot(
                    previewItem = MudroomItemId.FALLEN_PARKA,
                    count = mud.coatsCount,
                    completed = mud.coatsHung,
                    label = "Coats",
                    sizeDp = slotSizeDp
                )
                MudroomGoalProgressSlot(
                    previewItem = MudroomItemId.KNIT_MITTENS,
                    count = mud.accessoriesCount,
                    completed = mud.accessoriesStored,
                    label = "Cubbies",
                    sizeDp = slotSizeDp
                )
                MudroomGoalProgressSlot(
                    previewItem = MudroomItemId.SNOW_BOOTS,
                    count = mud.bootsCount,
                    completed = mud.bootsLinedUp,
                    label = "Boots",
                    sizeDp = slotSizeDp
                )
            }
        }
    } else if (state.inventory.isEmpty()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .size(slotSizeDp.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SlateSlotFill)
                        .border(1.4.dp, BrassMid.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(14.dp)) {
                        drawCircle(
                            color = BrassDark.copy(alpha = 0.35f),
                            radius = size.minDimension * 0.25f
                        )
                    }
                }
            }
        }
    } else {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(state.inventory, key = { it.name }) { itemId ->
                val item = FaradayStoryData.items[itemId] ?: return@items
                val isSelected = state.selectedItemId == itemId
                val isClue = item.clueText != null
                var tileTopLeft by remember(itemId) { mutableStateOf(Offset.Zero) }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) Color(0xFF3A4E61) else SlateSlotFill,
                    border = BorderStroke(
                        width = if (isSelected) 2.2.dp else 1.4.dp,
                        color = if (isSelected) BrassLight else BrassMid
                    ),
                    modifier = Modifier
                        .size(width = (slotSizeDp + 8).dp, height = slotSizeDp.dp)
                        .onGloballyPositioned { tileTopLeft = it.positionInRoot() }
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onItemTapped(itemId) }
                        .then(
                            if (!isClue) {
                                Modifier.pointerInput(itemId) {
                                    detectDragGestures(
                                        onDragStart = { startOffset ->
                                            onStartDrag(DragPayload.InventoryGear(itemId), tileTopLeft + startOffset)
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            onDragMove(dragAmount)
                                        },
                                        onDragEnd = { onEndDrag() },
                                        onDragCancel = { onEndDrag() }
                                    )
                                }
                            } else Modifier
                        )
                        .testTag("satchel_item_${itemId.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 3.dp, vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        InventoryItemSpriteImage(
                            itemId = itemId,
                            contentDescription = stringResource(R.string.cd_item_icon, item.name),
                            modifier = Modifier.size((slotSizeDp - 16).dp)
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = item.shortName,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            color = ChampagneText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MudroomGoalProgressSlot(
    previewItem: MudroomItemId,
    count: Int,
    completed: Boolean,
    label: String,
    sizeDp: Int
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (completed) Color(0xFF1E3A2F) else SlateSlotFill)
            .border(
                width = if (completed) 2.dp else 1.4.dp,
                color = if (completed) Color(0xFF66BB6A) else BrassMid,
                shape = RoundedCornerShape(10.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        MudroomItemSpriteImage(
            itemId = previewItem,
            contentDescription = label,
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
        )

        if (completed) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "$label complete",
                tint = Color(0xFF81C784),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(14.dp)
            )
        } else {
            Surface(
                shape = CircleShape,
                color = WoodDark.copy(alpha = 0.88f),
                border = BorderStroke(0.8.dp, BrassMid),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
            ) {
                Text(
                    text = "$count/2",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                    color = ChampagneText,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun DominiCompassMedallion(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .background(Brush.radialGradient(listOf(WoodHighlight, WoodDark)))
            .border(1.8.dp, BrassMid, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
            val c = center
            val r = size.minDimension * 0.46f
            drawCircle(
                brush = Brush.radialGradient(listOf(ParchmentLight, ParchmentEdge), center = c, radius = r),
                radius = r,
                center = c
            )
            drawCircle(BrassDark, radius = r, center = c, style = Stroke(1.6.dp.toPx()))
            for (angle in listOf(0.0, 90.0, 180.0, 270.0)) {
                val rad = Math.toRadians(angle)
                val p1 = Offset(c.x + (r * 0.65f * cos(rad)).toFloat(), c.y + (r * 0.65f * sin(rad)).toFloat())
                val p2 = Offset(c.x + (r * 0.90f * cos(rad)).toFloat(), c.y + (r * 0.90f * sin(rad)).toFloat())
                drawLine(WoodDark, p1, p2, strokeWidth = 1.3.dp.toPx())
            }
            val needleNorth = Path().apply {
                moveTo(c.x + r * 0.55f, c.y - r * 0.55f)
                lineTo(c.x + r * 0.14f, c.y + r * 0.14f)
                lineTo(c.x - r * 0.14f, c.y - r * 0.14f)
                close()
            }
            drawPath(needleNorth, color = Color(0xFFB73A2B))
            val needleSouth = Path().apply {
                moveTo(c.x - r * 0.55f, c.y + r * 0.55f)
                lineTo(c.x + r * 0.14f, c.y + r * 0.14f)
                lineTo(c.x - r * 0.14f, c.y - r * 0.14f)
                close()
            }
            drawPath(needleSouth, color = SlateMid)
            drawCircle(BrassLight, radius = 2.4.dp.toPx(), center = c)
        }
    }
}

@Composable
private fun DominiSapphireHintOrb(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .background(Brush.radialGradient(colors = listOf(OrbLight, OrbMid, OrbDeep)))
            .border(
                width = 2.6.dp,
                brush = Brush.linearGradient(listOf(BrassLight, BrassMid, BrassDark, BrassLight)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawOval(
                color = Color.White.copy(alpha = 0.42f),
                topLeft = Offset(size.width * 0.20f, size.height * 0.11f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.60f, size.height * 0.26f)
            )
            drawCircle(
                color = BrassLight.copy(alpha = 0.65f),
                radius = size.minDimension * 0.42f,
                style = Stroke(width = 1.1.dp.toPx())
            )
        }
        Text(
            text = "Hint",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp
            ),
            color = Color(0xFFFFFBF0)
        )
    }
}

private fun DrawScope.drawCornerFiligree(color: Color) {
    val w = size.width
    val h = size.height
    val inset = 6.dp.toPx()
    val arm = 12.dp.toPx()
    val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)

    drawLine(color, Offset(inset, inset), Offset(inset + arm, inset), stroke.width)
    drawLine(color, Offset(inset, inset), Offset(inset, inset + arm), stroke.width)
    drawCircle(color, radius = 1.8.dp.toPx(), center = Offset(inset + 4.dp.toPx(), inset + 4.dp.toPx()))

    drawLine(color, Offset(w - inset, inset), Offset(w - inset - arm, inset), stroke.width)
    drawLine(color, Offset(w - inset, inset), Offset(w - inset, inset + arm), stroke.width)
    drawCircle(color, radius = 1.8.dp.toPx(), center = Offset(w - inset - 4.dp.toPx(), inset + 4.dp.toPx()))

    drawLine(color, Offset(inset, h - inset), Offset(inset + arm, h - inset), stroke.width)
    drawLine(color, Offset(inset, h - inset), Offset(inset, h - inset - arm), stroke.width)
    drawCircle(color, radius = 1.8.dp.toPx(), center = Offset(inset + 4.dp.toPx(), h - inset - 4.dp.toPx()))

    drawLine(color, Offset(w - inset, h - inset), Offset(w - inset - arm, h - inset), stroke.width)
    drawLine(color, Offset(w - inset, h - inset), Offset(w - inset, h - inset - arm), stroke.width)
    drawCircle(color, radius = 1.8.dp.toPx(), center = Offset(w - inset - 4.dp.toPx(), h - inset - 4.dp.toPx()))
}
