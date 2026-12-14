package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.FaradayStoryData
import com.example.model.GameUiState
import com.example.model.ItemId
import com.example.model.PuzzleType
import com.example.ui.theme.FestivePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PuzzleDialogHost(
    puzzleType: PuzzleType,
    state: GameUiState,
    onDismiss: () -> Unit,
    onTapSmartHouseControl: (Int) -> Unit,
    onResetSmartHouse: () -> Unit,
    onCycleOvenDial: (Int, Int) -> Unit,
    onSubmitOvenDial: () -> Unit,
    onTapTrainBell: (Int) -> Unit,
    onResetTrainChimes: () -> Unit,
    onFlipBedrockSwitch: (Int) -> Unit,
    onResetBedrock: () -> Unit,
    onRotateRing: (Int) -> Unit,
    onResetRings: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            val responsiveMaxHeight = (maxHeight - 8.dp).coerceAtLeast(220.dp)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .heightIn(max = responsiveMaxHeight)
                    .testTag("puzzle_modal_card"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                border = BorderStroke(2.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {
                val (title, subtitle) = when (puzzleType) {
                    PuzzleType.MUDROOM_SYSTEM -> "The Mudless Mudroom" to "Organize the coats, cubbies, and boots directly on the mudroom scene!"
                    PuzzleType.SMART_HOUSE_PANEL -> "The Benevolent Overlord Panel" to "Activate the 4 safe controls in the Lab Notebook order—skip the mystery brass lever!"
                    PuzzleType.OVEN_DIAL_LOCK -> "Tilly's Opinionated Oven" to "Set all 4 brass dials to match Tilly's Quantum Menu order"
                    PuzzleType.TRAIN_CHIMES -> "Gravy Train Track Chimes" to "Ring the 4 regional bells in Sylvie's route schedule order"
                    PuzzleType.BEDROCK_SWITCHBOARD -> "Battery Bedrock Panel" to "Balance the 4 smart-house switches until all 6 bulbs glow steady!"
                    PuzzleType.RESONANT_RINGS -> "Resonant Starlight Rings" to "Align all 3 festive rings with the North Star as Fluff purrs!"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("puzzle_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (puzzleType) {
                    PuzzleType.MUDROOM_SYSTEM -> Unit
                    PuzzleType.SMART_HOUSE_PANEL -> SmartHousePanelPuzzleContent(
                        enteredSequence = state.smartHouseState.enteredSequence,
                        ladderTriggered = state.smartHouseState.ladderTriggered,
                        feedback = state.smartHouseState.feedbackMessage,
                        hasManualClue = ItemId.SMART_HOUSE_MANUAL in state.inventory,
                        onTapControl = onTapSmartHouseControl,
                        onReset = onResetSmartHouse
                    )

                    PuzzleType.OVEN_DIAL_LOCK -> OvenDialPuzzleContent(
                        dials = state.ovenDialState.dials,
                        errorCount = state.ovenDialState.errorShakeCount,
                        hasMenuClue = ItemId.LAB_NOTEBOOK in state.inventory,
                        onCycleDial = onCycleOvenDial,
                        onSubmit = onSubmitOvenDial
                    )

                    PuzzleType.TRAIN_CHIMES -> TrainChimesPuzzleContent(
                        enteredSequence = state.trainChimeState.enteredSequence,
                        lastTappedBell = state.trainChimeState.lastTappedBell,
                        feedback = state.trainChimeState.feedbackMessage,
                        hasScheduleClue = ItemId.TRAIN_SCHEDULE in state.inventory,
                        onTapBell = onTapTrainBell,
                        onReset = onResetTrainChimes
                    )

                    PuzzleType.BEDROCK_SWITCHBOARD -> BedrockSwitchboardContent(
                        bulbsOn = state.bedrockCircuitState.bulbsOn,
                        movesCount = state.bedrockCircuitState.movesCount,
                        onFlipSwitch = onFlipBedrockSwitch,
                        onReset = onResetBedrock
                    )

                    PuzzleType.RESONANT_RINGS -> ResonantRingsPuzzleContent(
                        outerStep = state.resonantRingsState.outerStep,
                        middleStep = state.resonantRingsState.middleStep,
                        innerStep = state.resonantRingsState.innerStep,
                        onRotateRing = onRotateRing,
                        onReset = onResetRings
                    )
                }
                }
            }
        }
    }
}

