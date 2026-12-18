package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FaradayStoryData
import com.example.model.ActiveOverlay
import com.example.model.DialogueDockZone
import com.example.model.HouseMiniGameType
import com.example.model.ItemId
import com.example.ui.theme.DominiGlassPalette
import com.example.ui.theme.FestivePalette

/**
 * Non-blocking in-scene floating dialogue card for DialogueSequenceModal, MessageCard, and FluffHintModal.
 *
 * Unlike full-screen modal Dialogs with dark scrims, this overlay never intercepts taps outside its own
 * compact card bounds—so players can tap any unobstructed scene object directly, minimize the card into a
 * compact corner pill, or dismiss it cleanly while keeping the completed dialogue accessible in the Journal.
 */
@Composable
fun FloatingDialogueOverlay(
    overlay: ActiveOverlay,
    dockZone: DialogueDockZone,
    minimized: Boolean,
    isPreFluffChapter: Boolean,
    onToggleMinimized: () -> Unit,
    onDismiss: () -> Unit,
    onAdvanceBeat: () -> Unit,
    onRunCta: (String) -> Unit,
    onQuickUseItem: (ItemId, String) -> Unit,
    onLaunchHouseMiniGame: (HouseMiniGameType) -> Unit = {},
    modifier: Modifier = Modifier,
    dockedInBottomConsole: Boolean = false
) {
    val isSupported = overlay is ActiveOverlay.DialogueSequenceModal ||
        overlay is ActiveOverlay.MessageCard ||
        overlay is ActiveOverlay.FluffHintModal
    if (!isSupported) return

    val effectivelyMinimized = minimized || (!dockedInBottomConsole && dockZone == DialogueDockZone.COLLAPSED_CORNER)
    val alignment = when {
        dockedInBottomConsole -> Alignment.Center
        effectivelyMinimized -> Alignment.BottomStart
        dockZone == DialogueDockZone.TOP -> Alignment.TopCenter
        else -> Alignment.BottomCenter
    }
    val containerModifier = if (dockedInBottomConsole) {
        modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
    } else {
        val topPad = if (!effectivelyMinimized && dockZone == DialogueDockZone.TOP) 56.dp else 8.dp
        val bottomPad = if (effectivelyMinimized) 54.dp else 10.dp
        modifier
            .fillMaxSize()
            .padding(start = 10.dp, end = 10.dp, top = topPad, bottom = bottomPad)
    }

    Box(
        modifier = containerModifier,
        contentAlignment = alignment
    ) {
        AnimatedContent(
            targetState = effectivelyMinimized,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
            label = "floating_dialogue_collapse"
        ) { collapsed ->
            if (collapsed) {
                MinimizedDialoguePill(
                    overlay = overlay,
                    isPreFluffChapter = isPreFluffChapter,
                    onExpand = onToggleMinimized,
                    onDismiss = onDismiss
                )
            } else {
                when (overlay) {
                    is ActiveOverlay.DialogueSequenceModal -> FloatingDialogueSequenceCard(
                        overlay = overlay,
                        onMinimize = onToggleMinimized,
                        onDismiss = onDismiss,
                        onAdvanceBeat = onAdvanceBeat,
                        onRunCta = onRunCta
                    )
                    is ActiveOverlay.MessageCard -> FloatingMessageCard(
                        overlay = overlay,
                        onMinimize = onToggleMinimized,
                        onDismiss = onDismiss,
                        onQuickUseItem = onQuickUseItem,
                        onLaunchHouseMiniGame = onLaunchHouseMiniGame
                    )
                    is ActiveOverlay.FluffHintModal -> FloatingHintCard(
                        overlay = overlay,
                        isPreFluffChapter = isPreFluffChapter,
                        onMinimize = onToggleMinimized,
                        onDismiss = onDismiss
                    )
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun MinimizedDialoguePill(
    overlay: ActiveOverlay,
    isPreFluffChapter: Boolean,
    onExpand: () -> Unit,
    onDismiss: () -> Unit
) {
    val label = when (overlay) {
        is ActiveOverlay.DialogueSequenceModal ->
            overlay.beats.getOrNull(overlay.currentIndex)?.speaker ?: "Dialogue"
        is ActiveOverlay.MessageCard -> overlay.title
        is ActiveOverlay.FluffHintModal ->
            if (isPreFluffChapter || (overlay.fluffMood == "Chapter 1 Tip" && !overlay.fluffRescued)) {
                "Chapter 1 Tip"
            } else {
                "Fluff Hint"
            }
        else -> "Dialogue"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DominiGlassPalette.GlassTop.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, DominiGlassPalette.GoldFiligree),
        shadowElevation = 8.dp,
        modifier = Modifier
            .widthIn(max = 310.dp)
            .testTag("floating_dialogue_minimized_pill")
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onExpand)
                .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Chat,
                contentDescription = "Expand dialogue",
                tint = DominiGlassPalette.GoldTitle,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = DominiGlassPalette.IvoryBody,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = "Expand dialogue card",
                tint = FestivePalette.WarmLanternGlow,
                modifier = Modifier.size(18.dp)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("floating_dialogue_pill_close")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = DominiGlassPalette.MistSubtext,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun FloatingDialogueCardShell(
    testTag: String,
    accentBorder: Color = DominiGlassPalette.GoldFiligree,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .heightIn(max = 260.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DominiGlassPalette.GlassTop.copy(alpha = 0.94f),
                        DominiGlassPalette.GlassBottom.copy(alpha = 0.95f)
                    )
                )
            )
            .border(1.6.dp, accentBorder, shape)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun FloatingCardHeaderControls(
    onMinimize: () -> Unit,
    onDismiss: () -> Unit,
    counterText: String? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (counterText != null) {
            Surface(
                shape = CircleShape,
                color = DominiGlassPalette.GlassInnerPanel
            ) {
                Text(
                    text = counterText,
                    style = MaterialTheme.typography.labelSmall,
                    color = DominiGlassPalette.MistSubtext,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
        IconButton(
            onClick = onMinimize,
            modifier = Modifier
                .size(40.dp)
                .testTag("floating_dialogue_minimize_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Minimize,
                contentDescription = "Minimize dialogue",
                tint = DominiGlassPalette.GoldTitle,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .size(40.dp)
                .testTag("floating_dialogue_dismiss_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_close),
                tint = DominiGlassPalette.MistSubtext,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun FloatingDialogueSequenceCard(
    overlay: ActiveOverlay.DialogueSequenceModal,
    onMinimize: () -> Unit,
    onDismiss: () -> Unit,
    onAdvanceBeat: () -> Unit,
    onRunCta: (String) -> Unit
) {
    val beat = overlay.beats.getOrNull(overlay.currentIndex) ?: return
    val hasNext = overlay.currentIndex + 1 < overlay.beats.size

    FloatingDialogueCardShell(testTag = "chapter1_dialogue_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (beat.badge != null) {
                    Text(
                        text = beat.badge.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = FestivePalette.WarmLanternGlow,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = beat.speaker,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = DominiGlassPalette.GoldTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FloatingCardHeaderControls(
                onMinimize = onMinimize,
                onDismiss = onDismiss,
                counterText = if (overlay.beats.size > 1) "${overlay.currentIndex + 1}/${overlay.beats.size}" else null
            )
        }

        Text(
            text = beat.text,
            style = MaterialTheme.typography.bodyMedium,
            color = DominiGlassPalette.IvoryBody
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (hasNext) {
                Button(
                    onClick = onAdvanceBeat,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .testTag("dialogue_next_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DominiGlassPalette.EmeraldButton,
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Continue", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else if (beat.ctaLabel != null && beat.ctaAction != null) {
                Button(
                    onClick = { onRunCta(beat.ctaAction) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .testTag("dialogue_cta_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DominiGlassPalette.EmeraldButton,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = beat.ctaLabel,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("dialogue_close_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DominiGlassPalette.IvoryBody)
                ) {
                    Text(text = "Stay", style = MaterialTheme.typography.labelMedium)
                }
            } else {
                Button(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .testTag("dialogue_close_button"),
                    shape = RoundedCornerShape(12.dp),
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

@Composable
private fun FloatingMessageCard(
    overlay: ActiveOverlay.MessageCard,
    onMinimize: () -> Unit,
    onDismiss: () -> Unit,
    onQuickUseItem: (ItemId, String) -> Unit,
    onLaunchHouseMiniGame: (HouseMiniGameType) -> Unit
) {
    val isFloodWarning = overlay.body.contains("Oops! Now everything is wet", ignoreCase = true)
    FloatingDialogueCardShell(
        testTag = "message_dialog_card",
        accentBorder = if (isFloodWarning) DominiGlassPalette.DebugCyanBorder else DominiGlassPalette.GoldFiligree
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (overlay.badge != null) {
                    Text(
                        text = overlay.badge.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = FestivePalette.WarmLanternGlow,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = overlay.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = DominiGlassPalette.GoldTitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FloatingCardHeaderControls(
                onMinimize = onMinimize,
                onDismiss = onDismiss
            )
        }

        Text(
            text = overlay.body,
            style = MaterialTheme.typography.bodyMedium,
            color = DominiGlassPalette.IvoryBody
        )

        if (overlay.itemUnlocked?.clueText != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DominiGlassPalette.GlassClueParchment,
                border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = overlay.itemUnlocked.clueText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DominiGlassPalette.GoldTitle,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (overlay.quickUseItemId != null && overlay.quickUseHotspotId != null) {
                val itemName = FaradayStoryData.items[overlay.quickUseItemId]?.name ?: "Item"
                Button(
                    onClick = { onQuickUseItem(overlay.quickUseItemId, overlay.quickUseHotspotId) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .testTag("quick_use_item_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DominiGlassPalette.EmeraldButton,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Use $itemName",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("message_close_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DominiGlassPalette.IvoryBody)
                ) {
                    Text(text = stringResource(R.string.action_close), style = MaterialTheme.typography.labelMedium)
                }
            } else if (overlay.launchMiniGame != null) {
                Button(
                    onClick = { onLaunchHouseMiniGame(overlay.launchMiniGame) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("launch_house_minigame_cta"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DominiGlassPalette.GoldFiligree,
                        contentColor = Color(0xFF1A120B)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = overlay.launchMiniGameLabel ?: overlay.launchMiniGame.shortCta,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("message_close_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DominiGlassPalette.IvoryBody)
                ) {
                    Text(text = stringResource(R.string.action_close), style = MaterialTheme.typography.labelMedium)
                }
            } else {
                Button(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .testTag("message_close_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFloodWarning) DominiGlassPalette.CrimsonButton else DominiGlassPalette.EmeraldButton,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (isFloodWarning) "Pick Up First!" else "Continue",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingHintCard(
    overlay: ActiveOverlay.FluffHintModal,
    isPreFluffChapter: Boolean,
    onMinimize: () -> Unit,
    onDismiss: () -> Unit
) {
    val hideFluffSpoiler = isPreFluffChapter || (overlay.fluffMood == "Chapter 1 Tip" && !overlay.fluffRescued)
    FloatingDialogueCardShell(
        testTag = "fluff_hint_dialog",
        accentBorder = FestivePalette.WarmLanternGlow.copy(alpha = 0.85f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hideFluffSpoiler) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Story Hint",
                        tint = DominiGlassPalette.GoldTitle,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    FluffAvatarCanvas(
                        isGlowing = overlay.fluffRescued,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (hideFluffSpoiler) "CHAPTER 1 TIP" else "MOOD: ${overlay.fluffMood.uppercase()}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = FestivePalette.WarmLanternGlow
                    )
                    Text(
                        text = when {
                            hideFluffSpoiler -> "House Exploration Tip"
                            overlay.fluffRescued -> stringResource(R.string.fluff_hint_title)
                            else -> "A Shivering Sparkle Outside!"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = DominiGlassPalette.GoldTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            FloatingCardHeaderControls(
                onMinimize = onMinimize,
                onDismiss = onDismiss
            )
        }

        Text(
            text = overlay.hint,
            style = MaterialTheme.typography.bodyMedium,
            color = DominiGlassPalette.IvoryBody
        )

        Button(
            onClick = onDismiss,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .testTag("fluff_hint_close_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DominiGlassPalette.EmeraldButton,
                contentColor = Color.White
            )
        ) {
            Text(
                text = when {
                    hideFluffSpoiler -> "Got It!"
                    overlay.fluffRescued -> "Good Buddy, Fluff!"
                    else -> "Let's Look!"
                },
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
