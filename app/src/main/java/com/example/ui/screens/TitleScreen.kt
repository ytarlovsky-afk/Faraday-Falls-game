package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PuzzleType
import com.example.model.RoomId
import com.example.ui.components.SnowfallOverlay
import com.example.ui.theme.WinterLandingPalette

private enum class TitleModalState { NONE, BOOK_READER, PUZZLE_HUB }

@Composable
fun TitleScreen(
    hasProgress: Boolean,
    savedRoomTitle: String = "",
    quarkEnergy: Int = 60,
    solvedPuzzlesCount: Int = 0,
    solvedPuzzles: Set<PuzzleType> = emptySet(),
    expressHighScore: Int = 0,
    onExploreWorld: () -> Unit = {},
    onStartNew: () -> Unit,
    onContinue: () -> Unit,
    onJumpToRoom: (RoomId) -> Unit = {},
    onOpenPuzzle: (RoomId, PuzzleType?) -> Unit = { roomId, _ -> onJumpToRoom(roomId) },
    onQuickPlayExpress: () -> Unit = {},
    onToggleOrientation: () -> Unit = {}
) {
    var activeModal by rememberSaveable { mutableStateOf(TitleModalState.NONE) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        WinterLandingPalette.MidnightHorizon,
                        WinterLandingPalette.MidnightBg,
                        WinterLandingPalette.MidnightDeep
                    )
                )
            )
    ) {
        // Subtle falling snow particles behind the header and layout
        SnowfallOverlay(
            flakeCount = 30,
            includeGoldenSparks = false
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val isWide = maxWidth >= 680.dp || maxWidth > maxHeight

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Bar: Interactive Chapter Badge + Screen Rotation Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 880.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { activeModal = TitleModalState.BOOK_READER },
                        shape = RoundedCornerShape(50),
                        color = WinterLandingPalette.SlateGlass.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, WinterLandingPalette.LanternAmber.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("title_chapters_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = WinterLandingPalette.LanternAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "CHAPTERS 1–15 • WINTER MYSTERY",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = WinterLandingPalette.LanternAmberSoft,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleOrientation,
                        shape = RoundedCornerShape(14.dp),
                        color = WinterLandingPalette.SlateGlass.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, WinterLandingPalette.SlateBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("title_rotate_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ScreenRotation,
                                contentDescription = "Switch Portrait or Landscape orientation",
                                tint = WinterLandingPalette.SnowWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Cleanly Framed Town Artwork Hero Card at Top (Interactive -> Valley Map)
                TownArtworkHeroCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 880.dp),
                    onClick = onExploreWorld
                )

                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 880.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        FeatureDeckGlassCard(
                            solvedPuzzlesCount = solvedPuzzlesCount,
                            onPlayableTown = onExploreWorld,
                            onBookScenes = { activeModal = TitleModalState.BOOK_READER },
                            onCozyPuzzles = { activeModal = TitleModalState.PUZZLE_HUB },
                            modifier = Modifier.weight(1.12f)
                        )
                        ActionButtonsGlassCard(
                            hasProgress = hasProgress,
                            savedRoomTitle = savedRoomTitle,
                            quarkEnergy = quarkEnergy,
                            solvedPuzzlesCount = solvedPuzzlesCount,
                            expressHighScore = expressHighScore,
                            onContinue = onContinue,
                            onStartNew = onStartNew,
                            onExploreWorld = onExploreWorld,
                            onQuickPlayExpress = onQuickPlayExpress,
                            modifier = Modifier.weight(0.88f)
                        )
                    }
                } else {
                    FeatureDeckGlassCard(
                        solvedPuzzlesCount = solvedPuzzlesCount,
                        onPlayableTown = onExploreWorld,
                        onBookScenes = { activeModal = TitleModalState.BOOK_READER },
                        onCozyPuzzles = { activeModal = TitleModalState.PUZZLE_HUB },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    )
                    ActionButtonsGlassCard(
                        hasProgress = hasProgress,
                        savedRoomTitle = savedRoomTitle,
                        quarkEnergy = quarkEnergy,
                        solvedPuzzlesCount = solvedPuzzlesCount,
                        expressHighScore = expressHighScore,
                        onContinue = onContinue,
                        onStartNew = onStartNew,
                        onExploreWorld = onExploreWorld,
                        onQuickPlayExpress = onQuickPlayExpress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    when (activeModal) {
        TitleModalState.BOOK_READER -> BookScenesReaderDialog(
            onDismiss = { activeModal = TitleModalState.NONE },
            onVisitRoom = onJumpToRoom
        )

        TitleModalState.PUZZLE_HUB -> CozyPuzzleSelectorDialog(
            solvedPuzzles = solvedPuzzles,
            expressHighScore = expressHighScore,
            onDismiss = { activeModal = TitleModalState.NONE },
            onLaunchPuzzle = { entry ->
                when (entry.mode) {
                    CozyPuzzleMode.EXPRESS -> onQuickPlayExpress()
                    CozyPuzzleMode.PUZZLE -> onOpenPuzzle(entry.roomId, entry.puzzleType)
                    CozyPuzzleMode.ROOM -> onJumpToRoom(entry.roomId)
                }
            }
        )

        TitleModalState.NONE -> Unit
    }
}

@Composable
private fun TownArtworkHeroCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = WinterLandingPalette.SlateGlass,
        border = BorderStroke(1.5.dp, WinterLandingPalette.LanternAmber.copy(alpha = 0.5f)),
        shadowElevation = 12.dp,
        modifier = modifier.testTag("title_hero_artwork_button")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .heightIn(max = 260.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_world_faraday_map),
                contentDescription = "Illustrated snow-covered Faraday Falls valley town map",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to WinterLandingPalette.MidnightBg.copy(alpha = 0.08f),
                                0.48f to WinterLandingPalette.MidnightBg.copy(alpha = 0.28f),
                                1.0f to WinterLandingPalette.MidnightBg.copy(alpha = 0.92f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = WinterLandingPalette.SnowWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "A Cozy Winter Hidden-Object & Clockwork Mystery",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = WinterLandingPalette.LanternAmberSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = WinterLandingPalette.MidnightBg.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, WinterLandingPalette.LanternAmber.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = WinterLandingPalette.LanternAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Town Map",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = WinterLandingPalette.SnowWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureDeckGlassCard(
    solvedPuzzlesCount: Int,
    onPlayableTown: () -> Unit,
    onBookScenes: () -> Unit,
    onCozyPuzzles: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = WinterLandingPalette.SlateGlass.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, WinterLandingPalette.SlateBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Explore the snow-lit valley of Faraday Falls. Browse all 15 illustrated story chapters, tame quirky smart-house contraptions, and serve world dishes aboard the Whistle-Stop Express.",
                style = MaterialTheme.typography.bodySmall,
                color = WinterLandingPalette.FrostMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InteractiveFeatureCard(
                    icon = Icons.Rounded.Explore,
                    title = "Playable Town",
                    subtitle = "13 snowy landmarks",
                    tag = "feature_card_playable_town",
                    onClick = onPlayableTown,
                    modifier = Modifier.weight(1f)
                )
                InteractiveFeatureCard(
                    icon = Icons.Rounded.MenuBook,
                    title = "Book Scenes",
                    subtitle = "Chapters 1–15",
                    tag = "feature_card_book_scenes",
                    onClick = onBookScenes,
                    modifier = Modifier.weight(1f)
                )
                InteractiveFeatureCard(
                    icon = Icons.Rounded.Extension,
                    title = "Cozy Puzzles",
                    subtitle = "$solvedPuzzlesCount/6 + trains",
                    tag = "feature_card_cozy_puzzles",
                    onClick = onCozyPuzzles,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun InteractiveFeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = WinterLandingPalette.SlateCardDark,
        border = BorderStroke(1.dp, WinterLandingPalette.SlateBorder),
        modifier = modifier
            .heightIn(min = 96.dp)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(WinterLandingPalette.LanternAmber.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = WinterLandingPalette.LanternAmber,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = WinterLandingPalette.SnowWhite,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = WinterLandingPalette.FrostSubtle,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ActionButtonsGlassCard(
    hasProgress: Boolean,
    savedRoomTitle: String,
    quarkEnergy: Int,
    solvedPuzzlesCount: Int,
    expressHighScore: Int,
    onContinue: () -> Unit,
    onStartNew: () -> Unit,
    onExploreWorld: () -> Unit,
    onQuickPlayExpress: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = WinterLandingPalette.SlateGlass.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, WinterLandingPalette.SlateBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (hasProgress) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WinterLandingPalette.MidnightBg.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, WinterLandingPalette.LanternAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (savedRoomTitle.isNotBlank()) "Saved at $savedRoomTitle" else "Saved Adventure Ready",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = WinterLandingPalette.LanternAmberSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Quark $quarkEnergy% • $solvedPuzzlesCount/6 Puzzles • Express Best $expressHighScore",
                            style = MaterialTheme.typography.labelSmall,
                            color = WinterLandingPalette.FrostMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WinterLandingPalette.EvergreenPrimary,
                        contentColor = WinterLandingPalette.SnowWhite
                    ),
                    border = BorderStroke(1.dp, WinterLandingPalette.EvergreenMintBorder.copy(alpha = 0.7f)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("continue_adventure_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Continue Adventure",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onStartNew,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, WinterLandingPalette.SlateBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = WinterLandingPalette.MidnightBg.copy(alpha = 0.78f),
                            contentColor = WinterLandingPalette.SnowWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("new_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = WinterLandingPalette.LanternAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "New Game",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onExploreWorld,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, WinterLandingPalette.EvergreenPrimary.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = WinterLandingPalette.EvergreenPrimary.copy(alpha = 0.16f),
                            contentColor = WinterLandingPalette.SnowWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("explore_world_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = WinterLandingPalette.EvergreenMintBorder,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Town Map",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Button(
                    onClick = onStartNew,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WinterLandingPalette.EvergreenPrimary,
                        contentColor = WinterLandingPalette.SnowWhite
                    ),
                    border = BorderStroke(1.dp, WinterLandingPalette.EvergreenMintBorder.copy(alpha = 0.7f)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("new_game_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "New Game",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedButton(
                    onClick = onExploreWorld,
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, WinterLandingPalette.EvergreenPrimary.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = WinterLandingPalette.EvergreenPrimary.copy(alpha = 0.16f),
                        contentColor = WinterLandingPalette.SnowWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("explore_world_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = WinterLandingPalette.EvergreenMintBorder,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Explore Valley Map",
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            OutlinedButton(
                onClick = onQuickPlayExpress,
                shape = RoundedCornerShape(13.dp),
                border = BorderStroke(1.dp, WinterLandingPalette.LanternAmber.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = WinterLandingPalette.MidnightBg.copy(alpha = 0.78f),
                    contentColor = WinterLandingPalette.SnowWhite
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("quick_play_express_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Train,
                    contentDescription = null,
                    tint = WinterLandingPalette.LanternAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (expressHighScore > 0) "Whistle-Stop Express • Best $expressHighScore" else "Whistle-Stop Express",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