@Composable
private fun SmartHousePanelPuzzleContent(
    enteredSequence: List<Int>,
    ladderTriggered: Boolean,
    feedback: String,
    hasManualClue: Boolean,
    onTapControl: (Int) -> Unit,
    onReset: () -> Unit
) {
    val controls = FaradayStoryData.smartHouseControls
    val buttonColors = listOf(
        FestivePalette.FrostBlueBell,
        FestivePalette.RubyBell,
        FestivePalette.PineBell,
        FestivePalette.GoldBell
    )

    if (hasManualClue) {
        ClueReminderBanner(
            title = "Tattered Lab Notebook",
            text = "1. Mudroom Wash  •  2. Instant Hearth  •  3. Stealth TV  •  4. Rotating Pantry"
        )
    } else {
        ClueReminderBanner(
            title = "Tip",
            text = "Need the safe switch order? Check the glowing Mudless Mudroom panel on the far left for the realtor's Tattered Lab Notebook!"
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (slot in 0 until 4) {
            val idx = enteredSequence.getOrNull(slot)
            val color = if (idx != null) buttonColors[idx] else MaterialTheme.colorScheme.outlineVariant
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (idx != null) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.5.dp, color),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        text = if (idx != null) controls[idx].first.substringBefore(" ") else "${slot + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (idx != null) color else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        controls.take(4).chunked(2).forEachIndexed { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEachIndexed { colIdx, (label, desc) ->
                    val controlIdx = rowIdx * 2 + colIdx
                    val accent = buttonColors[controlIdx]
                    Button(
                        onClick = { onTapControl(controlIdx) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 58.dp)
                            .testTag("smart_house_control_$controlIdx"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Cheeky Chapter 1 decoy: the infamous unlabeled brass hallway switch!
        OutlinedButton(
            onClick = { onTapControl(4) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("smart_house_control_4"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, FestivePalette.GoldBell)
        ) {
            Text(
                text = "Unlabeled Brass Switch (Mystery Hallway Lever)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Text(
        text = feedback,
        style = MaterialTheme.typography.bodySmall,
        color = if (ladderTriggered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedButton(
        onClick = onReset,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("smart_house_reset_button"),
        shape = RoundedCornerShape(14.dp)
    ) {
        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text(text = stringResource(R.string.action_reset_puzzle))
    }
}

@Composable
private fun OvenDialPuzzleContent(
    dials: List<Int>,
    errorCount: Int,
    hasMenuClue: Boolean,
    onCycleDial: (Int, Int) -> Unit,
    onSubmit: () -> Unit
) {
    val symbols = FaradayStoryData.ovenDialSymbols

    if (hasMenuClue) {
        ClueReminderBanner(
            title = "Quantum Menu & Lab Note",
            text = "1. Snowflake  •  2. Candy Cane  •  3. Cinnamon  •  4. Golden Star"
        )
    } else {
        ClueReminderBanner(
            title = "Tip",
            text = "Haven't found the order yet? Close this panel and inspect Tilly's giant Quantum Chalkboard Menu behind the counter!"
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        dials.forEachIndexed { dialIndex, symbolIdx ->
            val (symName, _) = symbols[symbolIdx]
            val (icon, tint) = ovenSymbolStyle(symbolIdx)

            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "#${dialIndex + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    IconButton(
                        onClick = { onCycleDial(dialIndex, -1) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("oven_dial_${dialIndex}_up")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Previous symbol for dial ${dialIndex + 1}",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = symName,
                            tint = tint,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = symName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        minLines = 2
                    )

                    IconButton(
                        onClick = { onCycleDial(dialIndex, 1) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("oven_dial_${dialIndex}_down")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Next symbol for dial ${dialIndex + 1}",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (errorCount > 0) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Whir-CLICK! The opinionated oven vetoed that combination—double-check Tilly's 4-symbol order!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Button(
        onClick = onSubmit,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("oven_dial_unlock_button"),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Icon(imageVector = Icons.Rounded.LockOpen, contentDescription = null)
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = stringResource(R.string.action_unlock),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

private fun ovenSymbolStyle(index: Int): Pair<ImageVector, Color> = when (index) {
    0 -> Icons.Rounded.AcUnit to FestivePalette.FrostBlueBell
    1 -> Icons.Rounded.Celebration to FestivePalette.RubyBell
    2 -> Icons.Rounded.Cookie to Color(0xFF9C5221)
    3 -> Icons.Rounded.Star to FestivePalette.GoldBell
    4 -> Icons.Rounded.NotificationsActive to FestivePalette.BerryRibbon
    else -> Icons.Rounded.Park to FestivePalette.PineBell
}

@Composable
private fun TrainChimesPuzzleContent(
    enteredSequence: List<Int>,
    lastTappedBell: Int?,
    feedback: String,
    hasScheduleClue: Boolean,
    onTapBell: (Int) -> Unit,
    onReset: () -> Unit
) {
    val bellColors = listOf(
        FestivePalette.RubyBell,
        FestivePalette.PineBell,
        FestivePalette.GoldBell,
        FestivePalette.FrostBlueBell,
        FestivePalette.SilverBell
    )
    val bellNames = FaradayStoryData.trainBellNames

    if (hasScheduleClue) {
        ClueReminderBanner(
            title = "Sylvie's Route Schedule",
            text = "1st: Tuscan  •  2nd: Dessert  •  3rd: Irish  •  4th: Frost"
        )
    } else {
        ClueReminderBanner(
            title = "Tip",
            text = "Check the miniature Tuscan Piazza & Leaning Tower diorama in the center to find Sylvie's 4-bell Route Schedule!"
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
    ) {
        for (slot in 0 until 4) {
            val bellIdx = enteredSequence.getOrNull(slot)
            val color = if (bellIdx != null) bellColors[bellIdx] else MaterialTheme.colorScheme.outlineVariant
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (bellIdx != null) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.5.dp, color),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (bellIdx != null) bellNames[bellIdx].take(5) else "${slot + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (bellIdx != null) color else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.tertiary)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        bellNames.forEachIndexed { idx, name ->
            val bellColor = bellColors[idx]
            val isLast = lastTappedBell == idx
            val scale by animateFloatAsState(
                targetValue = if (isLast) 1.07f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "bell_scale_$idx"
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .scale(scale)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onTapBell(idx) }
                    .testTag("train_bell_$idx"),
                shape = RoundedCornerShape(16.dp),
                color = bellColor.copy(alpha = 0.14f),
                border = BorderStroke(2.dp, bellColor)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(bellColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Ring $name bell",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = feedback,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedButton(
        onClick = onReset,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("chime_reset_button"),
        shape = RoundedCornerShape(14.dp)
    ) {
        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text(text = stringResource(R.string.action_reset_puzzle))
    }
}

@Composable
private fun BedrockSwitchboardContent(
    bulbsOn: List<Boolean>,
    movesCount: Int,
    onFlipSwitch: (Int) -> Unit,
    onReset: () -> Unit
) {
    val bulbColors = listOf(
        FestivePalette.RubyBell,
        FestivePalette.GoldBell,
        FestivePalette.PineBell,
        FestivePalette.FrostBlueBell,
        FestivePalette.BerryRibbon,
        FestivePalette.WarmLanternGlow
    )
    val litCount = bulbsOn.count { it }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "$litCount of 6 Smart-House Circuits Steady  •  Flips: $movesCount",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            for (row in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0..2) {
                        val idx = row * 3 + col
                        val isOn = bulbsOn[idx]
                        val bulbColor = bulbColors[idx]
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isOn) {
                                            Brush.radialGradient(listOf(Color.White, bulbColor))
                                        } else {
                                            Brush.radialGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.surface,
                                                    MaterialTheme.colorScheme.outlineVariant
                                                )
                                            )
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = "Bulb ${idx + 1} ${if (isOn) "lit" else "unlit"}",
                                    tint = if (isOn) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Node ${idx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text(
        text = "No ceiling ladders here! Each smart-house switch toggles its wired nodes:",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(8.dp))

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FaradayStoryData.bedrockSwitches.chunked(2).forEachIndexed { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEachIndexed { colIdx, (label, targets) ->
                    val switchIdx = rowIdx * 2 + colIdx
                    val targetText = targets.joinToString(", ") { "#${it + 1}" }
                    Button(
                        onClick = { onFlipSwitch(switchIdx) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 58.dp)
                            .testTag("bedrock_switch_$switchIdx"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (switchIdx % 2 == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "Nodes $targetText",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedButton(
        onClick = onReset,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("circuit_reset_button"),
        shape = RoundedCornerShape(14.dp)
    ) {
        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text(text = stringResource(R.string.action_reset_puzzle))
    }
}

@Composable
private fun ResonantRingsPuzzleContent(
    outerStep: Int,
    middleStep: Int,
    innerStep: Int,
    onRotateRing: (Int) -> Unit,
    onReset: () -> Unit
) {
    val outerAngle by animateFloatAsState(
        targetValue = outerStep * 60f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "outer_ring_angle"
    )
    val middleAngle by animateFloatAsState(
        targetValue = middleStep * 60f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "middle_ring_angle"
    )
    val innerAngle by animateFloatAsState(
        targetValue = innerStep * 60f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "inner_ring_angle"
    )

    ClueReminderBanner(
        title = "Fluff's Resonant Alignment",
        text = "Turn each ring until all 3 jewels meet the North Star at 12 o'clock! Note: the Middle Ring also nudges the Inner Ring."
    )

    Spacer(modifier = Modifier.height(12.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(210.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.minDimension * 0.43f
            val midR = size.minDimension * 0.30f
            val innerR = size.minDimension * 0.17f

            drawLine(
                color = FestivePalette.WarmLanternGlow.copy(alpha = 0.65f),
                start = Offset(center.x, 8f),
                end = center,
                strokeWidth = 6f
            )
            drawCircle(
                color = FestivePalette.GoldBell,
                radius = 12f,
                center = Offset(center.x, 10f)
            )
            drawCircle(
                color = Color.White,
                radius = 5f,
                center = Offset(center.x, 10f)
            )

            drawCircle(
                color = FestivePalette.PineBell.copy(alpha = 0.22f),
                radius = outerR,
                center = center,
                style = Stroke(width = 22f)
            )
            drawCircle(
                color = FestivePalette.PineBell,
                radius = outerR,
                center = center,
                style = Stroke(width = 5f)
            )

            drawCircle(
                color = FestivePalette.GoldBell.copy(alpha = 0.22f),
                radius = midR,
                center = center,
                style = Stroke(width = 20f)
            )
            drawCircle(
                color = FestivePalette.GoldBell,
                radius = midR,
                center = center,
                style = Stroke(width = 5f)
            )

            drawCircle(
                color = FestivePalette.FrostBlueBell.copy(alpha = 0.22f),
                radius = innerR,
                center = center,
                style = Stroke(width = 18f)
            )
            drawCircle(
                color = FestivePalette.FrostBlueBell,
                radius = innerR,
                center = center,
                style = Stroke(width = 5f)
            )

            val rings = listOf(
                Triple(outerR, outerAngle, outerStep == 0),
                Triple(midR, middleAngle, middleStep == 0),
                Triple(innerR, innerAngle, innerStep == 0)
            )
            rings.forEach { (radius, angleDeg, isAligned) ->
                val rad = ((angleDeg - 90f) * PI / 180.0)
                val pos = Offset(
                    x = center.x + (radius * cos(rad)).toFloat(),
                    y = center.y + (radius * sin(rad)).toFloat()
                )
                drawCircle(
                    color = if (isAligned) FestivePalette.WarmLanternGlow else FestivePalette.RubyBell,
                    radius = 13f,
                    center = pos
                )
                drawCircle(
                    color = Color.White,
                    radius = 5.5f,
                    center = pos
                )
            }

            drawCircle(
                color = FestivePalette.FrostBlueBell.copy(alpha = 0.35f),
                radius = 16f,
                center = center
            )
            drawCircle(
                color = FestivePalette.FrostBlueBell,
                radius = 9f,
                center = center
            )
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val buttons = listOf(
            Triple(0, "Outer", FestivePalette.PineBell),
            Triple(1, "Middle", FestivePalette.GoldBell),
            Triple(2, "Inner", FestivePalette.FrostBlueBell)
        )
        buttons.forEach { (ringIdx, name, color) ->
            Button(
                onClick = { onRotateRing(ringIdx) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 54.dp)
                    .testTag("rotate_ring_$ringIdx"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = color)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedButton(
        onClick = onReset,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("rings_reset_button"),
        shape = RoundedCornerShape(14.dp)
    ) {
        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text(text = stringResource(R.string.action_reset_puzzle))
    }
}

@Composable
private fun ClueReminderBanner(
    title: String,
    text: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}
