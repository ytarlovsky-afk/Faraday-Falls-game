package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ChapterOneData
import com.example.model.ActiveOverlay
import com.example.model.ChapterOneState
import com.example.model.GameUiState
import com.example.model.ItemId
import com.example.model.RoomId
import com.example.model.SmartHouseView
import com.example.ui.theme.DominiGlassPalette
import com.example.ui.theme.FestivePalette
import kotlin.math.roundToInt

/**
 * Multi-beat interactive Story Dialogue modal for Chapter 1.
 */
@Composable
fun DialogueSequenceDialog(
    overlay: ActiveOverlay.DialogueSequenceModal,
    onAdvanceBeat: () -> Unit,
    onRunCta: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val beat = overlay.beats.getOrNull(overlay.currentIndex) ?: return
    val hasNext = overlay.currentIndex + 1 < overlay.beats.size

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val scrimInteraction = remember { MutableInteractionSource() }
        val cardInteraction = remember { MutableInteractionSource() }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(DominiGlassPalette.ScrimDark)
                .clickable(interactionSource = scrimInteraction, indication = null) {
                    if (hasNext) onAdvanceBeat() else onDismiss()
                }
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(14.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            val shape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .heightIn(max = (maxHeight - 16.dp).coerceAtLeast(180.dp))
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DominiGlassPalette.GlassTop, DominiGlassPalette.GlassBottom)
                        )
                    )
                    .border(1.8.dp, DominiGlassPalette.GoldFiligree, shape)
                    .clickable(interactionSource = cardInteraction, indication = null, onClick = {})
                    .testTag("chapter1_dialogue_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (beat.badge != null) {
                                Surface(
                                    shape = CircleShape,
                                    color = DominiGlassPalette.GlassChip,
                                    border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft)
                                ) {
                                    Text(
                                        text = beat.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DominiGlassPalette.GoldTitle,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            Text(
                                text = beat.speaker,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = DominiGlassPalette.GoldTitle
                            )
                        }
                        if (overlay.beats.size > 1) {
                            Surface(
                                shape = CircleShape,
                                color = DominiGlassPalette.GlassInnerPanel
                            ) {
                                Text(
                                    text = "${overlay.currentIndex + 1} / ${overlay.beats.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DominiGlassPalette.MistSubtext,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = beat.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = DominiGlassPalette.IvoryBody
                    )

                    if (hasNext) {
                        Button(
                            onClick = onAdvanceBeat,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("dialogue_next_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DominiGlassPalette.EmeraldButton,
                                contentColor = Color.White
                            )
                        ) {
                            Text(text = "Continue", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    } else if (beat.ctaLabel != null && beat.ctaAction != null) {
                        Button(
                            onClick = { onRunCta(beat.ctaAction) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("dialogue_cta_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DominiGlassPalette.EmeraldButton,
                                contentColor = Color.White
                            )
                        ) {
                            Text(text = beat.ctaLabel, style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 46.dp)
                                .testTag("dialogue_close_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DominiGlassPalette.IvoryBody)
                        ) {
                            Text(text = "Stay in Room")
                        }
                    } else {
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("dialogue_close_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DominiGlassPalette.EmeraldButton,
                                contentColor = Color.White
                            )
                        ) {
                            Text(text = "Got It!", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Previous owner's chaotic working Lab Notebook — aged graph paper, margin numbers, formulas,
 * crossed-out math, rough schematics, torn warning, and buried household clues.
 */
@Composable
fun ChaoticLabNotebookDialog(
    selectedPage: Int,
    onSelectPage: (Int) -> Unit,
    onOpenOrganizedJournal: () -> Unit,
    onDismiss: () -> Unit
) {
    val pages = ChapterOneData.labNotebookPages
    val page = pages[selectedPage.coerceIn(0, pages.lastIndex)]
    val paperBg = Color(0xFFF6ECCF)
    val inkDark = Color(0xFF2B2118)
    val inkRed = Color(0xFF9E2A2B)
    val inkBlue = Color(0xFF1D4E89)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(DominiGlassPalette.ScrimDark)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .heightIn(max = (maxHeight - 16.dp).coerceAtLeast(240.dp))
                    .clip(shape)
                    .background(Color(0xFF221A14))
                    .border(2.dp, DominiGlassPalette.GoldFiligree, shape)
                    .testTag("lab_notebook_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = DominiGlassPalette.GoldTitle
                            )
                            Column {
                                Text(
                                    text = "Scientist's Chaotic Lab Notebook",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DominiGlassPalette.GoldTitle
                                )
                                Text(
                                    text = "Previous Owner's Unfiltered Working Notes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DominiGlassPalette.MistSubtext
                                )
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Lab Notebook",
                                tint = DominiGlassPalette.MistSubtext
                            )
                        }
                    }

                    // Page Tab Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pages.forEachIndexed { idx, p ->
                            val isSelected = idx == selectedPage
                            Surface(
                                onClick = { onSelectPage(idx) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) paperBg else DominiGlassPalette.GlassInnerPanel,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (isSelected) DominiGlassPalette.GoldFiligree else DominiGlassPalette.GoldFiligreeSoft
                                ),
                                modifier = Modifier.testTag("lab_notebook_tab_$idx")
                            ) {
                                Text(
                                    text = p.tabLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) inkDark else DominiGlassPalette.IvoryBody,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // Aged Graph-Paper Page Body
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(14.dp))
                            .background(paperBg)
                            .border(1.5.dp, Color(0xFFB59B6B), RoundedCornerShape(14.dp))
                    ) {
                        // Subtle graph-paper lines & coffee stain ring
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val step = 22.dp.toPx()
                            var x = 0f
                            while (x < size.width) {
                                drawLine(
                                    color = Color(0xFF4A7C9B).copy(alpha = 0.12f),
                                    start = Offset(x, 0f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1f
                                )
                                x += step
                            }
                            var y = 0f
                            while (y < size.height) {
                                drawLine(
                                    color = Color(0xFF4A7C9B).copy(alpha = 0.12f),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1f
                                )
                                y += step
                            }
                            // Coffee cup ring stain in upper right
                            drawCircle(
                                color = Color(0xFF7A4E2D).copy(alpha = 0.14f),
                                radius = 34.dp.toPx(),
                                center = Offset(size.width - 42.dp.toPx(), 46.dp.toPx()),
                                style = Stroke(width = 4.dp.toPx())
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Unexplained margin numbers
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                page.marginNumbers.forEach { num ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFE7D8B1),
                                        border = BorderStroke(1.dp, Color(0xFFBCA576))
                                    ) {
                                        Text(
                                            text = num,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = inkBlue,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = page.title,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = inkDark
                            )

                            // Equations
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFEDE0BD),
                                border = BorderStroke(1.dp, Color(0xFFC7B284)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    page.formulas.forEach { formula ->
                                        Text(
                                            text = formula,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = inkBlue
                                        )
                                    }
                                    Text(
                                        text = page.crossedOutMath,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontStyle = FontStyle.Italic,
                                        textDecoration = TextDecoration.LineThrough,
                                        color = inkRed
                                    )
                                }
                            }

                            // Rough Hand-Drawn Schematic Canvas
                            NotebookSchematicBox(
                                diagramType = page.diagramType,
                                caption = page.diagramCaption
                            )

                            // Arrows & Margin Doodles
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                page.arrowsAndDoodles.forEach { note ->
                                    Text(
                                        text = note,
                                        fontSize = 12.sp,
                                        color = inkDark,
                                        fontStyle = FontStyle.Italic
                                    )
                                }
                            }

                            // Torn Warning Strip (if present)
                            if (page.tornWarning != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF9E2A2B).copy(alpha = 0.12f),
                                    border = BorderStroke(1.2.dp, inkRed),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Warning,
                                            contentDescription = null,
                                            tint = inkRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = page.tornWarning,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = inkRed
                                        )
                                    }
                                }
                            }

                            // Buried Clue Box
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF1D4E89).copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, inkBlue.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = page.buriedClue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = inkBlue,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }

                    // Footer Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenOrganizedJournal,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("notebook_open_journal_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligree),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DominiGlassPalette.GoldTitle)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "My Clean Journal", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("lab_notebook_close_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DominiGlassPalette.EmeraldButton,
                                contentColor = Color.White
                            )
                        ) {
                            Text(text = "Close")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotebookSchematicBox(
    diagramType: String,
    caption: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFFBF4DF),
        border = BorderStroke(1.dp, Color(0xFF9F8860)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
            ) {
                val ink = Color(0xFF33261A)
                val accent = Color(0xFF9E2A2B)
                val blue = Color(0xFF1D4E89)
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                val w = size.width
                val h = size.height

                when (diagramType) {
                    "mudroom_hearth" -> {
                        drawRoundRect(ink, Offset(w * 0.05f, h * 0.25f), Size(w * 0.22f, h * 0.50f), CornerRadius(8f), style = Stroke(3f))
                        drawLine(blue, Offset(w * 0.27f, h * 0.50f), Offset(w * 0.52f, h * 0.50f), 3f, pathEffect = dash)
                        drawCircle(blue, h * 0.20f, Offset(w * 0.58f, h * 0.50f), style = Stroke(3f))
                        drawLine(accent, Offset(w * 0.66f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), 3f)
                        drawCircle(accent, h * 0.24f, Offset(w * 0.90f, h * 0.50f), style = Stroke(3f))
                    }
                    "stealth_tv" -> {
                        // Couch + pulley line up to descending screen
                        drawRoundRect(ink, Offset(w * 0.08f, h * 0.55f), Size(w * 0.34f, h * 0.32f), CornerRadius(10f), style = Stroke(3f))
                        drawCircle(accent, 9f, Offset(w * 0.38f, h * 0.65f))
                        drawLine(blue, Offset(w * 0.38f, h * 0.60f), Offset(w * 0.68f, h * 0.14f), 2.5f, pathEffect = dash)
                        drawRoundRect(blue, Offset(w * 0.58f, h * 0.24f), Size(w * 0.30f, h * 0.44f), CornerRadius(6f), style = Stroke(3.5f))
                    }
                    "dining_table" -> {
                        // Table top + pedestal vault + big red button
                        drawLine(ink, Offset(w * 0.10f, h * 0.36f), Offset(w * 0.62f, h * 0.36f), 4f)
                        drawRect(ink, Offset(w * 0.26f, h * 0.36f), Size(w * 0.20f, h * 0.54f), style = Stroke(3f))
                        drawLine(accent, Offset(w * 0.36f, h * 0.16f), Offset(w * 0.36f, h * 0.72f), 3f, pathEffect = dash)
                        drawCircle(accent, h * 0.22f, Offset(w * 0.80f, h * 0.50f))
                    }
                    else -> {
                        // Hallway switch -> ceiling hatch -> wooden ladder rungs
                        drawRect(ink, Offset(w * 0.08f, h * 0.38f), Size(w * 0.16f, h * 0.34f), style = Stroke(3f))
                        drawLine(accent, Offset(w * 0.24f, h * 0.52f), Offset(w * 0.62f, h * 0.18f), 3f, pathEffect = dash)
                        // Ladder rails + rungs
                        drawLine(ink, Offset(w * 0.62f, h * 0.12f), Offset(w * 0.72f, h * 0.90f), 4f)
                        drawLine(ink, Offset(w * 0.78f, h * 0.12f), Offset(w * 0.88f, h * 0.90f), 4f)
                        for (r in 1..4) {
                            val t = r / 5f
                            val y = h * (0.14f + t * 0.74f)
                            drawLine(ink, Offset(w * (0.62f + t * 0.10f), y), Offset(w * (0.78f + t * 0.10f), y), 3f)
                        }
                    }
                }
            }
            Text(
                text = caption,
                fontSize = 11.sp,
                fontStyle = FontStyle.Italic,
                color = Color(0xFF5A4632)
            )
        }
    }
}

