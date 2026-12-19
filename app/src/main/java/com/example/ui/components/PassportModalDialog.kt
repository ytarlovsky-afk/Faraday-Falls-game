package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.HouseMiniGameType
import com.example.model.PassportBadgeId
import com.example.model.PassportStampId
import com.example.ui.theme.BrassLight
import com.example.ui.theme.BrassMid
import com.example.ui.theme.ChampagneText
import com.example.ui.theme.CreamMutedText
import com.example.ui.theme.EvergreenPine
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.WoodDark

@Composable
fun ExplorerPassportDialog(
    unlockedStamps: Set<PassportStampId>,
    unlockedBadges: Set<PassportBadgeId>,
    houseBestScores: Map<HouseMiniGameType, Int>,
    expressHighScore: Int,
    onLaunchMiniGame: (HouseMiniGameType) -> Unit,
    onLaunchExpress: () -> Unit,
    onDismiss: () -> Unit
) {
    val totalStamps = PassportStampId.entries.size
    val collectedCount = unlockedStamps.size

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xC0080D16))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SlateDeep,
                border = BorderStroke(1.8.dp, BrassLight),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .heightIn(max = 760.dp)
                    .testTag("explorer_passport_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(WoodDark, SlateDeep, Color(0xFF0E1624))
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Faraday Falls Explorer's Passport",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = ChampagneText
                            )
                            Text(
                                text = "$collectedCount/$totalStamps Stamps • ${unlockedBadges.size}/${PassportBadgeId.entries.size} Badges Earned",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassLight
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_passport_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Explorer Passport",
                                tint = ChampagneText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Overall Stamp Progress Bar
                    LinearProgressIndicator(
                        progress = { collectedCount.toFloat() / totalStamps.toFloat() },
                        color = BrassLight,
                        trackColor = SlateCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Town & Smart House Stamps",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = BrassLight
                        )

                        PassportStampId.entries.forEach { stamp ->
                            val score = if (stamp.isExpress) {
                                expressHighScore
                            } else {
                                stamp.miniGameType?.let { houseBestScores[it] } ?: 0
                            }
                            val stamped = stamp in unlockedStamps || score > 0
                            val stars = stamp.starCountFor(score, stamped)
                            PassportStampRowCard(
                                stamp = stamp,
                                stamped = stamped,
                                score = score,
                                stars = stars,
                                onPlay = {
                                    onDismiss()
                                    if (stamp.isExpress) {
                                        onLaunchExpress()
                                    } else {
                                        stamp.miniGameType?.let(onLaunchMiniGame)
                                    }
                                }
                            )
                        }

                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Collectible Milestone Badges",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = BrassLight
                        )

                        PassportBadgeId.entries.forEach { badge ->
                            val earned = badge in unlockedBadges
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (earned) EvergreenPine else SlateCard.copy(alpha = 0.72f),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (earned) BrassLight else BrassMid.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("passport_badge_${badge.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (earned) badge.iconEmoji else "🔒",
                                        fontSize = 22.sp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = badge.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (earned) ChampagneText else CreamMutedText
                                        )
                                        Text(
                                            text = badge.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (earned) Color(0xFFC8E6C9) else CreamMutedText.copy(alpha = 0.75f)
                                        )
                                    }
                                    if (earned) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = "Unlocked",
                                            tint = BrassLight,
                                            modifier = Modifier.size(18.dp)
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

@Composable
private fun PassportStampRowCard(
    stamp: PassportStampId,
    stamped: Boolean,
    score: Int,
    stars: Int,
    onPlay: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (stamped) WoodDark else SlateCard.copy(alpha = 0.78f),
        border = BorderStroke(
            1.2.dp,
            if (stamped) BrassLight else BrassMid.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("passport_stamp_${stamp.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (stamped) EvergreenPine else SlateDeep),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stamp.iconEmoji,
                    fontSize = 22.sp
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stamp.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ChampagneText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${stamp.locationLabel} • ${stamp.subtitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CreamMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(3) { idx ->
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (idx < stars) BrassLight else CreamMutedText.copy(alpha = 0.28f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (stamped) {
                            if (stamp.isExpress) "Best: $score orders" else "Best: $score pts"
                        } else {
                            "Unstamped"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (stamped) Color(0xFF81C784) else CreamMutedText
                    )
                }
            }
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassLight,
                    contentColor = ParchmentInk
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("passport_play_${stamp.name.lowercase()}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play ${stamp.title}",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(2.dp))
                Text("Play", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
