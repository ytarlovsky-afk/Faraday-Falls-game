package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.HouseMiniGameType
import com.example.ui.theme.BrassLight
import com.example.ui.theme.BrassMid
import com.example.ui.theme.ChampagneText
import com.example.ui.theme.CreamMutedText
import com.example.ui.theme.EvergreenPine
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodHighlight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun HouseMiniGameDialogHost(
    gameType: HouseMiniGameType,
    bestScore: Int,
    onRecordScore: (HouseMiniGameType, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var liveScore by remember(gameType) { mutableIntStateOf(0) }
    var sessionBest by remember(gameType, bestScore) { mutableIntStateOf(bestScore) }

    val reportScore: (Int, Boolean) -> Unit = { newScore, commit ->
        liveScore = newScore
        if (newScore > sessionBest) {
            sessionBest = newScore
        }
        if (commit && newScore > 0) {
            onRecordScore(gameType, newScore)
        }
    }

    Dialog(
        onDismissRequest = {
            if (liveScore > 0) onRecordScore(gameType, liveScore)
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8080D16))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SlateDeep,
                border = BorderStroke(1.8.dp, BrassMid),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .heightIn(max = 760.dp)
                    .testTag("house_minigame_dialog_${gameType.name.lowercase()}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(WoodDark, SlateDeep, Color(0xFF101828))
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header with Title, Score, Personal Best, and 48dp accessible Close button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = gameType.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = ChampagneText
                            )
                            Text(
                                text = "${gameType.locationLabel} • Cozy & Untimed",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassLight
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ScorePillBadge(
                                label = "Score",
                                value = liveScore.toString(),
                                accent = BrassLight,
                                tag = "house_minigame_score"
                            )
                            ScorePillBadge(
                                label = "Best",
                                value = sessionBest.toString(),
                                accent = Color(0xFF81C784),
                                tag = "house_minigame_best"
                            )
                            IconButton(
                                onClick = {
                                    if (liveScore > 0) onRecordScore(gameType, liveScore)
                                    onDismiss()
                                },
                                modifier = Modifier.testTag("close_house_minigame_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close ${gameType.title}",
                                    tint = ChampagneText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    when (gameType) {
                        HouseMiniGameType.PANTRY_DASH -> PantryDashGameContent(
                            bestScore = sessionBest,
                            onScoreChanged = { score, finished -> reportScore(score, finished) },
                            onExit = {
                                if (liveScore > 0) onRecordScore(gameType, liveScore)
                                onDismiss()
                            }
                        )

                        HouseMiniGameType.SLEDDING_RUN -> SleddingRunGameContent(
                            bestScore = sessionBest,
                            onScoreChanged = { score, finished -> reportScore(score, finished) },
                            onExit = {
                                if (liveScore > 0) onRecordScore(gameType, liveScore)
                                onDismiss()
                            }
                        )

                        HouseMiniGameType.BUBBLE_POP -> BubblePopGameContent(
                            bestScore = sessionBest,
                            onScoreChanged = { score, finished -> reportScore(score, finished) },
                            onExit = {
                                if (liveScore > 0) onRecordScore(gameType, liveScore)
                                onDismiss()
                            }
                        )

                        HouseMiniGameType.CONSTELLATION_CONNECT -> ConstellationConnectGameContent(
                            bestScore = sessionBest,
                            onScoreChanged = { score, finished -> reportScore(score, finished) },
                            onExit = {
                                if (liveScore > 0) onRecordScore(gameType, liveScore)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ScorePillBadge(
    label: String,
    value: String,
    accent: Color,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0E1729),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier.testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = CreamMutedText
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
        }
    }
}

// =========================================================================
// 1. KITCHEN ROTATING PANTRY INGREDIENT DASH (Cozy & Untimed)
// =========================================================================

private data class PantryShelf(
    val title: String,
    val subtitle: String,
    val accent: Color,
    val items: List<Pair<String, String>> // emoji to name
)

private data class CozyRecipe(
    val title: String,
    val storyNote: String,
    val ingredients: List<String>
)

private val pantryShelves = listOf(
    PantryShelf(
        title = "Warm Drinks & Spices",
        subtitle = "Shelf 1 of 6 • Brass Rack A",
        accent = Color(0xFFFFB74D),
        items = listOf("🍫" to "Cocoa Powder", "🌿" to "Cinnamon Stick", "🌰" to "Nutmeg")
    ),
    PantryShelf(
        title = "Sweet Syrups & Honey",
        subtitle = "Shelf 2 of 6 • Brass Rack B",
        accent = Color(0xFFFFD54F),
        items = listOf("🍯" to "Crystallized Honey", "🍁" to "Maple Syrup", "🌼" to "Vanilla Bean")
    ),
    PantryShelf(
        title = "Baking & Pancakes",
        subtitle = "Shelf 3 of 6 • Brass Rack C",
        accent = Color(0xFFE6A756),
        items = listOf("🥞" to "Pancake Flour", "🧁" to "Brown Sugar", "🌾" to "Rolled Oats")
    ),
    PantryShelf(
        title = "Finn's Coffee & Tea Vault",
        subtitle = "Shelf 4 of 6 • Brass Rack D",
        accent = Color(0xFFBC8F6A),
        items = listOf("☕" to "Coffee Beans", "🍵" to "Peppermint Tea", "✨" to "Cardamom")
    ),
    PantryShelf(
        title = "Cozy Toppings",
        subtitle = "Shelf 5 of 6 • Brass Rack E",
        accent = Color(0xFFF48FB1),
        items = listOf("☁️" to "Marshmallows", "🍦" to "Whipped Cream", "🍪" to "Ginger Snaps")
    ),
    PantryShelf(
        title = "Chilled Dairy & Fruit",
        subtitle = "Shelf 6 of 6 • Brass Rack F",
        accent = Color(0xFF81D4FA),
        items = listOf("🫐" to "Wild Blueberries", "🧈" to "Sweet Butter", "🥛" to "Mountain Cream")
    )
)

private val sterlingRecipes = listOf(
    CozyRecipe(
        title = "Snow-Day Cinnamon Cocoa",
        storyNote = "Warm mugs for Zoey & Ayla after sledding!",
        ingredients = listOf("Cocoa Powder", "Marshmallows", "Cinnamon Stick")
    ),
    CozyRecipe(
        title = "Finn's Fractional Coffee",
        storyNote = "Distilled to scientific perfection—no pudding required.",
        ingredients = listOf("Coffee Beans", "Crystallized Honey", "Mountain Cream")
    ),
    CozyRecipe(
        title = "Starlight Blueberry Pancakes",
        storyNote = "Plate them fast before the dining table gets hungry!",
        ingredients = listOf("Pancake Flour", "Wild Blueberries", "Maple Syrup")
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PantryDashGameContent(
    bestScore: Int,
    onScoreChanged: (Int, Boolean) -> Unit,
    onExit: () -> Unit
) {
    var recipeIndex by remember { mutableIntStateOf(0) }
    var shelfIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var spinsThisRecipe by remember { mutableIntStateOf(0) }
    var roundFinished by remember { mutableStateOf(false) }
    var statusNote by remember {
        mutableStateOf("Spin the brass carousel and tap ingredients matching the recipe card!")
    }
    val collected = remember { mutableStateListOf<String>() }

    val currentRecipe = sterlingRecipes[recipeIndex.coerceIn(0, sterlingRecipes.lastIndex)]
    val currentShelf = pantryShelves[shelfIndex]

    fun resetRound() {
        recipeIndex = 0
        shelfIndex = 0
        score = 0
        streak = 0
        spinsThisRecipe = 0
        roundFinished = false
        collected.clear()
        statusNote = "Spin the brass carousel and tap ingredients matching the recipe card!"
        onScoreChanged(0, false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (roundFinished) {
            HouseGameSummaryCard(
                headline = "Dinner Served Before the Table Ate It!",
                detail = "All 3 Sterling family recipes plated smoothly—even The Benevolent Overlord is humming in approval.",
                score = score,
                bestScore = maxOf(bestScore, score),
                onPlayAgain = ::resetRound,
                onExit = onExit
            )
            return@Column
        }

        // Recipe Order Parchment Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF282018),
            border = BorderStroke(1.4.dp, BrassMid),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recipe ${recipeIndex + 1}/${sterlingRecipes.size}: ${currentRecipe.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrassLight
                    )
                    if (streak > 1) {
                        Text(
                            text = "Streak ×$streak",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF81C784)
                        )
                    }
                }
                Text(
                    text = currentRecipe.storyNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = CreamMutedText
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentRecipe.ingredients.forEach { ing ->
                        val gotIt = ing in collected
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (gotIt) EvergreenPine.copy(alpha = 0.85f) else SlateCard,
                            border = BorderStroke(
                                1.dp,
                                if (gotIt) Color(0xFFA5D6A7) else BrassMid.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (gotIt) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFFA5D6A7),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = ing,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Motorized Rotating Pantry Carousel Display
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF171E2E),
            border = BorderStroke(1.5.dp, currentShelf.accent.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = {
                            shelfIndex = (shelfIndex - 1 + pantryShelves.size) % pantryShelves.size
                            spinsThisRecipe++
                        },
                        shape = CircleShape,
                        color = WoodHighlight,
                        border = BorderStroke(1.2.dp, BrassLight),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pantry_spin_left")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Spin Pantry Left",
                                tint = ChampagneText,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentShelf.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = currentShelf.accent,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = currentShelf.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamMutedText
                        )
                    }

                    Surface(
                        onClick = {
                            shelfIndex = (shelfIndex + 1) % pantryShelves.size
                            spinsThisRecipe++
                        },
                        shape = CircleShape,
                        color = WoodHighlight,
                        border = BorderStroke(1.2.dp, BrassLight),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pantry_spin_right")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Spin Pantry Right",
                                tint = ChampagneText,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                // Shelf position indicator dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    pantryShelves.indices.forEach { idx ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(if (idx == shelfIndex) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx == shelfIndex) BrassLight else CreamMutedText.copy(alpha = 0.3f)
                                )
                        )
                    }
                }

                // 3 Tappable Jar/Ingredient Cards on Active Shelf
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currentShelf.items.forEach { (emoji, name) ->
                        val alreadyPicked = name in collected
                        Surface(
                            onClick = {
                                if (alreadyPicked) {
                                    statusNote = "You already plated $name for ${currentRecipe.title}!"
                                } else if (name in currentRecipe.ingredients) {
                                    collected.add(name)
                                    streak += 1
                                    val gained = 50 + (streak - 1) * 15
                                    score += gained
                                    if (collected.size >= currentRecipe.ingredients.size) {
                                        val efficiencyBonus = (90 - spinsThisRecipe * 8).coerceAtLeast(30)
                                        score += efficiencyBonus
                                        if (recipeIndex + 1 < sterlingRecipes.size) {
                                            statusNote = "Plated ${currentRecipe.title}! +$efficiencyBonus cozy spin bonus — next recipe!"
                                            recipeIndex += 1
                                            collected.clear()
                                            spinsThisRecipe = 0
                                            onScoreChanged(score, false)
                                        } else {
                                            roundFinished = true
                                            onScoreChanged(score, true)
                                        }
                                    } else {
                                        statusNote = "Grabbed $name! (+$gained pts)"
                                        onScoreChanged(score, false)
                                    }
                                } else {
                                    streak = 0
                                    statusNote = "The Overlord gently slides $name back—check your recipe card!"
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (alreadyPicked) EvergreenPine.copy(alpha = 0.55f) else WoodDark,
                            border = BorderStroke(
                                1.2.dp,
                                if (alreadyPicked) Color(0xFFA5D6A7) else BrassMid.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 84.dp)
                                .testTag("pantry_item_${name.lowercase().replace(" ", "_")}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(text = emoji, fontSize = 26.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // Cozy Feedback Ribbon
        Text(
            text = statusNote,
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
        )
    }
}

// =========================================================================
// 2. STARRY NEST CONSTELLATION CONNECT (Cozy & Untimed)
// =========================================================================

private data class StarConstellation(
    val name: String,
    val aylaNote: String,
    val stars: List<Offset>, // normalized 0..1
    val closedLoop: Boolean = false
)

private val starryConstellations = listOf(
    StarConstellation(
        name = "Cassiopeia's Crown",
        aylaNote = "Ayla claps: 'A shiny golden W crown right above my pillow!'",
        stars = listOf(
            Offset(0.16f, 0.36f),
            Offset(0.32f, 0.62f),
            Offset(0.50f, 0.44f),
            Offset(0.68f, 0.66f),
            Offset(0.84f, 0.34f)
        )
    ),
    StarConstellation(
        name = "Orion's Winter Belt",
        aylaNote = "Ayla points straight up: 'Three sparkly buttons in a row—tars!'",
        stars = listOf(
            Offset(0.24f, 0.22f),
            Offset(0.74f, 0.26f),
            Offset(0.58f, 0.50f),
            Offset(0.49f, 0.52f),
            Offset(0.40f, 0.54f),
            Offset(0.28f, 0.80f),
            Offset(0.72f, 0.78f)
        )
    ),
    StarConstellation(
        name = "Little Dipper & North Star",
        aylaNote = "Follow the starry ladle straight to Polaris shining over Faraday Falls!",
        stars = listOf(
            Offset(0.18f, 0.26f),
            Offset(0.34f, 0.34f),
            Offset(0.48f, 0.46f),
            Offset(0.60f, 0.58f),
            Offset(0.80f, 0.56f),
            Offset(0.76f, 0.76f),
            Offset(0.56f, 0.74f)
        )
    ),
    StarConstellation(
        name = "Northern Crown",
        aylaNote = "A glowing arc of alpine starlight twinkling across the domed ceiling!",
        stars = listOf(
            Offset(0.16f, 0.42f),
            Offset(0.29f, 0.64f),
            Offset(0.50f, 0.74f),
            Offset(0.71f, 0.64f),
            Offset(0.84f, 0.42f)
        )
    ),
    StarConstellation(
        name = "Fluff's Star",
        aylaNote = "Fluff purrs softly—this secret cozy constellation looks just like a glowing puffball!",
        stars = listOf(
            Offset(0.50f, 0.18f),
            Offset(0.76f, 0.36f),
            Offset(0.72f, 0.70f),
            Offset(0.50f, 0.82f),
            Offset(0.28f, 0.70f),
            Offset(0.24f, 0.36f)
        ),
        closedLoop = true
    )
)

@Composable
private fun ConstellationConnectGameContent(
    bestScore: Int,
    onScoreChanged: (Int, Boolean) -> Unit,
    onExit: () -> Unit
) {
    var constellationIdx by remember { mutableIntStateOf(0) }
    var connectedCount by remember { mutableIntStateOf(0) }
    var perfectSoFar by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }
    var showingReveal by remember { mutableStateOf(false) }
    var finishedAll by remember { mutableStateOf(false) }
    var shimmerTick by remember { mutableIntStateOf(0) }
    var gentleTip by remember { mutableStateOf("Tap the pulsing golden star to trace the constellation!") }

    val activeConstellation = starryConstellations[constellationIdx.coerceIn(0, starryConstellations.lastIndex)]

    LaunchedEffect(Unit) {
        while (true) {
            delay(50L)
            shimmerTick = (shimmerTick + 1) % 120
        }
    }

    fun resetGame() {
        constellationIdx = 0
        connectedCount = 0
        perfectSoFar = true
        score = 0
        showingReveal = false
        finishedAll = false
        gentleTip = "Tap the pulsing golden star to trace the constellation!"
        onScoreChanged(0, false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (finishedAll) {
            HouseGameSummaryCard(
                headline = "Planetarium Dome Illuminated!",
                detail = "All 5 constellations shimmer brightly above Ayla's Starry Nest—every star traced in cozy harmony.",
                score = score,
                bestScore = maxOf(bestScore, score),
                onPlayAgain = ::resetGame,
                onExit = onExit
            )
            return@Column
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sky Pattern ${constellationIdx + 1}/${starryConstellations.size}: ${activeConstellation.name}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF90CAF9)
            )
            Text(
                text = "$connectedCount / ${activeConstellation.stars.size} stars",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = BrassLight
            )
        }

        // Interactive Planetarium Dome Canvas
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.6.dp, BrassMid.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                .testTag("constellation_canvas")
        ) {
            val pulse = (sin(shimmerTick * 2.0 * PI / 40.0).toFloat() + 1f) * 0.5f

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(constellationIdx, connectedCount, showingReveal) {
                        detectTapGestures { tapOffset ->
                            if (showingReveal || size.width <= 0 || size.height <= 0) return@detectTapGestures
                            val nextIdx = connectedCount
                            if (nextIdx >= activeConstellation.stars.size) return@detectTapGestures
                            val targetStar = activeConstellation.stars[nextIdx]
                            val targetPx = Offset(targetStar.x * size.width, targetStar.y * size.height)
                            val hitRadius = (size.width * 0.11f).coerceAtLeast(52f)
                            if (hypot(tapOffset.x - targetPx.x, tapOffset.y - targetPx.y) <= hitRadius) {
                                val newConnected = connectedCount + 1
                                connectedCount = newConnected
                                score += 30
                                if (newConnected >= activeConstellation.stars.size) {
                                    val bonus = if (perfectSoFar) 80 else 40
                                    score += bonus
                                    showingReveal = true
                                    gentleTip = "${activeConstellation.aylaNote} (+$bonus pts!)"
                                    val isLast = constellationIdx + 1 >= starryConstellations.size
                                    onScoreChanged(score, isLast)
                                } else {
                                    gentleTip = "Beautiful! Follow the soft starlight to the next pulsing star."
                                    onScoreChanged(score, false)
                                }
                            } else {
                                perfectSoFar = false
                                gentleTip = "Close! Look for the warm pulsing golden halo ring."
                            }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height

                // Deep planetarium night-sky gradient
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF1A2954), Color(0xFF0C1530), Color(0xFF060A18)),
                        center = Offset(w * 0.5f, h * 0.45f),
                        radius = maxOf(w, h) * 0.85f
                    )
                )

                // Decorative faint dome rib arcs
                drawCircle(
                    color = Color(0xFF64B5F6).copy(alpha = 0.10f),
                    radius = minOf(w, h) * 0.47f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = Stroke(width = 1.5f)
                )

                // Background twinkling star dust
                for (i in 0 until 42) {
                    val sx = ((i * 73 + 17) % 100) / 100f * w
                    val sy = ((i * 41 + 29) % 100) / 100f * h
                    val tw = (sin((shimmerTick + i * 7) * 0.18) * 0.5 + 0.5).toFloat()
                    drawCircle(
                        color = Color.White.copy(alpha = 0.18f + tw * 0.42f),
                        radius = 1.4f + (i % 3) * 0.7f,
                        center = Offset(sx, sy)
                    )
                }

                val pts = activeConstellation.stars.map { Offset(it.x * w, it.y * h) }

                // Faint dotted guide between connected & next star
                if (!showingReveal && connectedCount in 1 until pts.size) {
                    drawLine(
                        color = Color(0xFF81D4FA).copy(alpha = 0.30f + pulse * 0.25f),
                        start = pts[connectedCount - 1],
                        end = pts[connectedCount],
                        strokeWidth = 2.5f,
                        cap = StrokeCap.Round
                    )
                }

                // Completed constellation lines
                val lineLimit = if (showingReveal) pts.size - 1 else (connectedCount - 1).coerceAtLeast(0)
                for (i in 0 until lineLimit) {
                    drawLine(
                        color = Color(0xFF4FC3F7).copy(alpha = 0.38f),
                        start = pts[i],
                        end = pts[i + 1],
                        strokeWidth = 9f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFFF59D),
                        start = pts[i],
                        end = pts[i + 1],
                        strokeWidth = 3.2f,
                        cap = StrokeCap.Round
                    )
                }
                if (showingReveal && activeConstellation.closedLoop && pts.size > 2) {
                    drawLine(
                        color = Color(0xFFFFF59D),
                        start = pts.last(),
                        end = pts.first(),
                        strokeWidth = 3.2f,
                        cap = StrokeCap.Round
                    )
                }

                // Draw each constellation star
                pts.forEachIndexed { index, pt ->
                    val isConnected = index < connectedCount
                    val isNextTarget = !showingReveal && index == connectedCount

                    if (isNextTarget) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFD54F).copy(alpha = 0.50f + pulse * 0.3f),
                                    Color.Transparent
                                ),
                                center = pt,
                                radius = 28f + pulse * 14f
                            ),
                            radius = 28f + pulse * 14f,
                            center = pt
                        )
                        drawCircle(
                            color = Color(0xFFFFE082).copy(alpha = 0.85f),
                            radius = 16f + pulse * 8f,
                            center = pt,
                            style = Stroke(width = 2.4f)
                        )
                    } else if (isConnected) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF80DEEA).copy(alpha = 0.55f), Color.Transparent),
                                center = pt,
                                radius = 24f
                            ),
                            radius = 24f,
                            center = pt
                        )
                    }

                    // 4-point star sparkle
                    val starR = if (isConnected || isNextTarget) 9.5f else 6.5f
                    val starColor = when {
                        isConnected -> Color(0xFFFFF9C4)
                        isNextTarget -> Color(0xFFFFD54F)
                        else -> Color(0xFFB3E5FC).copy(alpha = 0.72f)
                    }
                    drawLine(
                        color = starColor,
                        start = Offset(pt.x - starR, pt.y),
                        end = Offset(pt.x + starR, pt.y),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = starColor,
                        start = Offset(pt.x, pt.y - starR),
                        end = Offset(pt.x, pt.y + starR),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = Color.White,
                        radius = if (isConnected || isNextTarget) 4.8f else 3.2f,
                        center = pt
                    )
                }
            }
        }

        // Feedback & Next Constellation CTA
        Text(
            text = gentleTip,
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(visible = showingReveal, enter = fadeIn(), exit = fadeOut()) {
            Button(
                onClick = {
                    if (constellationIdx + 1 < starryConstellations.size) {
                        constellationIdx += 1
                        connectedCount = 0
                        perfectSoFar = true
                        showingReveal = false
                        gentleTip = "Tap the pulsing golden star to trace ${starryConstellations[constellationIdx].name}!"
                    } else {
                        finishedAll = true
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassMid,
                    contentColor = ParchmentInk
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("constellation_next_button")
            ) {
                Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (constellationIdx + 1 < starryConstellations.size) "Next Constellation" else "Finish Stargazing",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
internal fun HouseGameSummaryCard(
    headline: String,
    detail: String,
    score: Int,
    bestScore: Int,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF152236),
        border = BorderStroke(1.5.dp, BrassLight),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("house_minigame_summary")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = BrassLight,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = headline,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = ChampagneText,
                textAlign = TextAlign.Center
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = CreamMutedText,
                textAlign = TextAlign.Center
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScorePillBadge(label = "Final Score", value = score.toString(), accent = BrassLight, tag = "summary_final_score")
                ScorePillBadge(label = "Personal Best", value = bestScore.toString(), accent = Color(0xFF81C784), tag = "summary_best_score")
            }
            if (score > 0 && score >= bestScore) {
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
                        text = "Personal Best Recorded!",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrassLight
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onExit,
                    border = BorderStroke(1.2.dp, BrassMid),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("house_minigame_return_button")
                ) {
                    Text(text = "Return to Room", color = ChampagneText, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onPlayAgain,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassMid,
                        contentColor = ParchmentInk
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("house_minigame_replay_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Play Again", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