/**
 * Interactive Endless Pantry modal launched from the narrow wooden kitchen pantry door.
 */
@Composable
fun EndlessPantryDialog(
    state: GameUiState,
    onPantryAction: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ch1 = state.chapterOneState
    val shelves = ChapterOneData.pantryShelves
    val bay = shelves[ch1.pantryShelfIndex.coerceIn(0, shelves.lastIndex)]
    val hasBrassKey = ItemId.BRASS_OVERRIDE_KEY in state.inventory || ItemId.BRASS_OVERRIDE_KEY in state.usedItems

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(DominiGlassPalette.ScrimDark)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .heightIn(max = (maxHeight - 16.dp).coerceAtLeast(240.dp))
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF281B12), Color(0xFF17100B))
                        )
                    )
                    .border(2.dp, DominiGlassPalette.GoldFiligree, shape)
                    .testTag("endless_pantry_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CHAPTER 1 · IMPOSSIBLY DEEP SHELVES",
                                style = MaterialTheme.typography.labelSmall,
                                color = DominiGlassPalette.GoldTitle
                            )
                            Text(
                                text = "The Endless Pantry",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = DominiGlassPalette.IvoryBody
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Endless Pantry",
                                tint = DominiGlassPalette.MistSubtext
                            )
                        }
                    }

                    // Active Rotating Bay Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF3A2719),
                        border = BorderStroke(1.5.dp, FestivePalette.WarmLanternGlow.copy(alpha = 0.72f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = bay.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = DominiGlassPalette.GoldTitle
                            )
                            Text(
                                text = bay.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = DominiGlassPalette.MistSubtext
                            )
                            bay.items.forEach { item ->
                                Text(
                                    text = "• $item",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DominiGlassPalette.IvoryBody
                                )
                            }
                            Text(
                                text = bay.detailNote,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = DominiGlassPalette.GoldTitle.copy(alpha = 0.9f)
                            )

                            if (bay.hasBrassKey && !hasBrassKey) {
                                Button(
                                    onClick = { onPantryAction("TAKE_KEY") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("pantry_take_key_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = FestivePalette.WarmLanternGlow,
                                        contentColor = Color(0xFF1F140B)
                                    )
                                ) {
                                    Icon(imageVector = Icons.Rounded.Key, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Take Brass Override Key", fontWeight = FontWeight.ExtraBold)
                                }
                            } else if (bay.hasBrassKey && hasBrassKey) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF6EE7B7),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Brass Override Key tucked in your satchel!",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF6EE7B7)
                                    )
                                }
                            }
                        }
                    }

                    // Primary Rotate Track Button
                    Button(
                        onClick = { onPantryAction("ROTATE") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("pantry_rotate_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DominiGlassPalette.EmeraldButton,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Rotate Shelves (Bay ${(ch1.pantryShelfIndex + 1)} of ${shelves.size})",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    // Optional Pantry Exploration Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onPantryAction("SPICES") },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pantry_spices_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DominiGlassPalette.IvoryBody)
                        ) {
                            Text("Spin Spice Carousel", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onPantryAction("JARS") },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pantry_jars_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DominiGlassPalette.IvoryBody)
                        ) {
                            Text("Inspect Deep Jars", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    if (ch1.pantryRotated) {
                        Button(
                            onClick = { onPantryAction("GOTO_DINING") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("pantry_goto_dining_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFB45309),
                                contentColor = Color.White
                            )
                        ) {
                            Text("Head to Dining Room →", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Chapter 1 Complete summary card unlocking Dr. Arthur's Clinic as the next story destination.
 */
@Composable
fun ChapterOneCompleteDialog(
    ch1: ChapterOneState,
    onOpenTownMap: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DominiGlassPalette.ScrimDark)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DominiGlassPalette.GlassTop, DominiGlassPalette.GlassBottom)
                        )
                    )
                    .border(2.dp, DominiGlassPalette.GoldFiligree, shape)
                    .testTag("chapter1_complete_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalHospital,
                        contentDescription = null,
                        tint = FestivePalette.WarmLanternGlow,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Chapter 1 Complete!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = DominiGlassPalette.GoldTitle
                    )
                    Text(
                        text = "The House That Ate Dinner",
                        style = MaterialTheme.typography.titleMedium,
                        color = DominiGlassPalette.IvoryBody
                    )
                    Text(
                        text = "You survived the mudless mudroom, uncovered the chaotic Lab Notebook, triggered the Stealth TV, explored the Endless Pantry, rescued dinner from the table vault, and tended Zoey's ceiling-ladder bump. The Realtor has unlocked Dr. Arthur's Clinic on the Valley Map as your next story stop!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DominiGlassPalette.MistSubtext
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DominiGlassPalette.GlassInnerPanel,
                        border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${ch1.organizedManual.size}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DominiGlassPalette.GoldTitle
                                )
                                Text(
                                    text = "Manual Entries",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DominiGlassPalette.MistSubtext
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${ch1.optionalContraptionsCount}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF6EE7B7)
                                )
                                Text(
                                    text = "Optional Finds",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DominiGlassPalette.MistSubtext
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onOpenTownMap,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("ch1_complete_map_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DominiGlassPalette.EmeraldButton,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(imageVector = Icons.Rounded.Explore, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Valley Map (Clinic Unlocked)")
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DominiGlassPalette.IvoryBody)
                    ) {
                        Text("Stay & Explore the House")
                    }
                }
            }
        }
    }
}

