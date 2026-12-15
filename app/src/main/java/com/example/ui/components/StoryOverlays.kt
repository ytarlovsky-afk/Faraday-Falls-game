package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.FaradayStoryData
import com.example.model.ActiveOverlay
import com.example.model.ChoiceId
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.InventoryItem
import com.example.model.ItemId
import com.example.model.ManualEntryCategory
import com.example.model.RoomId
import com.example.model.StoryChoiceEvent
import com.example.model.StoryChoiceOption
import com.example.ui.theme.DominiGlassPalette
import com.example.ui.theme.FestivePalette

/**
 * Shared Domini-style frosted twilight-glass dialogue sheet with warm lantern radial highlight
 * and burnished gold filigree border—blends organically into painterly cozy-mystery scenes
 * instead of showing harsh white popups.
 */
@Composable
private fun DominiBlendedDialogHost(
    onDismiss: () -> Unit,
    cardTestTag: String,
    alignment: Alignment = Alignment.BottomCenter,
    accentBorder: Color = DominiGlassPalette.GoldFiligree,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val scrimInteraction = remember { MutableInteractionSource() }
        val cardInteraction = remember { MutableInteractionSource() }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(DominiGlassPalette.ScrimDark)
                .clickable(
                    interactionSource = scrimInteraction,
                    indication = null,
                    onClick = onDismiss
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = alignment
        ) {
            val responsiveMaxHeight = (maxHeight - 12.dp).coerceAtLeast(180.dp)
            val shape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .heightIn(max = responsiveMaxHeight)
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DominiGlassPalette.GlassTop,
                                DominiGlassPalette.GlassBottom
                            )
                        )
                    )
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                DominiGlassPalette.LanternRadialGlow,
                                Color.Transparent
                            ),
                            radius = 520f
                        )
                    )
                    .border(1.8.dp, accentBorder, shape)
                    .clickable(
                        interactionSource = cardInteraction,
                        indication = null,
                        onClick = {}
                    )
                    .testTag(cardTestTag)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
