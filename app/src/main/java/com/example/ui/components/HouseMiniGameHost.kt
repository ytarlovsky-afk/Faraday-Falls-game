package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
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

                        HouseMiniGameType.APOTHECARY_BREW -> ApothecaryBrewGameContent(
                            bestScore = sessionBest,
                            onScoreChanged = { score, finished -> reportScore(score, finished) },
                            onExit = {
                                if (liveScore > 0) onRecordScore(gameType, liveScore)
                                onDismiss()
                            }
                        )

                        HouseMiniGameType.QUANTUM_BAKERY -> QuantumBakeryGameContent(
                            bestScore = sessionBest,
                            onScoreChanged = { score, finished -> reportScore(score, finished) },
                            onExit = {
                                if (liveScore > 0) onRecordScore(gameType, liveScore)
                                onDismiss()
                            }
                        )

                        HouseMiniGameType.MOON_LAB_CONTRAPTIONS -> MoonLabContraptionsGameContent(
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
// 1. KITCHEN ROTATING PANTRY HIDDEN-OBJECT SEARCH (Cozy & Untimed)
// =========================================================================

private data class PantryHiddenItem(
    val name: String,
    val clue: String,
    val cx: Float, // normalized 0..1 on 1200x896 pantry artwork
    val cy: Float,
    val w: Float,
    val h: Float
) {
    fun contains(nx: Float, ny: Float, pad: Float = 0.025f): Boolean {
        val halfW = w * 0.5f + pad
        val halfH = h * 0.5f + pad
        return kotlin.math.abs(nx - cx) <= halfW && kotlin.math.abs(ny - cy) <= halfH
    }
}

private data class PantryBay(
    val id: Int,
    val shortTab: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val imageRes: Int,
    val items: List<PantryHiddenItem>
)

private data class CozyRecipe(
    val title: String,
    val storyNote: String,
    val ingredients: List<String>
)

private data class PantryTapEffect(
    val nx: Float,
    val ny: Float,
    val isHit: Boolean,
    val label: String,
    val createdMs: Long
)

private val pantryBays = listOf(
    PantryBay(
        id = 0,
        shortTab = "Bay 1",
        title = "Cocoa, Spices & Winter Treats",
        subtitle = "Bay 1 of 3 • Brass Carousel Rack A",
        accent = Color(0xFFFFB74D),
        imageRes = R.drawable.img_pantry_bay_cocoa_spices,
        items = listOf(
            PantryHiddenItem(
                name = "Cocoa Powder",
                clue = "Burgundy & brass cocoa tin with dark chocolate chunks on the upper-left shelf",
                cx = 0.24f, cy = 0.26f, w = 0.20f, h = 0.20f
            ),
            PantryHiddenItem(
                name = "Marshmallows",
                clue = "Clear glass jar packed with fluffy white marshmallows on the upper-right shelf",
                cx = 0.79f, cy = 0.25f, w = 0.14f, h = 0.19f
            ),
            PantryHiddenItem(
                name = "Cinnamon Stick",
                clue = "Twine-tied bundle of cinnamon sticks in a small dish on the middle shelf",
                cx = 0.50f, cy = 0.50f, w = 0.16f, h = 0.14f
            ),
            PantryHiddenItem(
                name = "Peppermint Tea",
                clue = "Green-tinted apothecary jar with mint leaves on the lower-left shelf",
                cx = 0.22f, cy = 0.73f, w = 0.14f, h = 0.22f
            ),
            PantryHiddenItem(
                name = "Ginger Snaps",
                clue = "Holly cookie jar & star-shaped gingerbread cookies on the lower-right shelf",
                cx = 0.84f, cy = 0.76f, w = 0.17f, h = 0.24f
            )
        )
    ),
    PantryBay(
        id = 1,
        shortTab = "Bay 2",
        title = "Honey, Syrups & Coffee Vault",
        subtitle = "Bay 2 of 3 • Brass Carousel Rack B",
        accent = Color(0xFFFFD54F),
        imageRes = R.drawable.img_pantry_bay_honey_coffee,
        items = listOf(
            PantryHiddenItem(
                name = "Crystallized Honey",
                clue = "Glowing golden beehive honey pot with a wooden dipper on the upper-left shelf",
                cx = 0.31f, cy = 0.35f, w = 0.15f, h = 0.18f
            ),
            PantryHiddenItem(
                name = "Coffee Beans",
                clue = "Burlap pouch & copper canister spilling roasted coffee beans on the upper-right shelf",
                cx = 0.785f, cy = 0.345f, w = 0.22f, h = 0.19f
            ),
            PantryHiddenItem(
                name = "Maple Syrup",
                clue = "Amber glass jug with a golden maple leaf tag on the middle-left shelf",
                cx = 0.295f, cy = 0.635f, w = 0.14f, h = 0.25f
            ),
            PantryHiddenItem(
                name = "Mountain Cream",
                clue = "White-and-blue floral alpine ceramic pitcher on the lower-center shelf",
                cx = 0.55f, cy = 0.77f, w = 0.14f, h = 0.17f
            ),
            PantryHiddenItem(
                name = "Vanilla Bean",
                clue = "Tall glass vial holding dark vanilla bean pods & star anise on the lower-right shelf",
                cx = 0.82f, cy = 0.69f, w = 0.13f, h = 0.31f
            )
        )
    ),
    PantryBay(
        id = 2,
        shortTab = "Bay 3",
        title = "Alpine Baking & Chilled Fruit",
        subtitle = "Bay 3 of 3 • Brass Carousel Rack C",
        accent = Color(0xFF81D4FA),
        imageRes = R.drawable.img_pantry_bay_alpine_baking,
        items = listOf(
            PantryHiddenItem(
                name = "Wild Blueberries",
                clue = "Woven wicker basket brimming with deep indigo blueberries on the upper-left shelf",
                cx = 0.24f, cy = 0.31f, w = 0.22f, h = 0.30f
            ),
            PantryHiddenItem(
                name = "Rolled Oats",
                clue = "Tall glass canister packed with golden rolled oats on the upper-right shelf",
                cx = 0.785f, cy = 0.335f, w = 0.15f, h = 0.26f
            ),
            PantryHiddenItem(
                name = "Pancake Flour",
                clue = "Open canvas flour sack with a wooden scoop on the middle-center shelf",
                cx = 0.495f, cy = 0.58f, w = 0.19f, h = 0.24f
            ),
            PantryHiddenItem(
                name = "Sweet Butter",
                clue = "Blue-and-white alpine ceramic butter dish on the lower-left shelf",
                cx = 0.24f, cy = 0.76f, w = 0.22f, h = 0.21f
            ),
            PantryHiddenItem(
                name = "Brown Sugar",
                clue = "Dark glazed earthenware jar of brown sugar with a wooden spoon on the lower-right shelf",
                cx = 0.79f, cy = 0.74f, w = 0.17f, h = 0.28f
            )
        )
    )
)

private val sterlingRecipes = listOf(
    CozyRecipe(
        title = "Snow-Day Cinnamon Cocoa",
        storyNote = "Scan the warm pantry shelves for Zoey & Ayla's after-sledding cocoa!",
        ingredients = listOf("Cocoa Powder", "Cinnamon Stick", "Marshmallows")
    ),
    CozyRecipe(
        title = "Finn's Fractional Coffee",
        storyNote = "Rotate the wooden carousel to track down Finn's scientific morning brew.",
        ingredients = listOf("Coffee Beans", "Crystallized Honey", "Mountain Cream")
    ),
    CozyRecipe(
        title = "Starlight Blueberry Pancakes",
        storyNote = "Search across the baking & syrup bays before the dining table gets hungry!",
        ingredients = listOf("Pancake Flour", "Wild Blueberries", "Maple Syrup")
    ),
    CozyRecipe(
        title = "Fireside Vanilla Tea & Cookies",
        storyNote = "Spot these three cozy nightcap treats hidden across the rotating bays.",
        ingredients = listOf("Peppermint Tea", "Vanilla Bean", "Ginger Snaps")
    )
)

private val pantryDistractorNotes = listOf(
    "Just pickled mountain pears on the cedar shelf—keep scanning!",
    "A jar of alpine dried orange slices—not on this recipe card!",
    "Ooh, spiced apple butter! Tasty, though not what we need right now.",
    "Brass measuring cups and cedar preserves—keep looking closely!",
    "The Benevolent Overlord hums warmly as you peek behind the jars."
)

private fun findBayForIngredient(name: String): PantryBay? =
    pantryBays.firstOrNull { bay -> bay.items.any { it.name == name } }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PantryDashGameContent(
    bestScore: Int,
    onScoreChanged: (Int, Boolean) -> Unit,
    onExit: () -> Unit
) {
    var recipeIndex by remember { mutableIntStateOf(0) }
    var bayIndex by remember { mutableIntStateOf(0) }
    var spinDirection by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var spinsThisRecipe by remember { mutableIntStateOf(0) }
    var distractorTapCount by remember { mutableIntStateOf(0) }
    var roundFinished by remember { mutableStateOf(false) }
    var hintTargetName by remember { mutableStateOf<String?>(null) }
    var statusNote by remember {
        mutableStateOf("Search the wooden shelves and tap each ingredient directly inside the pantry!")
    }
    var tapEffect by remember { mutableStateOf<PantryTapEffect?>(null) }
    var animClock by remember { mutableFloatStateOf(0f) }
    val collected = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(40L)
            animClock += 0.04f
            val eff = tapEffect
            if (eff != null && System.currentTimeMillis() - eff.createdMs > 1100L) {
                tapEffect = null
            }
        }
    }

    val currentRecipe = sterlingRecipes[recipeIndex.coerceIn(0, sterlingRecipes.lastIndex)]
    val currentBay = pantryBays[bayIndex]

    fun spinBay(delta: Int) {
        if (roundFinished) return
        spinDirection = if (delta >= 0) 1 else -1
        bayIndex = (bayIndex + delta + pantryBays.size) % pantryBays.size
        spinsThisRecipe++
        tapEffect = null
    }

    fun selectBay(targetIdx: Int) {
        if (roundFinished || targetIdx == bayIndex) return
        spinDirection = if (targetIdx > bayIndex) 1 else -1
        bayIndex = targetIdx.coerceIn(0, pantryBays.lastIndex)
        spinsThisRecipe++
        tapEffect = null
    }

    fun triggerFluffHint() {
        val nextMissing = currentRecipe.ingredients.firstOrNull { it !in collected } ?: return
        val bay = findBayForIngredient(nextMissing) ?: return
        val item = bay.items.first { it.name == nextMissing }
        hintTargetName = nextMissing
        statusNote = if (bay.id == bayIndex) {
            "Fluff's Hint: Look for $nextMissing — ${item.clue}!"
        } else {
            "Fluff's Hint: Spin to ${bay.shortTab} (${bay.title}) to spot $nextMissing!"
        }
    }

    fun resetRound() {
        recipeIndex = 0
        bayIndex = 0
        spinDirection = 1
        score = 0
        streak = 0
        spinsThisRecipe = 0
        distractorTapCount = 0
        roundFinished = false
        hintTargetName = null
        tapEffect = null
        collected.clear()
        statusNote = "Search the wooden shelves and tap each ingredient directly inside the pantry!"
        onScoreChanged(0, false)
    }

    fun handleShelfTap(nx: Float, ny: Float) {
        if (roundFinished) return
        val tappedItem = currentBay.items
            .filter { it.contains(nx, ny) }
            .minByOrNull { item ->
                val dx = nx - item.cx
                val dy = ny - item.cy
                dx * dx + dy * dy
            }

        if (tappedItem == null) {
            val note = pantryDistractorNotes[distractorTapCount % pantryDistractorNotes.size]
            distractorTapCount++
            tapEffect = PantryTapEffect(nx, ny, isHit = false, label = "", createdMs = System.currentTimeMillis())
            statusNote = note
            return
        }

        val name = tappedItem.name
        if (name in collected) {
            tapEffect = PantryTapEffect(tappedItem.cx, tappedItem.cy, isHit = true, label = "✓", createdMs = System.currentTimeMillis())
            statusNote = "You already found $name for ${currentRecipe.title}!"
        } else if (name in currentRecipe.ingredients) {
            collected.add(name)
            if (hintTargetName == name) hintTargetName = null
            streak += 1
            val gained = 50 + (streak - 1) * 15
            score += gained
            tapEffect = PantryTapEffect(
                nx = tappedItem.cx,
                ny = tappedItem.cy,
                isHit = true,
                label = "+$gained",
                createdMs = System.currentTimeMillis()
            )
            if (collected.size >= currentRecipe.ingredients.size) {
                val efficiencyBonus = (80 - spinsThisRecipe * 8).coerceAtLeast(25)
                score += efficiencyBonus
                if (recipeIndex + 1 < sterlingRecipes.size) {
                    statusNote = "Plated ${currentRecipe.title}! +$efficiencyBonus cozy bonus — next recipe ready!"
                    recipeIndex += 1
                    collected.clear()
                    spinsThisRecipe = 0
                    hintTargetName = null
                    onScoreChanged(score, false)
                } else {
                    roundFinished = true
                    onScoreChanged(score, true)
                }
            } else {
                statusNote = "Found $name on the shelf! (+$gained pts)"
                onScoreChanged(score, false)
            }
        } else {
            streak = 0
            tapEffect = PantryTapEffect(tappedItem.cx, tappedItem.cy, isHit = false, label = "", createdMs = System.currentTimeMillis())
            statusNote = "You spotted $name! Keep it in mind for another recipe — check your list above."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (roundFinished) {
            HouseGameSummaryCard(
                headline = "Every Pantry Treasure Found!",
                detail = "All ${sterlingRecipes.size} Sterling family recipes gathered straight from the rotating shelves—even The Benevolent Overlord is humming in approval.",
                score = score,
                bestScore = maxOf(bestScore, score),
                onPlayAgain = ::resetRound,
                onExit = onExit
            )
            return@Column
        }

        // Compact Recipe Search Checklist + Cozy Fluff Hint Button
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF282018),
            border = BorderStroke(1.3.dp, BrassMid),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Recipe ${recipeIndex + 1}/${sterlingRecipes.size}: ${currentRecipe.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrassLight
                        )
                        Text(
                            text = currentRecipe.storyNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamMutedText
                        )
                    }
                    Surface(
                        onClick = ::triggerFluffHint,
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1D3557),
                        border = BorderStroke(1.dp, Color(0xFF81D4FA)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("pantry_fluff_hint")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Fluff Pantry Hint",
                                tint = Color(0xFF81D4FA),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Hint",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = ChampagneText
                            )
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentRecipe.ingredients.forEach { ing ->
                        val gotIt = ing in collected
                        val isHinted = hintTargetName == ing && !gotIt
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                gotIt -> EvergreenPine.copy(alpha = 0.85f)
                                isHinted -> Color(0xFF4A3514)
                                else -> SlateCard
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    gotIt -> Color(0xFFA5D6A7)
                                    isHinted -> BrassLight
                                    else -> BrassMid.copy(alpha = 0.5f)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (gotIt) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFFA5D6A7),
                                        modifier = Modifier.size(13.dp)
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
                    if (streak > 1) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1B3B2B),
                            border = BorderStroke(1.dp, Color(0xFF81C784))
                        ) {
                            Text(
                                text = "Streak ×$streak",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFA5D6A7),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Rotating Pantry Interior Viewport + Bay Spin Controls
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF141B29),
            border = BorderStroke(1.5.dp, currentBay.accent.copy(alpha = 0.72f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Interactive Illustrated Pantry Scene (exact 1200:896 aspect ratio for pinpoint taps!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1200f / 896f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.2.dp, BrassMid.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .pointerInput(bayIndex) {
                            var accumDrag = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { accumDrag = 0f },
                                onHorizontalDrag = { _, dragAmount -> accumDrag += dragAmount },
                                onDragEnd = {
                                    if (accumDrag > 70f) spinBay(-1)
                                    else if (accumDrag < -70f) spinBay(1)
                                }
                            )
                        }
                        .pointerInput(bayIndex, recipeIndex, collected.size, roundFinished) {
                            detectTapGestures { offset ->
                                val nx = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                val ny = (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                                handleShelfTap(nx, ny)
                            }
                        }
                        .testTag("pantry_search_scene")
                ) {
                    AnimatedContent(
                        targetState = bayIndex,
                        transitionSpec = {
                            if (spinDirection >= 0) {
                                (slideInHorizontally { it / 2 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it / 2 } + fadeOut())
                            } else {
                                (slideInHorizontally { -it / 2 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { it / 2 } + fadeOut())
                            }
                        },
                        label = "pantry_bay_spin"
                    ) { targetIdx ->
                        val bay = pantryBays[targetIdx]
                        Image(
                            painter = painterResource(id = bay.imageRes),
                            contentDescription = "Inside Sterling Rotating Pantry: ${bay.title}",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Overlay Canvas: Collected checkmarks, Fluff's golden pulsing hint spotlight, and tap bursts
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val pulse = (kotlin.math.sin(animClock * 4.5f) * 0.5f + 0.5f)

                        // Highlight already-found items in this bay for the active recipe
                        currentBay.items.forEach { item ->
                            val cx = item.cx * size.width
                            val cy = item.cy * size.height
                            val radius = (minOf(item.w * size.width, item.h * size.height) * 0.42f)
                                .coerceIn(20f, 52f)

                            if (item.name in collected) {
                                drawCircle(
                                    color = Color(0xFF4CAF50).copy(alpha = 0.22f),
                                    radius = radius,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = Color(0xFFA5D6A7).copy(alpha = 0.9f),
                                    radius = radius,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 3.5f)
                                )
                                // Crisp green checkmark stroke inside ring
                                drawLine(
                                    color = Color(0xFFE8F5E9),
                                    start = Offset(cx - radius * 0.36f, cy + radius * 0.02f),
                                    end = Offset(cx - radius * 0.08f, cy + radius * 0.30f),
                                    strokeWidth = 5f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = Color(0xFFE8F5E9),
                                    start = Offset(cx - radius * 0.08f, cy + radius * 0.30f),
                                    end = Offset(cx + radius * 0.38f, cy - radius * 0.26f),
                                    strokeWidth = 5f,
                                    cap = StrokeCap.Round
                                )
                            } else if (hintTargetName == item.name) {
                                // Cozy pulsing golden Fluff hint ring
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFFFFD54F).copy(alpha = 0.38f + pulse * 0.18f),
                                            Color.Transparent
                                        ),
                                        center = Offset(cx, cy),
                                        radius = radius * (1.25f + pulse * 0.35f)
                                    ),
                                    radius = radius * (1.25f + pulse * 0.35f),
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = Color(0xFFFFE082).copy(alpha = 0.92f),
                                    radius = radius * (0.92f + pulse * 0.16f),
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 4f)
                                )
                            }
                        }

                        // Short-lived sparkle / ripple where player just tapped
                        val eff = tapEffect
                        if (eff != null) {
                            val age = ((System.currentTimeMillis() - eff.createdMs) / 1100f).coerceIn(0f, 1f)
                            val alpha = (1f - age).coerceIn(0f, 1f)
                            val ex = eff.nx * size.width
                            val ey = eff.ny * size.height
                            if (eff.isHit) {
                                val r = 18f + age * 46f
                                drawCircle(
                                    color = Color(0xFFFFD54F).copy(alpha = alpha * 0.85f),
                                    radius = r,
                                    center = Offset(ex, ey),
                                    style = Stroke(width = 4.5f)
                                )
                                for (k in 0 until 8) {
                                    val ang = (k * Math.PI / 4.0) + age * 0.9
                                    val sr = 12f + age * 38f
                                    drawCircle(
                                        color = Color(0xFFFFF59D).copy(alpha = alpha),
                                        radius = 4.5f * (1f - age * 0.5f),
                                        center = Offset(
                                            ex + (kotlin.math.cos(ang) * sr).toFloat(),
                                            ey + (kotlin.math.sin(ang) * sr).toFloat()
                                        )
                                    )
                                }
                            } else {
                                val r = 10f + age * 28f
                                drawCircle(
                                    color = Color(0xFFFFE0B2).copy(alpha = alpha * 0.7f),
                                    radius = r,
                                    center = Offset(ex, ey),
                                    style = Stroke(width = 3f)
                                )
                            }
                        }
                    }
                }

                // Brass Carousel Spin Controls & Bay Selector Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = { spinBay(-1) },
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
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = currentBay.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = currentBay.accent,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val hintedBayId = hintTargetName?.let { findBayForIngredient(it)?.id }
                            pantryBays.forEach { bay ->
                                val selected = bay.id == bayIndex
                                val isHintBay = hintedBayId == bay.id && !selected
                                Surface(
                                    onClick = { selectBay(bay.id) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = when {
                                        selected -> BrassMid
                                        isHintBay -> Color(0xFF4A3514)
                                        else -> SlateCard
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            selected -> BrassLight
                                            isHintBay -> Color(0xFFFFD54F)
                                            else -> BrassMid.copy(alpha = 0.4f)
                                        }
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("pantry_bay_tab_${bay.id}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = if (isHintBay) "★ ${bay.shortTab}" else bay.shortTab,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) WoodDark else ChampagneText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        onClick = { spinBay(1) },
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
