package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChoiceId
import com.example.model.GameUiState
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
import com.example.ui.theme.ParchmentEdge
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentMid
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.SlateMid
import com.example.ui.theme.SlateSlotFill

@Composable
fun FinaleScreen(
    state: GameUiState,
    earnedTitle: String,
    onExploreWorld: () -> Unit = {},
    onPlayAgain: () -> Unit
) {
    BackHandler {
        onPlayAgain()
    }

    val houseSnippet = state.choicesMade[ChoiceId.SMART_HOUSE_SCIENCE]?.finaleSnippet
        ?: "the Sterlings finally tamed every quirky button inside The Benevolent Overlord"
    val bakerySnippet = state.choicesMade[ChoiceId.RISING_SPOON_BAKE]?.finaleSnippet
        ?: "Tilly passed out warm treats from her opinionated oven to cheering neighbors"
    val trainSnippet = state.choicesMade[ChoiceId.GRAVY_TRAIN_TEST]?.finaleSnippet
        ?: "Walt's global locomotives and Sylvie's kitchen hummed in effortless holiday rhythm"
    val labSnippet = state.choicesMade[ChoiceId.THINK_TANK_SECRET]?.finaleSnippet
        ?: "Lyra and Finn celebrated their gentle new discovery in the secret basement lab"
    val toastSnippet = state.choicesMade[ChoiceId.MAIN_STREET_TOAST]?.finaleSnippet
        ?: "the whole town raised cocoa mugs to welcome the Sterlings home"

    val personalizedStory = "As the three resonant rings clicked onto the North Star, Fluff poked his snowy head out of Lyra's coat pocket and let out a radiant, sapphire-bright purr! " +
        "Across snowy Faraday Falls, every flickering streetlamp and cottage window glowed crisp and steady—back on the heated driveway, $houseSnippet. " +
        "Down on Main Street, $bakerySnippet, while $trainSnippet. " +
        "Beside the towering Christmas tree, $labSnippet—and as Zoey laughed with Rose and Lily and Ayla clapped and pointed \"Tars!\" at the shining sky, $toastSnippet. " +
        "Forty moving boxes could wait one more night—the Sterlings were home in Faraday Falls!"

    DominiPortraitShell {
        SnowfallOverlay(flakeCount = 34, includeGoldenSparks = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FairyLightsGarland(bulbCount = 10)
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = CircleShape,
                color = SlateDeep,
                border = BorderStroke(1.5.dp, BrassMid)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FluffAvatarCanvas(
                        isGlowing = true,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = earnedTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = BrassLight
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.celebration_title),
                style = MaterialTheme.typography.displaySmall,
                color = ChampagneText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.5.dp, BrassMid, RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_room_main_street_faraday),
                    contentDescription = stringResource(R.string.celebration_title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Antique Parchment Epilogue Plaque
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateMid)
                    .border(1.5.dp, BrassMid, RoundedCornerShape(14.dp))
                    .padding(6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.radialGradient(listOf(ParchmentLight, ParchmentMid, ParchmentEdge))
                        )
                        .border(1.dp, BrassDark.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = BrassDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.celebration_subtitle),
                            style = MaterialTheme.typography.titleMedium,
                            color = ParchmentInk
                        )
                    }
                    Text(
                        text = personalizedStory,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatBadgeCard(
                    value = "${state.solvedPuzzles.size}/6",
                    label = "Puzzles",
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    value = "${state.worldMapState.discoveredSpots.size}/5",
                    label = "Town Spots",
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    value = "${state.choicesMade.size}",
                    label = "Choices",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onExploreWorld,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("finale_explore_world_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SlateDeep,
                    contentColor = ChampagneText
                ),
                border = BorderStroke(1.5.dp, BrassLight)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Explore,
                    contentDescription = null,
                    tint = BrassLight,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.action_explore_world),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("play_again_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EvergreenPine,
                    contentColor = ChampagneText
                ),
                border = BorderStroke(1.5.dp, BrassLight)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.action_play_again),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun StatBadgeCard(
    value: String,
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
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = BrassLight,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneText
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CreamMutedText
            )
        }
    }
}
