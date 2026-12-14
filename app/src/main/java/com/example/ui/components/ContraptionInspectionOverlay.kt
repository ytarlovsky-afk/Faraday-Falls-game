package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameUiState
import com.example.style.StyleConfig
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassLight
import com.example.ui.theme.BrassMid
import com.example.ui.theme.ChampagneText
import com.example.ui.theme.CreamMutedText
import com.example.ui.theme.DominiGlassPalette
import com.example.ui.theme.EvergreenPine
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodVoid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ContraptionInspectionDialog(
    state: GameUiState,
    onSetQuarkCharged: (Boolean) -> Unit,
    onSetGateOpen: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val spec = remember(
        state.currentRoomId,
        state.smartHouseState.activeView,
        state.kidsWingSubRoom,
        state.isQuarkCharged,
        state.isCurrentGateOpen
    ) {
        StyleConfig.assemblePrompt(
            roomId = state.currentRoomId,
            quarkCharged = state.isQuarkCharged,
            gateOpen = state.isCurrentGateOpen,
            smartHouseView = state.smartHouseState.activeView,
            kidsWingSubRoom = state.kidsWingSubRoom
        )
    }

    var showPromptDetails by remember { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "contraption_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "contraption_glow_pulse"
    )

    val borderAccent by animateColorAsState(
        targetValue = if (spec.isQuarkCharged) spec.paletteChip.frameAccent else BrassDark,
        animationSpec = tween(durationMillis = 320),
        label = "contraption_border_color"
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val maxDialogHeight = (maxHeight * 0.90f).coerceAtLeast(300.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DominiGlassPalette.ScrimDark)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = WoodDark,
            border = BorderStroke(1.8.dp, borderAccent),
            shadowElevation = 18.dp,
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .heightIn(max = maxDialogHeight)
                .pointerInput(Unit) { detectTapGestures { } }
                .testTag("contraption_inspection_dialog")
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DominiGlassPalette.GlassTop,
                                DominiGlassPalette.GlassBottom
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = spec.referenceAsset.contraptionTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DominiGlassPalette.GoldTitle
                        )
                        Text(
                            text = "${spec.referenceAsset.landmarkTitle} • Ref ${spec.referenceAsset.assetId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamMutedText
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("contraption_inspect_close_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Contraption Inspection",
                            tint = BrassLight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Palette & canonical reference chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StyleBadgeChip(
                            label = spec.paletteChip.id,
                            accent = spec.paletteChip.frameAccent,
                            modifier = Modifier.testTag("inspect_palette_badge")
                        )
                        StyleBadgeChip(
                            label = if (spec.isQuarkCharged) "QUARK_CHARGED" else "QUARK_LOW_POWER",
                            accent = if (spec.isQuarkCharged) Color(0xFF42E8FF) else Color(0xFFD48B4B)
                        )
                        StyleBadgeChip(
                            label = if (spec.isGateOpen) "GATE_OPEN" else "GATE_SEALED",
                            accent = if (spec.isGateOpen) Color(0xFF69F0AE) else BrassMid
                        )
                    }

                    // Zoomed-in close-up contraption viewport anchored to the canonical uploaded asset
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(WoodVoid)
                            .clipToBounds()
                            .testTag("contraption_closeup_viewport")
                    ) {
                        val ref = spec.referenceAsset
                        Image(
                            painter = painterResource(id = ref.drawableRes),
                            contentDescription = "Zoomed-in view of ${ref.contraptionTitle}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val zoom = 2.05f
                                    scaleX = zoom
                                    scaleY = zoom
                                    val maxShiftX = (size.width * (zoom - 1f)) / 2f
                                    val maxShiftY = (size.height * (zoom - 1f)) / 2f
                                    translationX = ((0.5f - ref.focusNormX) * size.width * zoom)
                                        .coerceIn(-maxShiftX, maxShiftX)
                                    translationY = ((0.5f - ref.focusNormY) * size.height * zoom)
                                        .coerceIn(-maxShiftY, maxShiftY)
                                }
                        )

                        // Quark energy & brass gear-lock procedural overlay
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width * 0.5f
                            val cy = size.height * 0.5f
                            val minDim = size.minDimension

                            if (spec.isQuarkCharged) {
                                val glowAlpha = 0.24f + pulse * 0.14f
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF42E8FF).copy(alpha = glowAlpha),
                                            spec.paletteChip.primaryGlow.copy(alpha = glowAlpha * 0.65f),
                                            Color.Transparent
                                        ),
                                        center = Offset(cx, cy),
                                        radius = minDim * 0.62f
                                    ),
                                    radius = minDim * 0.62f,
                                    center = Offset(cx, cy)
                                )
                            } else {
                                // Deepened shadows and faint embers for QUARK_LOW_POWER
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0x33160D08),
                                            Color(0xB3090503)
                                        ),
                                        center = Offset(cx, cy),
                                        radius = size.maxDimension * 0.68f
                                    )
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFFE07B39).copy(alpha = 0.16f + pulse * 0.08f),
                                            Color.Transparent
                                        ),
                                        center = Offset(cx, cy),
                                        radius = minDim * 0.26f
                                    ),
                                    radius = minDim * 0.26f,
                                    center = Offset(cx, cy)
                                )
                            }

                            // Central brass gear-lock & rune ring reflecting GATE_SEALED vs GATE_OPEN
                            val ringRadius = minDim * 0.26f
                            val ringColor = if (spec.isGateOpen) {
                                Color(0xFF69F0AE).copy(alpha = 0.78f + pulse * 0.16f)
                            } else {
                                BrassLight.copy(alpha = 0.72f)
                            }

                            val toothCount = 12
                            val baseAngle = if (spec.isGateOpen) 15.0 else 0.0
                            for (i in 0 until toothCount) {
                                val deg = baseAngle + (360.0 / toothCount) * i
                                val rad = deg * PI / 180.0
                                val startR = ringRadius * 0.96f
                                val endR = ringRadius * (if (spec.isGateOpen) 1.16f else 1.10f)
                                drawLine(
                                    color = ringColor,
                                    start = Offset(
                                        cx + (cos(rad) * startR).toFloat(),
                                        cy + (sin(rad) * startR).toFloat()
                                    ),
                                    end = Offset(
                                        cx + (cos(rad) * endR).toFloat(),
                                        cy + (sin(rad) * endR).toFloat()
                                    ),
                                    strokeWidth = 3.5f,
                                    cap = StrokeCap.Round
                                )
                            }

                            if (spec.isGateOpen) {
                                drawArc(
                                    color = ringColor,
                                    startAngle = -70f,
                                    sweepAngle = 140f,
                                    useCenter = false,
                                    topLeft = Offset(cx - ringRadius, cy - ringRadius),
                                    size = androidx.compose.ui.geometry.Size(ringRadius * 2f, ringRadius * 2f),
                                    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = 110f,
                                    sweepAngle = 140f,
                                    useCenter = false,
                                    topLeft = Offset(cx - ringRadius, cy - ringRadius),
                                    size = androidx.compose.ui.geometry.Size(ringRadius * 2f, ringRadius * 2f),
                                    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                                )
                            } else {
                                drawCircle(
                                    color = ringColor,
                                    radius = ringRadius,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 3.5f)
                                )
                            }
                        }

                        // Subtle framed vignette & corner status indicator
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WoodVoid.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, borderAccent.copy(alpha = 0.8f)),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (spec.isGateOpen) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (spec.isGateOpen) Color(0xFF69F0AE) else BrassLight,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (spec.isGateOpen) "Gate Unlocked • Pathway Lit" else "Brass Gear-Lock Engaged",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = ChampagneText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Description
                    Text(
                        text = spec.sceneDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = DominiGlassPalette.IvoryBody
                    )

                    // Interactive Quark Energy & Gate State toggles
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DominiGlassPalette.GlassInnerPanel,
                        border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Contraption State Preview",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = BrassLight
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StateTogglePill(
                                    label = "Quark Charged",
                                    selected = spec.isQuarkCharged,
                                    icon = Icons.Rounded.Bolt,
                                    activeColor = Color(0xFF1D4F63),
                                    activeBorder = Color(0xFF42E8FF),
                                    onClick = { onSetQuarkCharged(true) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("inspect_quark_charged_chip")
                                )
                                StateTogglePill(
                                    label = "Low Power",
                                    selected = !spec.isQuarkCharged,
                                    icon = Icons.Rounded.Bolt,
                                    activeColor = Color(0xFF4A2E1A),
                                    activeBorder = Color(0xFFE07B39),
                                    onClick = { onSetQuarkCharged(false) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("inspect_quark_low_power_chip")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StateTogglePill(
                                    label = "Gate Sealed",
                                    selected = !spec.isGateOpen,
                                    icon = Icons.Rounded.Lock,
                                    activeColor = Color(0xFF45311B),
                                    activeBorder = BrassLight,
                                    onClick = { onSetGateOpen(false) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("inspect_gate_sealed_chip")
                                )
                                StateTogglePill(
                                    label = "Gate Open",
                                    selected = spec.isGateOpen,
                                    icon = Icons.Rounded.LockOpen,
                                    activeColor = EvergreenPine.copy(alpha = 0.85f),
                                    activeBorder = Color(0xFF69F0AE),
                                    onClick = { onSetGateOpen(true) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("inspect_gate_open_chip")
                                )
                            }
                        }
                    }

                    // Expandable assembled StyleConfig prompt blueprint
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SlateDeep.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, BrassMid.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showPromptDetails = !showPromptDetails }
                                    .padding(vertical = 4.dp)
                                    .testTag("inspect_toggle_prompt_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = BrassLight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "STYLE_CONFIG Prompt Assembly",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ChampagneText
                                    )
                                }
                                Icon(
                                    imageVector = if (showPromptDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (showPromptDetails) "Collapse prompt" else "Expand prompt",
                                    tint = BrassLight,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            AnimatedVisibility(visible = showPromptDetails) {
                                Text(
                                    text = spec.fullPrompt,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    ),
                                    color = CreamMutedText,
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .testTag("inspect_assembled_prompt_text")
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EvergreenPine,
                        contentColor = ChampagneText
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contraption_inspect_close_button")
                ) {
                    Text(
                        text = "Return to Room",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun StyleBadgeChip(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = WoodVoid.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.85f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            ),
            color = accent,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun StateTogglePill(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    activeColor: Color,
    activeBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) activeColor else WoodVoid.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) activeBorder else BrassDark.copy(alpha = 0.6f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) activeBorder else CreamMutedText,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.size(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = if (selected) ChampagneText else CreamMutedText,
                maxLines = 1
            )
        }
    }
}
