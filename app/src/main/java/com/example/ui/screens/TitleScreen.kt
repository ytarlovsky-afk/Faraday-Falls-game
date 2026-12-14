package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.DominiPortraitShell
import com.example.ui.components.FairyLightsGarland
import com.example.ui.components.FluffAvatarCanvas
import com.example.ui.components.SnowfallOverlay
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassLight
import com.example.ui.theme.BrassMid
import com.example.ui.theme.ChampagneText
import com.example.ui.theme.CreamMutedText
import com.example.ui.theme.EvergreenPine
import com.example.ui.theme.FestivePalette
import com.example.ui.theme.ParchmentEdge
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentMid
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.SlateMid
import com.example.ui.theme.SlateSlotFill
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodMid

@Composable
fun TitleScreen(
    hasProgress: Boolean,
    savedRoomTitle: String = "",
    quarkEnergy: Int = 60,
    solvedPuzzlesCount: Int = 0,
    expressHighScore: Int = 0,
    onExploreWorld: () -> Unit = {},
    onStartNew: () -> Unit,
    onContinue: () -> Unit,
    onToggleOrientation: () -> Unit = {}
) {
    DominiPortraitShell {
        SnowfallOverlay(flakeCount = 26, includeGoldenSparks = true)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val isLandscape = maxWidth > maxHeight

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left column: Brass-framed Sterling Smart House Hero Artwork
                    Box(
                        modifier = Modifier
                            .weight(1.15f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.5.dp, BrassMid, RoundedCornerShape(16.dp))
                            .background(WoodDark)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_world_faraday_map),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                WoodDark.copy(alpha = 0f),
                                                WoodDark.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "Playable Town World & Story • Chapters 1–15",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Right column: Title, parchment synopsis, and action buttons
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = ChampagneText,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.title_subtitle),
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassLight,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SlateMid)
                                .border(1.4.dp, BrassMid, RoundedCornerShape(12.dp))
                                .padding(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        Brush.radialGradient(listOf(ParchmentLight, ParchmentMid, ParchmentEdge))
                                    )
                                    .border(1.dp, BrassDark.copy(alpha = 0.7f), RoundedCornerShape(9.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Roam snowy Faraday Falls with Lyra & Fluff! Walk between the Sterling Smart House, Kids' Wing tunnel, Tilly's Rising Spoon, Tom's Apothecary, The Gravy Train, and the Secret Basement Lab.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = ParchmentInk,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        TitleActionButtons(
                            hasProgress = hasProgress,
                            savedRoomTitle = savedRoomTitle,
                            quarkEnergy = quarkEnergy,
                            solvedPuzzlesCount = solvedPuzzlesCount,
                            expressHighScore = expressHighScore,
                            onExploreWorld = onExploreWorld,
                            onStartNew = onStartNew,
                            onContinue = onContinue
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    FairyLightsGarland(bulbCount = 9)

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        shape = CircleShape,
                        color = SlateDeep,
                        border = BorderStroke(1.2.dp, BrassMid)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FluffAvatarCanvas(
                                isGlowing = true,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.title_tagline),
                                style = MaterialTheme.typography.labelMedium,
                                color = BrassLight
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displayMedium,
                        color = ChampagneText,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = stringResource(R.string.title_subtitle),
                        style = MaterialTheme.typography.titleLarge,
                        color = BrassLight,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Brass-framed Sterling Smart House Hero Portrait
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.5.dp, BrassMid, RoundedCornerShape(16.dp))
                            .background(WoodDark)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_world_faraday_map),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                WoodDark.copy(alpha = 0f),
                                                WoodDark.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "Playable Town World & Story • Chapters 1–15",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Antique Parchment Story Plaque inside Dark Slate Matting
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SlateMid)
                            .border(1.5.dp, BrassMid, RoundedCornerShape(14.dp))
                            .padding(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.radialGradient(listOf(ParchmentLight, ParchmentMid, ParchmentEdge))
                                )
                                .border(1.dp, BrassDark.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Walk freely through snowy Faraday Falls with Lyra & Fluff! Step inside the twin-turret Sterling Smart House, crawl Zoey's 25-ft secret tunnel, bake at The Rising Spoon, mix two-rock salve at Tom's Apothecary, and uncover the glowing bedrock secret.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = ParchmentInk,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FeaturePillCard(
                            icon = Icons.Rounded.Explore,
                            label = "Playable Town",
                            modifier = Modifier.weight(1f)
                        )
                        FeaturePillCard(
                            icon = Icons.Rounded.Search,
                            label = "Book Scenes",
                            modifier = Modifier.weight(1f)
                        )
                        FeaturePillCard(
                            icon = Icons.Rounded.Extension,
                            label = "Cozy Puzzles",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TitleActionButtons(
                        hasProgress = hasProgress,
                        savedRoomTitle = savedRoomTitle,
                        quarkEnergy = quarkEnergy,
                        solvedPuzzlesCount = solvedPuzzlesCount,
                        expressHighScore = expressHighScore,
                        onExploreWorld = onExploreWorld,
                        onStartNew = onStartNew,
                        onContinue = onContinue
                    )
                }
            }

            // Corner Rotate button so players can switch between Portrait and Landscape right on the Title Screen
            Surface(
                shape = CircleShape,
                color = SlateDeep.copy(alpha = 0.9f),
                border = BorderStroke(1.2.dp, BrassMid),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(44.dp)
            ) {
                IconButton(
                    onClick = onToggleOrientation,
                    modifier = Modifier.testTag("title_toggle_orientation_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ScreenRotation,
                        contentDescription = if (isLandscape) "Switch to Portrait" else "Switch to Landscape",
                        tint = BrassLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TitleActionButtons(
    hasProgress: Boolean,
    savedRoomTitle: String,
    quarkEnergy: Int,
    solvedPuzzlesCount: Int,
    expressHighScore: Int,
    onExploreWorld: () -> Unit,
    onStartNew: () -> Unit,
    onContinue: () -> Unit
) {
    if (hasProgress) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SlateDeep.copy(alpha = 0.92f),
            border = BorderStroke(1.2.dp, BrassMid),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("saved_progress_summary")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (savedRoomTitle.isNotBlank()) {
                    Text(
                        text = "Saved Progress: $savedRoomTitle",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrassLight,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = "Quark $quarkEnergy% • $solvedPuzzlesCount/6 Puzzles • Express Best: $expressHighScore",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneText,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("continue_adventure_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EvergreenPine,
                contentColor = ChampagneText
            ),
            border = BorderStroke(2.dp, BrassLight),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = FestivePalette.WarmLanternGlow,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "Continue",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    Button(
        onClick = onExploreWorld,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("explore_world_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (hasProgress) SlateDeep else EvergreenPine,
            contentColor = ChampagneText
        ),
        border = BorderStroke(if (hasProgress) 1.5.dp else 2.dp, BrassLight),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Explore,
            contentDescription = null,
            tint = FestivePalette.WarmLanternGlow,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = stringResource(R.string.action_explore_world),
            style = MaterialTheme.typography.labelLarge
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Button(
        onClick = onStartNew,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("begin_adventure_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = WoodMid,
            contentColor = ChampagneText
        ),
        border = BorderStroke(1.8.dp, BrassLight),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = FestivePalette.WarmLanternGlow,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = if (hasProgress) "New Game" else stringResource(R.string.action_begin_adventure),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun FeaturePillCard(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SlateSlotFill,
        border = BorderStroke(1.2.dp, BrassMid.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(WoodDark)
                    .border(1.dp, BrassMid, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrassLight,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CreamMutedText,
                textAlign = TextAlign.Center
            )
        }
    }
}