fun MessageCardDialog(
    overlay: ActiveOverlay.MessageCard,
    onDismiss: () -> Unit,
    onQuickUseItem: (ItemId, String) -> Unit
) {
    val isFloodWarning = overlay.body.contains("Oops! Now everything is wet", ignoreCase = true)
    DominiBlendedDialogHost(
        onDismiss = onDismiss,
        cardTestTag = "message_dialog_card",
        alignment = Alignment.BottomCenter,
        accentBorder = if (isFloodWarning) DominiGlassPalette.DebugCyanBorder else DominiGlassPalette.GoldFiligree
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (overlay.badge != null) {
                        Surface(
                            shape = CircleShape,
                            color = DominiGlassPalette.GlassChip,
                            border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft)
                        ) {
                            Text(
                                text = overlay.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = DominiGlassPalette.GoldTitle,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = overlay.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = DominiGlassPalette.GoldTitle
                    )
                }
                if (overlay.itemUnlocked != null) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(DominiGlassPalette.GlassChip)
                            .border(1.2.dp, DominiGlassPalette.GoldFiligree, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = itemIconVector(overlay.itemUnlocked.iconType),
                            contentDescription = overlay.itemUnlocked.name,
                            tint = DominiGlassPalette.GoldTitle,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                } else if (overlay.title.contains("Fluff", ignoreCase = true)) {
                    FluffAvatarCanvas(
                        isGlowing = true,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            Text(
                text = overlay.body,
                style = MaterialTheme.typography.bodyLarge,
                color = DominiGlassPalette.IvoryBody
            )

            if (overlay.itemUnlocked?.clueText != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DominiGlassPalette.GlassClueParchment,
                    border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = overlay.itemUnlocked.clueText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = DominiGlassPalette.GoldTitle,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            if (overlay.quickUseItemId != null && overlay.quickUseHotspotId != null) {
                val itemName = FaradayStoryData.items[overlay.quickUseItemId]?.name ?: "Item"
                Button(
                    onClick = { onQuickUseItem(overlay.quickUseItemId, overlay.quickUseHotspotId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("quick_use_item_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DominiGlassPalette.EmeraldButton,
                        contentColor = Color.White
                    )
                ) {
                    Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Use $itemName Now!",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("message_close_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DominiGlassPalette.IvoryBody)
                ) {
                    Text(text = stringResource(R.string.action_close))
                }
            } else {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("message_close_button"),
                    shape = RoundedCornerShape(16.dp),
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
fun StoryChoiceDialog(
    event: StoryChoiceEvent,
    onSelectOption: (ChoiceId, StoryChoiceOption) -> Unit,
    onDismiss: () -> Unit
) {
    DominiBlendedDialogHost(
        onDismiss = onDismiss,
        cardTestTag = "story_choice_dialog",
        alignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(DominiGlassPalette.GlassChip)
                            .border(1.dp, DominiGlassPalette.GoldFiligree, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = DominiGlassPalette.GoldTitle,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = event.speakerName,
                            style = MaterialTheme.typography.titleLarge,
                            color = DominiGlassPalette.GoldTitle
                        )
                        Text(
                            text = event.speakerRole,
                            style = MaterialTheme.typography.labelSmall,
                            color = DominiGlassPalette.MistSubtext
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = DominiGlassPalette.MistSubtext
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DominiGlassPalette.GlassInnerPanel,
                border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = event.prompt,
                    style = MaterialTheme.typography.bodyLarge,
                    color = DominiGlassPalette.IvoryBody,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Text(
                text = "Guide Lyra's story choice:",
                style = MaterialTheme.typography.labelMedium,
                color = DominiGlassPalette.GoldTitle
            )

            event.options.forEachIndexed { idx, option ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (idx == 0) DominiGlassPalette.GlassChoicePrimary
                    else DominiGlassPalette.GlassChoiceSecondary,
                    border = BorderStroke(
                        width = 1.2.dp,
                        color = DominiGlassPalette.GoldFiligreeSoft
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectOption(event.id, option) }
                        .testTag("story_choice_option_${option.optionId}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = DominiGlassPalette.GoldTitle
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = option.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = DominiGlassPalette.IvoryBody.copy(alpha = 0.88f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = DominiGlassPalette.GoldTitle
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FluffHintDialog(
    hint: String,
    fluffMood: String,
    fluffRescued: Boolean,
    isSmartHouseIntro: Boolean = false,
    onDismiss: () -> Unit
) {
    val hideFluffSpoiler = isSmartHouseIntro || (fluffMood == "Chapter 1 Tip" && !fluffRescued)
    DominiBlendedDialogHost(
        onDismiss = onDismiss,
        cardTestTag = "fluff_hint_dialog",
        alignment = Alignment.BottomCenter,
        accentBorder = FestivePalette.WarmLanternGlow.copy(alpha = 0.78f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(DominiGlassPalette.GlassChip)
                        .border(1.2.dp, DominiGlassPalette.GoldFiligree, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (hideFluffSpoiler) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Story Hint",
                            tint = DominiGlassPalette.GoldTitle,
                            modifier = Modifier.size(28.dp)
                        )
                    } else {
                        FluffAvatarCanvas(
                            isGlowing = fluffRescued,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
                Column {
                    Surface(
                        shape = CircleShape,
                        color = DominiGlassPalette.GlassChip
                    ) {
                        Text(
                            text = if (hideFluffSpoiler) "Chapter 1 Tip" else "Mood: $fluffMood",
                            style = MaterialTheme.typography.labelSmall,
                            color = DominiGlassPalette.GoldTitle,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when {
                            hideFluffSpoiler -> "House Exploration Tip"
                            fluffRescued -> stringResource(R.string.fluff_hint_title)
                            else -> "A Shivering Sparkle Outside!"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = DominiGlassPalette.GoldTitle
                    )
                }
            }

            Text(
                text = hint,
                style = MaterialTheme.typography.bodyLarge,
                color = DominiGlassPalette.IvoryBody
            )

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("fluff_hint_close_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DominiGlassPalette.EmeraldButton,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = when {
                        hideFluffSpoiler -> "Show Me on Scene!"
                        fluffRescued -> "Good Buddy, Fluff!"
                        else -> "Let's Look!"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun ItemInspectDialog(
    item: InventoryItem,
    onDismiss: () -> Unit
) {
    DominiBlendedDialogHost(
        onDismiss = onDismiss,
        cardTestTag = "item_inspect_dialog",
        alignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(DominiGlassPalette.GlassChip)
                    .border(1.5.dp, DominiGlassPalette.GoldFiligree, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = itemIconVector(item.iconType),
                    contentDescription = item.name,
                    tint = DominiGlassPalette.GoldTitle,
                    modifier = Modifier.size(34.dp)
                )
            }

            Text(
                text = item.name,
                style = MaterialTheme.typography.headlineSmall,
                color = DominiGlassPalette.GoldTitle
            )

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = DominiGlassPalette.IvoryBody
            )

            if (item.clueText != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DominiGlassPalette.GlassClueParchment,
                    border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.clueText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = DominiGlassPalette.GoldTitle,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("item_inspect_close_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DominiGlassPalette.EmeraldButton,
                    contentColor = Color.White
                )
            ) {
                Text(text = stringResource(R.string.action_close))
            }
        }
    }
}

@Composable
fun VillageMapDialog(
    state: GameUiState,
    onOpenWorld: () -> Unit = {},
    onResumeStory: () -> Unit = {},
    onTravelToRoom: (RoomId) -> Unit,
    onDismiss: () -> Unit
) {
    DominiBlendedDialogHost(
        onDismiss = onDismiss,
        cardTestTag = "village_map_dialog",
        alignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = null,
                        tint = DominiGlassPalette.GoldTitle
                    )
                    Text(
                        text = stringResource(R.string.map_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = DominiGlassPalette.GoldTitle
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = DominiGlassPalette.MistSubtext
                    )
                }
            }

            if (state.gameMode == GameMode.FREE_EXPLORE) {
                Button(
                    onClick = onResumeStory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("map_resume_story_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB45309),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Resume Chapter 1 Story Mode",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (state.chapterOneState.clinicUnlocked) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF14532D).copy(alpha = 0.65f),
                    border = BorderStroke(1.2.dp, Color(0xFF6EE7B7)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "NEXT STORY DESTINATION UNLOCKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF6EE7B7),
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Dr. Arthur's Local Clinic",
                            style = MaterialTheme.typography.titleMedium,
                            color = DominiGlassPalette.IvoryBody
                        )
                        Text(
                            text = "Marked on the Faraday Falls Valley Map — Chapter 2 continues here!",
                            style = MaterialTheme.typography.bodySmall,
                            color = DominiGlassPalette.MistSubtext
                        )
                    }
                }
            }

            Button(
                onClick = onOpenWorld,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("map_open_world_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DominiGlassPalette.EmeraldButton,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Explore,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Walk Around Playable Town World",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            FaradayStoryData.rooms.forEach { room ->
                val unlocked = true
                val solved = room.puzzleType?.let { it in state.solvedPuzzles }
                    ?: (room.id in state.visitedRooms && room.id != state.currentRoomId)
                val isCurrent = room.id == state.currentRoomId

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = when {
                        isCurrent -> DominiGlassPalette.GlassChoiceSecondary
                        unlocked -> DominiGlassPalette.GlassInnerPanel
                        else -> DominiGlassPalette.GlassLockedCard
                    },
                    border = BorderStroke(
                        width = if (isCurrent) 1.8.dp else 1.dp,
                        color = if (isCurrent) DominiGlassPalette.GoldFiligree
                        else DominiGlassPalette.GoldFiligreeSoft
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = unlocked) { onTravelToRoom(room.id) }
                        .testTag("map_room_${room.id.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        solved -> DominiGlassPalette.EmeraldButton
                                        unlocked -> DominiGlassPalette.CrimsonButton
                                        else -> DominiGlassPalette.GlassBottom
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (solved) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Solved",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            } else if (!unlocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = DominiGlassPalette.MistSubtext.copy(alpha = 0.6f),
                                    modifier = Modifier.size(17.dp)
                                )
                            } else {
                                Text(
                                    text = "${room.number}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = room.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (unlocked) DominiGlassPalette.IvoryBody
                                else DominiGlassPalette.MistSubtext.copy(alpha = 0.55f)
                            )
                            Text(
                                text = if (unlocked) room.subtitle else "Complete the previous scene to unlock",
                                style = MaterialTheme.typography.bodySmall,
                                color = DominiGlassPalette.MistSubtext.copy(alpha = if (unlocked) 0.85f else 0.55f)
                            )
                        }
                        if (isCurrent) {
                            Surface(
                                shape = CircleShape,
                                color = DominiGlassPalette.GlassChip
                            ) {
                                Text(
                                    text = "Here",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DominiGlassPalette.GoldTitle,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoryJournalDialog(
    state: GameUiState,
    onOpenLabNotebook: () -> Unit = {},
    onReopenDialogue: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(if (state.gameMode == GameMode.STORY) 0 else 1) }

    DominiBlendedDialogHost(
        onDismiss = onDismiss,
        cardTestTag = "story_journal_dialog",
        alignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = DominiGlassPalette.GoldTitle
                )
                Text(
                    text = "Player Journal & House Manual",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = DominiGlassPalette.GoldTitle
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = DominiGlassPalette.MistSubtext
                )
            }
        }

        // Three-tab selector: House Manual, Story Log, and Reopenable Dialogues
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                onClick = { selectedTab = 0 },
                shape = RoundedCornerShape(12.dp),
                color = if (selectedTab == 0) DominiGlassPalette.EmeraldButton else DominiGlassPalette.GlassInnerPanel,
                border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .testTag("journal_tab_manual")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
                    Text(
                        text = "Manual (${state.chapterOneState.organizedManual.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == 0) Color.White else DominiGlassPalette.IvoryBody
                    )
                }
            }
            Surface(
                onClick = { selectedTab = 1 },
                shape = RoundedCornerShape(12.dp),
                color = if (selectedTab == 1) DominiGlassPalette.EmeraldButton else DominiGlassPalette.GlassInnerPanel,
                border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .testTag("journal_tab_story_log")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
                    Text(
                        text = "Story (${state.journal.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == 1) Color.White else DominiGlassPalette.IvoryBody
                    )
                }
            }
            Surface(
                onClick = { selectedTab = 2 },
                shape = RoundedCornerShape(12.dp),
                color = if (selectedTab == 2) DominiGlassPalette.EmeraldButton else DominiGlassPalette.GlassInnerPanel,
                border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .testTag("journal_tab_dialogues")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
                    Text(
                        text = "Dialogues (${state.dialogueHistory.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == 2) Color.White else DominiGlassPalette.IvoryBody
                    )
                }
            }
        }

        if (state.chapterOneState.notebookFound) {
            OutlinedButton(
                onClick = onOpenLabNotebook,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .testTag("journal_compare_notebook_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligree),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DominiGlassPalette.GoldTitle)
            ) {
                Text("Compare With Scientist's Chaotic Lab Notebook")
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    val entries = state.chapterOneState.organizedManual
                    if (entries.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DominiGlassPalette.GlassInnerPanel,
                                border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "As you test buttons, switches, and household contraptions, your clean, practical house instructions will be organized here — completely separate from the previous owner's chaotic Lab Notebook!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DominiGlassPalette.MistSubtext,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    } else {
                        items(entries) { entry ->
                            val badgeColor = when (entry.category) {
                                ManualEntryCategory.PRACTICAL -> Color(0xFF34D399)
                                ManualEntryCategory.OPTIONAL -> Color(0xFF7DD3FC)
                                ManualEntryCategory.WARNING -> Color(0xFFF87171)
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = DominiGlassPalette.GlassInnerPanel,
                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = entry.room.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DominiGlassPalette.GoldTitle
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = badgeColor.copy(alpha = 0.18f)
                                        ) {
                                            Text(
                                                text = entry.category.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = badgeColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = entry.controlName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = DominiGlassPalette.IvoryBody
                                    )
                                    Text(
                                        text = entry.instruction,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DominiGlassPalette.MistSubtext
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    items(state.journal.reversed()) { entry ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (entry.isChoice) DominiGlassPalette.GlassChoiceSecondary
                            else DominiGlassPalette.GlassInnerPanel,
                            border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = entry.roomTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DominiGlassPalette.GoldTitle
                                )
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DominiGlassPalette.IvoryBody
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = entry.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DominiGlassPalette.MistSubtext
                                )
                            }
                        }
                    }
                }

                else -> {
                    val entries = state.dialogueHistory.reversed()
                    if (entries.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DominiGlassPalette.GlassInnerPanel,
                                border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Completed character conversations and discoveries are saved here automatically so you can dismiss them freely and revisit them anytime.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DominiGlassPalette.MistSubtext,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    } else {
                        items(entries, key = { it.id }) { entry ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = DominiGlassPalette.GlassInnerPanel,
                                border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligreeSoft),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = entry.roomTitle.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DominiGlassPalette.GoldTitle
                                    )
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = DominiGlassPalette.IvoryBody
                                    )
                                    entry.beats.firstOrNull()?.let { firstBeat ->
                                        Text(
                                            text = firstBeat.text,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DominiGlassPalette.MistSubtext,
                                            maxLines = 2
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onReopenDialogue(entry.id) },
                                        modifier = Modifier
                                            .heightIn(min = 40.dp)
                                            .testTag("journal_reopen_dialogue_${entry.id}"),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, DominiGlassPalette.GoldFiligree),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DominiGlassPalette.GoldTitle)
                                    ) {
                                        Text(
                                            text = "Reopen Dialogue (${entry.beats.size} ${if (entry.beats.size == 1) "line" else "lines"})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