/**
 * In-scene animated visual contraption props for Chapter 1 Story Mode:
 * Stealth TV drop, Star-Projector dome, Kitchen Faucet water stream,
 * Dining Room Red Button & vanishing dishes / seamless cover, and Upstairs Hallway switches & Ceiling Ladder.
 */
@Composable
fun ChapterOneScenePropsOverlay(
    roomId: RoomId,
    smartHouseView: SmartHouseView,
    ch1: ChapterOneState,
    modifier: Modifier = Modifier
) {
    if (roomId != RoomId.SMART_HOUSE) return

    val tvProgress by animateFloatAsState(
        targetValue = if (ch1.stealthTvDown) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "stealth_tv_drop"
    )
    val ladderProgress by animateFloatAsState(
        targetValue = if (ch1.ladderAccidentTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "ceiling_ladder_drop"
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()

        when (smartHouseView) {
            SmartHouseView.LIVING_HEARTH -> {
                // Constellation Dome Glow (Optional Telescope)
                AnimatedVisibility(
                    visible = ch1.telescopeUsed,
                    enter = fadeIn(tween(400)),
                    exit = fadeOut(tween(300)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF38BDF8).copy(alpha = 0.28f),
                                    Color(0xFF1E3A8A).copy(alpha = 0.14f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.45f, size.height * 0.16f),
                                radius = size.width * 0.45f
                            )
                        )
                        val stars = listOf(
                            0.22f to 0.14f, 0.31f to 0.09f, 0.41f to 0.17f, 0.52f to 0.11f,
                            0.63f to 0.18f, 0.72f to 0.12f, 0.36f to 0.24f, 0.58f to 0.25f
                        )
                        for (i in 0 until stars.lastIndex) {
                            drawLine(
                                color = Color(0xFFBAE6FD).copy(alpha = 0.45f),
                                start = Offset(size.width * stars[i].first, size.height * stars[i].second),
                                end = Offset(size.width * stars[i + 1].first, size.height * stars[i + 1].second),
                                strokeWidth = 1.5f
                            )
                        }
                        stars.forEach { (sx, sy) ->
                            drawCircle(
                                color = Color(0xFFE0F2FE).copy(alpha = 0.9f),
                                radius = 4f,
                                center = Offset(size.width * sx, size.height * sy)
                            )
                        }
                    }
                }

                // Animated Motorized Stealth TV descending above hearth
                if (tvProgress > 0.01f) {
                    val tvW = (w * 0.22f).roundToInt().coerceAtLeast(100)
                    val tvH = (h * 0.16f).roundToInt().coerceAtLeast(58)
                    val tvX = (w * 0.58f - tvW / 2f).roundToInt()
                    val tvY = ((h * 0.06f) + tvProgress * (h * 0.28f)).roundToInt()
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(tvX, tvY) }
                            .size(width = (tvW / 2.6f).dp.coerceIn(104.dp, 184.dp), height = (tvH / 2.6f).dp.coerceIn(60.dp, 106.dp))
                            .alpha(tvProgress)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0EA5E9).copy(alpha = 0.35f))
                                )
                            )
                            .border(2.5.dp, Color(0xFFD97706), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "STEALTH TV",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF7DD3FC)
                            )
                            Text(
                                text = "ACTIVE",
                                fontSize = 9.sp,
                                color = Color(0xFFE0F2FE)
                            )
                        }
                    }
                }
            }

            SmartHouseView.KITCHEN_PANTRY -> {
                if (ch1.kitchenFaucetTested) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawLine(
                            color = Color(0xFF7DD3FC).copy(alpha = 0.85f),
                            start = Offset(size.width * 0.735f, size.height * 0.54f),
                            end = Offset(size.width * 0.735f, size.height * 0.64f),
                            strokeWidth = 6f
                        )
                    }
                }
            }

            SmartHouseView.GREAT_ROOM -> {
                // Visual Dining Table State + Under-Table Large Red Button aligned to dining table artwork
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val btnCenter = Offset(size.width * 0.55f, size.height * 0.725f)
                    // Large Red Button pedestal tucked under the dining table rim
                    drawCircle(Color(0xFF451A03), radius = 17.dp.toPx(), center = btnCenter)
                    drawCircle(
                        color = if (ch1.tableVanished) Color(0xFF991B1B) else Color(0xFFEF4444),
                        radius = 12.5.dp.toPx(),
                        center = btnCenter
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.35f),
                        radius = 4.5.dp.toPx(),
                        center = Offset(btnCenter.x - 3.5.dp.toPx(), btnCenter.y - 3.5.dp.toPx())
                    )

                    // Table state indicator (dishes vs seamless sealed lid) centered on round wooden dining table
                    val tableCenter = Offset(size.width * 0.55f, size.height * 0.615f)
                    if (!ch1.tableVanished || ch1.dishesRetrieved) {
                        // Draw 3 warm ceramic dinner plates
                        listOf(-26f, 0f, 26f).forEach { dx ->
                            val pc = Offset(tableCenter.x + dx.dp.toPx(), tableCenter.y)
                            drawCircle(Color(0xFFFDF8EE), radius = 10.dp.toPx(), center = pc)
                            drawCircle(Color(0xFFD97706).copy(alpha = 0.6f), radius = 7.dp.toPx(), center = pc, style = Stroke(2f))
                        }
                    } else {
                        // Seamless sealed tabletop cover + glowing brass retrieval keyhole
                        drawRoundRect(
                            color = Color(0xFF5C3A21).copy(alpha = 0.86f),
                            topLeft = Offset(tableCenter.x - 46.dp.toPx(), tableCenter.y - 14.dp.toPx()),
                            size = Size(92.dp.toPx(), 28.dp.toPx()),
                            cornerRadius = CornerRadius(12.dp.toPx())
                        )
                        drawCircle(
                            color = FestivePalette.WarmLanternGlow,
                            radius = 5.5.dp.toPx(),
                            center = tableCenter
                        )
                    }
                }
            }

            SmartHouseView.UPSTAIRS_HALLWAY -> {
                // Dark hallway tint + 3 switch plates along upper loft wall + animated vintage wooden Ceiling Ladder
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Upstairs hallway cozy shadow wash
                    drawRect(Color(0xFF0A0D18).copy(alpha = if (ch1.upstairsSwitchBTested) 0.24f else 0.42f))

                    // 3 Switch Plates aligned along the upstairs loft wall (y = 0.33)
                    val switches = listOf(
                        Triple(0.42f, 0.33f, ch1.upstairsSwitchATested),
                        Triple(0.58f, 0.33f, ch1.ladderAccidentTriggered),
                        Triple(0.72f, 0.33f, ch1.upstairsSwitchBTested)
                    )
                    switches.forEachIndexed { idx, (sx, sy, active) ->
                        val cx = size.width * sx
                        val cy = size.height * sy
                        drawRoundRect(
                            color = Color(0xFF92400E),
                            topLeft = Offset(cx - 13.dp.toPx(), cy - 18.dp.toPx()),
                            size = Size(26.dp.toPx(), 36.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx())
                        )
                        drawCircle(
                            color = when {
                                idx == 1 && active -> Color(0xFFEF4444)
                                active -> Color(0xFF34D399)
                                else -> FestivePalette.WarmLanternGlow
                            },
                            radius = 4.5.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                    }

                    // Animated Vintage Wooden Ceiling Ladder dropping from top hatch above center loft!
                    if (ladderProgress > 0.01f) {
                        val ladderTopY = 0f
                        val ladderBottomY = size.height * 0.66f * ladderProgress
                        val leftRailX = size.width * 0.52f
                        val rightRailX = size.width * 0.64f
                        val woodColor = Color(0xFFB4692E)
                        val woodEdge = Color(0xFF5C2D0C)
                        // Ceiling hatch opening
                        drawRect(
                            color = Color(0xFF090B12),
                            topLeft = Offset(leftRailX - 18.dp.toPx(), 0f),
                            size = Size((rightRailX - leftRailX) + 36.dp.toPx(), 16.dp.toPx())
                        )
                        // Twin rails
                        drawLine(woodEdge, Offset(leftRailX, ladderTopY), Offset(leftRailX - 14.dp.toPx(), ladderBottomY), 10.dp.toPx())
                        drawLine(woodColor, Offset(leftRailX, ladderTopY), Offset(leftRailX - 14.dp.toPx(), ladderBottomY), 6.dp.toPx())
                        drawLine(woodEdge, Offset(rightRailX, ladderTopY), Offset(rightRailX - 14.dp.toPx(), ladderBottomY), 10.dp.toPx())
                        drawLine(woodColor, Offset(rightRailX, ladderTopY), Offset(rightRailX - 14.dp.toPx(), ladderBottomY), 6.dp.toPx())
                        // Wooden rungs
                        val rungCount = 6
                        for (i in 1..rungCount) {
                            val frac = i.toFloat() / (rungCount + 0.5f)
                            val y = ladderBottomY * frac
                            val shift = 14.dp.toPx() * frac
                            drawLine(
                                color = woodColor,
                                start = Offset(leftRailX - shift, y),
                                end = Offset(rightRailX - shift, y),
                                strokeWidth = 5.dp.toPx()
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact Story Mode Objective Banner Pill + Lab Notebook Quick Button.
 */
@Composable
fun ChapterOneObjectiveBar(
    ch1: ChapterOneState,
    onOpenNotebook: () -> Unit,
    modifier: Modifier = Modifier
) {
    val objective = ChapterOneData.objectiveFor(ch1)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = DominiGlassPalette.GlassTop.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
            modifier = Modifier
                .weight(1f)
                .testTag("chapter1_objective_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = FestivePalette.WarmLanternGlow,
                    modifier = Modifier.size(16.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = objective.stepLabel.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DominiGlassPalette.GoldTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = objective.text,
                        style = MaterialTheme.typography.labelSmall,
                        color = DominiGlassPalette.IvoryBody,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (ch1.notebookFound) {
            Surface(
                onClick = onOpenNotebook,
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF422F1B),
                border = BorderStroke(1.2.dp, DominiGlassPalette.GoldFiligree),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("chapter1_notebook_shortcut")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Science,
                        contentDescription = "Open Chaotic Lab Notebook",
                        tint = DominiGlassPalette.GoldTitle,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Notebook",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = DominiGlassPalette.GoldTitle
                    )
                }
            }
        }
    }
}
