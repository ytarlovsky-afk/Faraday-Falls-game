package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

// =============================================================================
// SHARED DATA FOR INLINE ZOOMABLE SCENE MINI-GAMES
// (Pantry Search, Tom's Apothecary Brewing, Tilly's Rising Spoon Quantum Bakery)
// =============================================================================

internal data class InlineSceneSpot(
    val id: String,
    val label: String,
    val emoji: String,
    val cx: Float,
    val cy: Float,
    val w: Float,
    val h: Float,
    val clue: String
)

internal data class InlinePantryBaySpec(
    val id: Int,
    val shortTab: String,
    val title: String,
    val accent: Color,
    val imageRes: Int,
    val items: List<InlineSceneSpot>
)

internal data class InlinePantryRecipe(
    val title: String,
    val storyNote: String,
    val ingredients: List<String>
)

internal data class InlineApothecaryRemedy(
    val title: String,
    val recipient: String,
    val ingredientIds: List<String>,
    val brewNote: String
)

internal data class InlineBakeryOrder(
    val customer: String,
    val customerEmoji: String,
    val requestLine: String,
    val itemIds: List<String>
)

internal data class InlineTapBurst(
    val nx: Float,
    val ny: Float,
    val isHit: Boolean,
    val createdMs: Long
)

internal val inlinePantryBays = listOf(
    InlinePantryBaySpec(
        id = 0,
        shortTab = "Bay 1",
        title = "Cocoa, Spices & Winter Treats",
        accent = Color(0xFFFFB74D),
        imageRes = R.drawable.img_pantry_bay_cocoa_spices,
        items = listOf(
            InlineSceneSpot("Cocoa Powder", "Cocoa Powder", "🍫", 0.24f, 0.26f, 0.20f, 0.20f, "Burgundy & brass cocoa tin on the upper-left shelf."),
            InlineSceneSpot("Marshmallows", "Marshmallows", "☁️", 0.79f, 0.25f, 0.14f, 0.19f, "Clear glass jar packed with fluffy marshmallows on the upper-right shelf."),
            InlineSceneSpot("Cinnamon Stick", "Cinnamon Stick", "🪵", 0.50f, 0.50f, 0.16f, 0.14f, "Twine-tied bundle of cinnamon sticks on the middle shelf."),
            InlineSceneSpot("Peppermint Tea", "Peppermint Tea", "🍵", 0.22f, 0.73f, 0.14f, 0.22f, "Green-tinted apothecary jar with mint leaves on the lower-left shelf."),
            InlineSceneSpot("Ginger Snaps", "Ginger Snaps", "🍪", 0.84f, 0.76f, 0.17f, 0.24f, "Holly cookie jar & star-shaped gingerbread cookies on the lower-right shelf.")
        )
    ),
    InlinePantryBaySpec(
        id = 1,
        shortTab = "Bay 2",
        title = "Honey, Syrups & Coffee Vault",
        accent = Color(0xFFFFD54F),
        imageRes = R.drawable.img_pantry_bay_honey_coffee,
        items = listOf(
            InlineSceneSpot("Crystallized Honey", "Crystallized Honey", "🍯", 0.31f, 0.35f, 0.15f, 0.18f, "Glowing golden beehive honey pot with wooden dipper on the upper-left shelf."),
            InlineSceneSpot("Coffee Beans", "Coffee Beans", "☕", 0.785f, 0.345f, 0.22f, 0.19f, "Burlap pouch & copper canister spilling coffee beans on the upper-right shelf."),
            InlineSceneSpot("Maple Syrup", "Maple Syrup", "🍁", 0.295f, 0.635f, 0.14f, 0.25f, "Amber glass jug with golden maple leaf tag on the middle-left shelf."),
            InlineSceneSpot("Mountain Cream", "Mountain Cream", "🥛", 0.55f, 0.77f, 0.14f, 0.17f, "White-and-blue floral alpine ceramic pitcher on the lower-center shelf."),
            InlineSceneSpot("Vanilla Bean", "Vanilla Bean", "🌿", 0.82f, 0.69f, 0.13f, 0.31f, "Tall glass vial holding dark vanilla pods & star anise on the lower-right shelf.")
        )
    ),
    InlinePantryBaySpec(
        id = 2,
        shortTab = "Bay 3",
        title = "Alpine Baking & Chilled Fruit",
        accent = Color(0xFF81D4FA),
        imageRes = R.drawable.img_pantry_bay_alpine_baking,
        items = listOf(
            InlineSceneSpot("Wild Blueberries", "Wild Blueberries", "🫐", 0.24f, 0.31f, 0.22f, 0.30f, "Woven wicker basket brimming with blueberries on the upper-left shelf."),
            InlineSceneSpot("Rolled Oats", "Rolled Oats", "🌾", 0.785f, 0.335f, 0.15f, 0.26f, "Tall glass canister packed with golden rolled oats on the upper-right shelf."),
            InlineSceneSpot("Pancake Flour", "Pancake Flour", "🥣", 0.495f, 0.58f, 0.19f, 0.24f, "Open canvas flour sack with a wooden scoop on the middle-center shelf."),
            InlineSceneSpot("Sweet Butter", "Sweet Butter", "🧈", 0.24f, 0.76f, 0.22f, 0.21f, "Blue-and-white alpine ceramic butter dish on the lower-left shelf."),
            InlineSceneSpot("Brown Sugar", "Brown Sugar", "🍯", 0.79f, 0.74f, 0.17f, 0.28f, "Dark glazed earthenware jar of brown sugar on the lower-right shelf.")
        )
    )
)

private val inlinePantryRecipes = listOf(
    InlinePantryRecipe("Snow-Day Cinnamon Cocoa", "Scan the warm pantry shelves for Zoey & Ayla's cocoa!", listOf("Cocoa Powder", "Cinnamon Stick", "Marshmallows")),
    InlinePantryRecipe("Finn's Fractional Coffee", "Spin the brass carousel to track down Finn's morning brew.", listOf("Coffee Beans", "Crystallized Honey", "Mountain Cream")),
    InlinePantryRecipe("Starlight Blueberry Pancakes", "Search across the baking & syrup bays!", listOf("Pancake Flour", "Wild Blueberries", "Maple Syrup")),
    InlinePantryRecipe("Fireside Vanilla Tea & Cookies", "Spot these cozy nightcap treats across the rotating bays.", listOf("Peppermint Tea", "Vanilla Bean", "Ginger Snaps"))
)

private val inlineApothecarySpecimens = listOf(
    InlineSceneSpot("arnica_tincture", "Arnica Tincture", "🧴", 0.295f, 0.49f, 0.08f, 0.15f, "Amber bottle on the left of the stained-glass counter."),
    InlineSceneSpot("comfrey_extract", "Comfrey Extract", "🌿", 0.335f, 0.49f, 0.07f, 0.15f, "Middle glass apothecary bottle beside Arnica."),
    InlineSceneSpot("willow_tonic", "Willow Tonic", "🍃", 0.365f, 0.49f, 0.07f, 0.15f, "Greenish glass bottle just left of the stone mortar."),
    InlineSceneSpot("citrine_geode", "Citrine Geode", "🧡", 0.365f, 0.175f, 0.12f, 0.13f, "Glowing orange crystal cluster on the upper wooden shelf."),
    InlineSceneSpot("malachite", "Emerald Malachite", "💚", 0.31f, 0.39f, 0.10f, 0.11f, "Bright green mineral specimen on the middle-left shelf."),
    InlineSceneSpot("quartz_fluorite", "Quartz & Fluorite", "💎", 0.89f, 0.44f, 0.15f, 0.14f, "Tall white quartz & blue fluorite on the top shelf of the right crystal case."),
    InlineSceneSpot("amethyst_geode", "Amethyst Geode", "🔮", 0.84f, 0.55f, 0.11f, 0.12f, "Deep purple geode inside the middle of the right glass display case."),
    InlineSceneSpot("labradorite", "Blue Labradorite", "💙", 0.92f, 0.635f, 0.12f, 0.13f, "Iridescent glowing blue stone on the lower-right shelf of the crystal case."),
    InlineSceneSpot("fresh_fern", "Potted Fern", "🪴", 0.505f, 0.465f, 0.12f, 0.14f, "Lush green fern sitting right beside Tom's stone mortar."),
    InlineSceneSpot("ammonite_geode", "Ammonite Fossil", "🐚", 0.09f, 0.69f, 0.17f, 0.21f, "Spiral fossil & sparkling geode under the glass dome on the front-left table.")
)

private val inlineApothecaryMortarSpot = InlineSceneSpot(
    id = "apothecary_mortar",
    label = "Stone Mortar & Pestle",
    emoji = "🥣",
    cx = 0.438f,
    cy = 0.488f,
    w = 0.10f,
    h = 0.13f,
    clue = "Stone mortar resting on Tom's counter."
)

private val inlineApothecaryAlembicSpot = InlineSceneSpot(
    id = "apothecary_alembic",
    label = "Copper Alembic",
    emoji = "⚗️",
    cx = 0.495f,
    cy = 0.315f,
    w = 0.16f,
    h = 0.26f,
    clue = "Glowing copper alembic inside the brick alcove."
)

private val inlineApothecaryRemedies = listOf(
    InlineApothecaryRemedy("Snow-Trail Ankle Salve", "For Lyra's snowy walk home", listOf("arnica_tincture", "fresh_fern", "malachite"), "Cool sage-green salve smelling of pine and mountain stone!"),
    InlineApothecaryRemedy("Wintergreen Crystal Elixir", "For Tilly's busy bakery morning", listOf("willow_tonic", "citrine_geode", "amethyst_geode"), "Warm amber tonic shimmering with citrine and amethyst light!"),
    InlineApothecaryRemedy("Aurora Resonance Tonic", "For Fluff & Faraday's bedrock crystals", listOf("comfrey_extract", "quartz_fluorite", "labradorite", "ammonite_geode"), "Sapphire-tinted elixir humming softly like winter starlight!")
)

private val inlineBakeryItems = listOf(
    InlineSceneSpot("croissant", "Schrödinger's Croissant", "🥐", 0.165f, 0.495f, 0.16f, 0.11f, "Top shelf of the curved glass display case."),
    InlineSceneSpot("turnover", "Newton's Apple Turnover", "🥧", 0.245f, 0.50f, 0.11f, 0.11f, "Top-right shelf inside the curved glass case."),
    InlineSceneSpot("muffin", "Heisenberg Muffin", "🧁", 0.145f, 0.575f, 0.13f, 0.11f, "Middle-left tier inside the pastry case."),
    InlineSceneSpot("berry_tart", "Quantum Berry Tart", "🍓", 0.23f, 0.585f, 0.12f, 0.11f, "Middle-right berry tarts in the glass case."),
    InlineSceneSpot("quantum_club", "Shortcake & Club", "🍰", 0.18f, 0.655f, 0.20f, 0.11f, "Bottom tier of the glowing glass pastry case."),
    InlineSceneSpot("cookie_cloche", "Cookie Cloche", "🍪", 0.175f, 0.355f, 0.11f, 0.13f, "Tall glass cake dome perched on top of the pastry case."),
    InlineSceneSpot("counter_tart", "Warm Counter Tart", "🍮", 0.675f, 0.49f, 0.12f, 0.13f, "Glass cloche sitting on the brass counter right of the oven.")
)

private val inlineBakeryOvenSpot = InlineSceneSpot(
    id = "bakery_brick_oven",
    label = "Steampunk Brick Oven",
    emoji = "🔥",
    cx = 0.52f,
    cy = 0.44f,
    w = 0.22f,
    h = 0.20f,
    clue = "Glowing brick oven right behind Tilly's counter."
)

private val inlineBakeryBellSpot = InlineSceneSpot(
    id = "bakery_brass_bell",
    label = "Tilly's Brass Service Bell",
    emoji = "🔔",
    cx = 0.468f,
    cy = 0.542f,
    w = 0.08f,
    h = 0.10f,
    clue = "Brass service bell beside the cash register."
)

private val inlineBakeryOrders = listOf(
    InlineBakeryOrder("Lyra & Fluff", "🦊", "\"Warm flaky classics before exploring Main Street!\"", listOf("croissant", "cookie_cloche")),
    InlineBakeryOrder("Tom from the Apothecary", "🌿", "\"An apple turnover and a berry tart for the shop counter!\"", listOf("turnover", "berry_tart")),
    InlineBakeryOrder("Finn Sterling", "🧣", "\"Heisenberg Muffin, Shortcake, and Counter Tart please!\"", listOf("muffin", "quantum_club", "counter_tart")),
    InlineBakeryOrder("Tilly's Solstice Rush", "✨", "\"Three quantum favorites fresh from the brick oven!\"", listOf("croissant", "turnover", "muffin"))
)

@Stable
internal class InlineSceneMiniGameController(
    val gameType: HouseMiniGameType,
    initialBestScore: Int,
    private val onScoreCommit: (HouseMiniGameType, Int) -> Unit,
    private val onFocusPoint: (Float, Float) -> Unit
) {
    var score by mutableIntStateOf(0)
    var bestScore by mutableIntStateOf(initialBestScore)
    var statusText by mutableStateOf(defaultPromptFor(gameType))
    var hintSpotId by mutableStateOf<String?>(null)
    var tapBurst by mutableStateOf<InlineTapBurst?>(null)
    var isComplete by mutableStateOf(false)

    // Pantry Search state
    var pantryBayIndex by mutableIntStateOf(0)
    var pantryRecipeIndex by mutableIntStateOf(0)
    var pantryStreak by mutableIntStateOf(0)
    var pantrySpins by mutableIntStateOf(0)
    val pantryCollected = mutableStateListOf<String>()

    // Apothecary Brew state
    var apothRemedyIndex by mutableIntStateOf(0)
    var apothPhase by mutableIntStateOf(0) // 0 = gather, 1 = mortar/alembic, 2 = done
    var apothGrinds by mutableIntStateOf(0)
    var apothDistills by mutableIntStateOf(0)
    var apothUsedHint by mutableStateOf(false)
    val apothFound = mutableStateListOf<String>()

    // Quantum Bakery state
    var bakeryOrderIndex by mutableIntStateOf(0)
    var bakeryStep by mutableIntStateOf(0) // 0 = pick, 1 = oven, 2 = bell, 3 = done
    var bakeryGaugePos by mutableFloatStateOf(0.15f)
    var bakeryGaugeDir by mutableFloatStateOf(1f)
    val bakeryPicked = mutableStateListOf<String>()

    val currentPantryBay: InlinePantryBaySpec
        get() = inlinePantryBays[pantryBayIndex.coerceIn(0, inlinePantryBays.lastIndex)]

    val currentPantryRecipe: InlinePantryRecipe
        get() = inlinePantryRecipes[pantryRecipeIndex.coerceIn(0, inlinePantryRecipes.lastIndex)]

    val currentApothRemedy: InlineApothecaryRemedy
        get() = inlineApothecaryRemedies[apothRemedyIndex.coerceIn(0, inlineApothecaryRemedies.lastIndex)]

    val currentBakeryOrder: InlineBakeryOrder
        get() = inlineBakeryOrders[bakeryOrderIndex.coerceIn(0, inlineBakeryOrders.lastIndex)]

    fun activeImageResOverride(): Int? =
        if (gameType == HouseMiniGameType.PANTRY_DASH) currentPantryBay.imageRes else null

    fun activeAspectRatioOverride(): Float? =
        if (gameType == HouseMiniGameType.PANTRY_DASH) 1200f / 896f else null

    private fun recordPoints(newScore: Int, commit: Boolean) {
        score = newScore
        if (newScore > bestScore) bestScore = newScore
        if (commit && newScore > 0) {
            onScoreCommit(gameType, newScore)
        }
    }

    fun commitBeforeExit() {
        if (score > 0) {
            onScoreCommit(gameType, score)
        }
    }

    fun reset() {
        score = 0
        hintSpotId = null
        tapBurst = null
        isComplete = false
        pantryBayIndex = 0
        pantryRecipeIndex = 0
        pantryStreak = 0
        pantrySpins = 0
        pantryCollected.clear()
        apothRemedyIndex = 0
        apothPhase = 0
        apothGrinds = 0
        apothDistills = 0
        apothUsedHint = false
        apothFound.clear()
        bakeryOrderIndex = 0
        bakeryStep = 0
        bakeryGaugePos = 0.15f
        bakeryGaugeDir = 1f
        bakeryPicked.clear()
        statusText = defaultPromptFor(gameType)
    }

    fun spinPantryBay(delta: Int) {
        if (isComplete) return
        pantryBayIndex = (pantryBayIndex + delta + inlinePantryBays.size) % inlinePantryBays.size
        pantrySpins++
        tapBurst = null
    }

    fun selectPantryBay(targetIdx: Int) {
        if (isComplete || targetIdx == pantryBayIndex) return
        pantryBayIndex = targetIdx.coerceIn(0, inlinePantryBays.lastIndex)
        pantrySpins++
        tapBurst = null
    }

    fun findPantryBayFor(ingredientName: String): InlinePantryBaySpec? =
        inlinePantryBays.firstOrNull { bay -> bay.items.any { it.id == ingredientName } }

    fun activeSceneSpots(): List<InlineSceneSpot> = when (gameType) {
        HouseMiniGameType.PANTRY_DASH -> if (isComplete) emptyList() else currentPantryBay.items
        HouseMiniGameType.APOTHECARY_BREW -> when (apothPhase) {
            0 -> inlineApothecarySpecimens
            1 -> listOf(inlineApothecaryMortarSpot, inlineApothecaryAlembicSpot)
            else -> emptyList()
        }
        HouseMiniGameType.QUANTUM_BAKERY -> when (bakeryStep) {
            0 -> inlineBakeryItems
            1 -> listOf(inlineBakeryOvenSpot)
            2 -> listOf(inlineBakeryBellSpot)
            else -> emptyList()
        }
        else -> emptyList()
    }

    fun isSpotFound(spotId: String): Boolean = when (gameType) {
        HouseMiniGameType.PANTRY_DASH -> spotId in pantryCollected
        HouseMiniGameType.APOTHECARY_BREW -> apothPhase == 0 && spotId in apothFound
        HouseMiniGameType.QUANTUM_BAKERY -> bakeryStep == 0 && spotId in bakeryPicked
        else -> false
    }

    fun isSpotActionBeacon(spotId: String): Boolean = when (gameType) {
        HouseMiniGameType.APOTHECARY_BREW ->
            (apothPhase == 1 && apothGrinds < 3 && spotId == inlineApothecaryMortarSpot.id) ||
                (apothPhase == 1 && apothGrinds >= 3 && apothDistills < 2 && spotId == inlineApothecaryAlembicSpot.id)
        HouseMiniGameType.QUANTUM_BAKERY ->
            (bakeryStep == 1 && spotId == inlineBakeryOvenSpot.id) ||
                (bakeryStep == 2 && spotId == inlineBakeryBellSpot.id)
        else -> false
    }

    fun triggerHint() {
        when (gameType) {
            HouseMiniGameType.PANTRY_DASH -> {
                val nextMissing = currentPantryRecipe.ingredients.firstOrNull { it !in pantryCollected } ?: return
                val bay = findPantryBayFor(nextMissing) ?: return
                val spot = bay.items.first { it.id == nextMissing }
                hintSpotId = nextMissing
                if (bay.id == pantryBayIndex) {
                    statusText = "Fluff's Hint: Spot $nextMissing — ${spot.clue}"
                    onFocusPoint(spot.cx, spot.cy)
                } else {
                    statusText = "Fluff's Hint: Spin to ${bay.shortTab} (${bay.title}) for $nextMissing!"
                }
            }
            HouseMiniGameType.APOTHECARY_BREW -> {
                if (apothPhase == 0) {
                    val missingId = currentApothRemedy.ingredientIds.firstOrNull { it !in apothFound } ?: return
                    val spot = inlineApothecarySpecimens.firstOrNull { it.id == missingId } ?: return
                    apothUsedHint = true
                    hintSpotId = spot.id
                    statusText = "Fluff sniffs toward ${spot.label}: ${spot.clue}"
                    onFocusPoint(spot.cx, spot.cy)
                } else if (apothPhase == 1) {
                    val target = if (apothGrinds < 3) inlineApothecaryMortarSpot else inlineApothecaryAlembicSpot
                    statusText = if (apothGrinds < 3) {
                        "Tap Tom's Stone Mortar (or Grind below) to powder the herbs!"
                    } else {
                        "Tap the glowing Copper Alembic (or Distill below) to bottle!"
                    }
                    onFocusPoint(target.cx, target.cy)
                }
            }
            HouseMiniGameType.QUANTUM_BAKERY -> {
                if (bakeryStep == 0) {
                    val missingId = currentBakeryOrder.itemIds.firstOrNull { it !in bakeryPicked } ?: return
                    val spot = inlineBakeryItems.firstOrNull { it.id == missingId } ?: return
                    hintSpotId = spot.id
                    statusText = "Tilly points: ${spot.label} — ${spot.clue}"
                    onFocusPoint(spot.cx, spot.cy)
                } else if (bakeryStep == 1) {
                    statusText = "Tap the glowing Brick Oven (or Pull below) in the green sweet spot!"
                    onFocusPoint(inlineBakeryOvenSpot.cx, inlineBakeryOvenSpot.cy)
                } else if (bakeryStep == 2) {
                    statusText = "Tap Tilly's Brass Bell on the counter (or Ring Bell below)!"
                    onFocusPoint(inlineBakeryBellSpot.cx, inlineBakeryBellSpot.cy)
                }
            }
            else -> Unit
        }
    }

    fun onSpotTapped(spot: InlineSceneSpot) {
        if (isComplete) return
        when (gameType) {
            HouseMiniGameType.PANTRY_DASH -> handlePantrySpotTap(spot)
            HouseMiniGameType.APOTHECARY_BREW -> handleApothecarySpotTap(spot)
            HouseMiniGameType.QUANTUM_BAKERY -> handleBakerySpotTap(spot)
            else -> Unit
        }
    }

    private fun handlePantrySpotTap(spot: InlineSceneSpot) {
        val name = spot.id
        if (name in pantryCollected) {
            tapBurst = InlineTapBurst(spot.cx, spot.cy, isHit = true, createdMs = System.currentTimeMillis())
            statusText = "You already gathered $name for ${currentPantryRecipe.title}!"
        } else if (name in currentPantryRecipe.ingredients) {
            pantryCollected.add(name)
            if (hintSpotId == name) hintSpotId = null
            pantryStreak++
            val gained = 50 + (pantryStreak - 1) * 15
            var nextScore = score + gained
            tapBurst = InlineTapBurst(spot.cx, spot.cy, isHit = true, createdMs = System.currentTimeMillis())
            if (pantryCollected.size >= currentPantryRecipe.ingredients.size) {
                val efficiencyBonus = (80 - pantrySpins * 8).coerceAtLeast(25)
                nextScore += efficiencyBonus
                if (pantryRecipeIndex + 1 < inlinePantryRecipes.size) {
                    statusText = "Plated ${currentPantryRecipe.title}! +$efficiencyBonus bonus — next recipe ready!"
                    pantryRecipeIndex++
                    pantryCollected.clear()
                    pantrySpins = 0
                    hintSpotId = null
                    recordPoints(nextScore, commit = true)
                } else {
                    isComplete = true
                    statusText = "Every Sterling pantry recipe gathered straight from the rotating shelves!"
                    recordPoints(nextScore, commit = true)
                }
            } else {
                statusText = "Found ${spot.emoji} $name on the shelf! (+$gained pts)"
                recordPoints(nextScore, commit = true)
            }
        } else {
            pantryStreak = 0
            tapBurst = InlineTapBurst(spot.cx, spot.cy, isHit = false, createdMs = System.currentTimeMillis())
            statusText = "Spotted $name — save it for another recipe and check your checklist above!"
        }
    }

    private fun handleApothecarySpotTap(spot: InlineSceneSpot) {
        if (apothPhase == 1) {
            if (spot.id == inlineApothecaryMortarSpot.id) {
                grindInMortar()
            } else if (spot.id == inlineApothecaryAlembicSpot.id) {
                distillInAlembic()
            }
            return
        }
        if (apothPhase != 0) return

        if (spot.id in apothFound) {
            tapBurst = InlineTapBurst(spot.cx, spot.cy, isHit = true, createdMs = System.currentTimeMillis())
            statusText = "${spot.label} is already on Tom's workbench!"
        } else if (spot.id in currentApothRemedy.ingredientIds) {
            apothFound.add(spot.id)
            if (hintSpotId == spot.id) hintSpotId = null
            tapBurst = InlineTapBurst(spot.cx, spot.cy, isHit = true, createdMs = System.currentTimeMillis())
            recordPoints(score + 50, commit = true)
            if (apothFound.size >= currentApothRemedy.ingredientIds.size) {
                apothPhase = 1
                apothGrinds = 0
                apothDistills = 0
                statusText = "All specimens gathered! Tap the Stone Mortar (or Grind below) & Copper Alembic to brew!"
                onFocusPoint(inlineApothecaryMortarSpot.cx, inlineApothecaryMortarSpot.cy)
            } else {
                statusText = "Found ${spot.emoji} ${spot.label}! (+50 pts)"
            }
        } else {
            tapBurst = InlineTapBurst(spot.cx, spot.cy, isHit = false, createdMs = System.currentTimeMillis())
            statusText = "That's ${spot.label} — not needed for ${currentApothRemedy.title}."
        }
    }

    fun grindInMortar() {
        if (apothPhase != 1 || apothGrinds >= 3) return
        apothGrinds++
        tapBurst = InlineTapBurst(inlineApothecaryMortarSpot.cx, inlineApothecaryMortarSpot.cy, isHit = true, createdMs = System.currentTimeMillis())
        recordPoints(score + 15, commit = true)
        statusText = if (apothGrinds < 3) {
            "Crunch! Grinding herbs & minerals ($apothGrinds/3)..."
        } else {
            onFocusPoint(inlineApothecaryAlembicSpot.cx, inlineApothecaryAlembicSpot.cy)
            "Finely powdered! Now tap the glowing Copper Alembic (or Distill below) twice!"
        }
    }

    fun distillInAlembic() {
        if (apothPhase != 1 || apothGrinds < 3 || apothDistills >= 2) return
        apothDistills++
        tapBurst = InlineTapBurst(inlineApothecaryAlembicSpot.cx, inlineApothecaryAlembicSpot.cy, isHit = true, createdMs = System.currentTimeMillis())
        if (apothDistills >= 2) {
            val cleanBonus = if (!apothUsedHint) 40 else 0
            recordPoints(score + 75 + cleanBonus, commit = true)
            if (apothRemedyIndex + 1 < inlineApothecaryRemedies.size) {
                val finishedNote = currentApothRemedy.brewNote
                apothRemedyIndex++
                apothFound.clear()
                apothPhase = 0
                apothGrinds = 0
                apothDistills = 0
                apothUsedHint = false
                hintSpotId = null
                statusText = "Bottled! $finishedNote Next up: ${currentApothRemedy.title}!"
            } else {
                apothPhase = 2
                isComplete = true
                statusText = "All 3 winter remedies brewed and bottled! Tom beams with pride!"
            }
        } else {
            recordPoints(score + 20, commit = true)
            statusText = "Bubble-glow! Copper alembic warming (1/2) — tap once more to bottle!"
        }
    }

    private fun handleBakerySpotTap(spot: InlineSceneSpot) {
        if (bakeryStep == 1 && spot.id == inlineBakeryOvenSpot.id) {
            pullFromBrickOven()
            return
        }
        if (bakeryStep == 2 && spot.id == inlineBakeryBellSpot.id) {
            ringServiceBell()
            return
        }
        if (bakeryStep != 0) return

        if (spot.id in bakeryPicked) {
            tapBurst = InlineTapBurst(spot.cx, spot.cy, isHit = true, createdMs = System.currentTimeMillis())
            statusText = "${spot.label} is already on the pastry tray!"
        } else if (spot.id in currentBakeryOrder.itemIds) {
            pickBakeryItemById(spot.id)
        } else {
            tapBurst = InlineTapBurst(spot.cx, spot.cy, isHit = false, createdMs = System.currentTimeMillis())
            statusText = "Fresh ${spot.label} — delicious, though ${currentBakeryOrder.customer} ordered the items above!"
        }
    }

    fun pickBakeryItemById(itemId: String) {
        if (bakeryStep != 0 || itemId !in currentBakeryOrder.itemIds || itemId in bakeryPicked) return
        val spot = inlineBakeryItems.firstOrNull { it.id == itemId } ?: return
        bakeryPicked.add(itemId)
        if (hintSpotId == itemId) hintSpotId = null
        tapBurst = InlineTapBurst(spot.cx, spot.cy, isHit = true, createdMs = System.currentTimeMillis())
        recordPoints(score + 40, commit = true)
        if (bakeryPicked.size >= currentBakeryOrder.itemIds.size) {
            bakeryStep = 1
            bakeryGaugePos = 0.14f
            bakeryGaugeDir = 1f
            statusText = "Tray ready! Pull from the glowing Brick Oven in the green sweet spot!"
            onFocusPoint(inlineBakeryOvenSpot.cx, inlineBakeryOvenSpot.cy)
        } else {
            statusText = "Plated ${spot.emoji} ${spot.label}! (+40 pts)"
        }
    }

    fun pullFromBrickOven() {
        if (bakeryStep != 1) return
        val inSweetSpot = bakeryGaugePos in 0.36f..0.64f
        val bonus = if (inSweetSpot) 90 else 45
        val label = if (inSweetSpot) "Perfect Quantum Bake!" else "Cozy Warm Bake!"
        tapBurst = InlineTapBurst(inlineBakeryOvenSpot.cx, inlineBakeryOvenSpot.cy, isHit = true, createdMs = System.currentTimeMillis())
        recordPoints(score + bonus, commit = true)
        bakeryStep = 2
        statusText = "$label (+$bonus pts) Tap Tilly's Brass Bell on the counter to serve ${currentBakeryOrder.customer}!"
        onFocusPoint(inlineBakeryBellSpot.cx, inlineBakeryBellSpot.cy)
    }

    fun ringServiceBell() {
        if (bakeryStep != 2) return
        tapBurst = InlineTapBurst(inlineBakeryBellSpot.cx, inlineBakeryBellSpot.cy, isHit = true, createdMs = System.currentTimeMillis())
        recordPoints(score + 60, commit = true)
        if (bakeryOrderIndex + 1 < inlineBakeryOrders.size) {
            bakeryOrderIndex++
            bakeryPicked.clear()
            hintSpotId = null
            bakeryStep = 0
            statusText = "Ding! Served! Next guest: ${currentBakeryOrder.customer}!"
        } else {
            bakeryStep = 3
            isComplete = true
            statusText = "Ding-ding! Every guest at Tilly's Rising Spoon left smiling!"
        }
    }

    companion object {
        private fun defaultPromptFor(type: HouseMiniGameType): String = when (type) {
            HouseMiniGameType.PANTRY_DASH -> "Zoom, pan & tap each ingredient right on the pantry shelves!"
            HouseMiniGameType.APOTHECARY_BREW -> "Zoom, pan & tap the requested herbs, tinctures & crystals on Tom's shelves!"
            HouseMiniGameType.QUANTUM_BAKERY -> "Zoom, pan & tap the ordered pastries in Tilly's display case or counter cloche!"
            else -> ""
        }
    }
}

@Composable
internal fun rememberInlineSceneMiniGameController(
    gameType: HouseMiniGameType?,
    bestScore: Int,
    onScoreCommit: (HouseMiniGameType, Int) -> Unit,
    onFocusPoint: (Float, Float) -> Unit
): InlineSceneMiniGameController? {
    val controller = remember(gameType) {
        if (gameType != null && gameType.isInlineSceneGame) {
            InlineSceneMiniGameController(
                gameType = gameType,
                initialBestScore = bestScore,
                onScoreCommit = onScoreCommit,
                onFocusPoint = onFocusPoint
            )
        } else {
            null
        }
    }
    LaunchedEffect(controller, bestScore) {
        if (controller != null && bestScore > controller.bestScore) {
            controller.bestScore = bestScore
        }
    }
    // Gentle oscillating Brick Oven warmth gauge when Quantum Bakery is in step 1
    LaunchedEffect(controller, controller?.bakeryStep) {
        if (controller != null && controller.gameType == HouseMiniGameType.QUANTUM_BAKERY && controller.bakeryStep == 1) {
            while (controller.bakeryStep == 1) {
                delay(24L)
                val next = controller.bakeryGaugePos + controller.bakeryGaugeDir * 0.017f
                if (next >= 0.96f) {
                    controller.bakeryGaugePos = 0.96f
                    controller.bakeryGaugeDir = -1f
                } else if (next <= 0.04f) {
                    controller.bakeryGaugePos = 0.04f
                    controller.bakeryGaugeDir = 1f
                } else {
                    controller.bakeryGaugePos = next
                }
            }
        }
    }
    // Auto-expire short tap burst sparkles
    LaunchedEffect(controller, controller?.tapBurst) {
        if (controller?.tapBurst != null) {
            delay(950L)
            controller.tapBurst = null
        }
    }
    return controller
}

/**
 * Renders directly INSIDE the zoomed/panned Box of ZoomableDominiSceneViewport
 * so every specimen, pastry, pantry jar, glow halo, and hint spotlight scales 1:1 with the artwork.
 */
@Composable
internal fun InlineSceneZoomedTargetLayer(
    controller: InlineSceneMiniGameController,
    contentW: Int,
    contentH: Int,
    minTouchPx: Int,
    hintPulse: Float,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val spots = controller.activeSceneSpots()

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Visual markers canvas (green found halos, pulsing golden hint/beacon spotlights, tap bursts)
        Canvas(modifier = Modifier.fillMaxSize()) {
            spots.forEach { spot ->
                val cx = spot.cx * size.width
                val cy = spot.cy * size.height
                val radius = (minOf(spot.w * size.width, spot.h * size.height) * 0.44f).coerceIn(20f, 56f)
                val isFound = controller.isSpotFound(spot.id)
                val isHinted = controller.hintSpotId == spot.id && !isFound
                val isBeacon = controller.isSpotActionBeacon(spot.id)

                if (isFound) {
                    drawCircle(
                        color = Color(0xFF4CAF50).copy(alpha = 0.24f),
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFFA5D6A7).copy(alpha = 0.92f),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.5f)
                    )
                    drawLine(
                        color = Color(0xFFE8F5E9),
                        start = Offset(cx - radius * 0.34f, cy + radius * 0.02f),
                        end = Offset(cx - radius * 0.06f, cy + radius * 0.28f),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFE8F5E9),
                        start = Offset(cx - radius * 0.06f, cy + radius * 0.28f),
                        end = Offset(cx + radius * 0.36f, cy - radius * 0.26f),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                } else if (isHinted || isBeacon) {
                    val ringRadius = radius * (1.0f + hintPulse * 0.26f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFD54F).copy(alpha = 0.38f + hintPulse * 0.20f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = ringRadius * 1.35f
                        ),
                        radius = ringRadius * 1.35f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFFFFE082).copy(alpha = 0.94f),
                        radius = ringRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4.2f)
                    )
                }
            }

            controller.tapBurst?.let { eff ->
                val age = ((System.currentTimeMillis() - eff.createdMs) / 950f).coerceIn(0f, 1f)
                val alpha = (1f - age).coerceIn(0f, 1f)
                val ex = eff.nx * size.width
                val ey = eff.ny * size.height
                if (eff.isHit) {
                    drawCircle(
                        color = Color(0xFFFFD54F).copy(alpha = alpha * 0.9f),
                        radius = 20f + age * 44f,
                        center = Offset(ex, ey),
                        style = Stroke(width = 4f)
                    )
                    for (k in 0 until 8) {
                        val ang = (k * Math.PI / 4.0) + age * 0.85
                        val sr = 14f + age * 36f
                        drawCircle(
                            color = Color(0xFFFFF59D).copy(alpha = alpha),
                            radius = 4.5f * (1f - age * 0.5f),
                            center = Offset(
                                ex + (cos(ang) * sr).toFloat(),
                                ey + (sin(ang) * sr).toFloat()
                            )
                        )
                    }
                } else {
                    drawCircle(
                        color = Color(0xFFFFCCBC).copy(alpha = alpha * 0.75f),
                        radius = 12f + age * 26f,
                        center = Offset(ex, ey),
                        style = Stroke(width = 3f)
                    )
                }
            }
        }

        // 2. Positioned hitboxes matching exact zoomed coordinates (coexists cleanly with pinch-zoom & pan!)
        spots.forEach { spot ->
            val boxW = (spot.w * contentW).roundToInt().coerceAtLeast(minTouchPx)
            val boxH = (spot.h * contentH).roundToInt().coerceAtLeast(minTouchPx)
            val clampedX = (spot.cx * contentW - boxW / 2f).roundToInt().coerceIn(0, (contentW - boxW).coerceAtLeast(0))
            val clampedY = (spot.cy * contentH - boxH / 2f).roundToInt().coerceIn(0, (contentH - boxH).coerceAtLeast(0))
            val boxWDp = with(density) { boxW.toDp() }
            val boxHDp = with(density) { boxH.toDp() }

            val interactionSource = remember(controller.gameType, spot.id) { MutableInteractionSource() }
            val isHovered by interactionSource.collectIsHoveredAsState()
            val isPressed by interactionSource.collectIsPressedAsState()

            Box(
                modifier = Modifier
                    .offset { IntOffset(clampedX, clampedY) }
                    .size(boxWDp, boxHDp)
                    .hoverable(interactionSource = interactionSource)
                    .semantics { contentDescription = "Tap ${spot.label}" }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button
                    ) { controller.onSpotTapped(spot) }
                    .testTag("inline_spot_${spot.id}")
            ) {
                if (isHovered || isPressed) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                BrassLight.copy(alpha = if (isPressed) 0.24f else 0.12f),
                                RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = if (isPressed) 2.dp else 1.4.dp,
                                color = BrassLight.copy(alpha = if (isPressed) 0.92f else 0.7f),
                                shape = RoundedCornerShape(10.dp)
                            )
                    )
                }
            }
        }
    }
}

/**
 * Compact, translucent top HUD banner docked right below the top bar during an inline room game.
 * Leaves the full room artwork open for zooming, panning, and tapping!
 */
@Composable
internal fun InlineSceneTopHudOverlay(
    controller: InlineSceneMiniGameController,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val headerTitle = when (controller.gameType) {
        HouseMiniGameType.PANTRY_DASH ->
            "Recipe ${controller.pantryRecipeIndex + 1}/${inlinePantryRecipes.size}: ${controller.currentPantryRecipe.title}"
        HouseMiniGameType.APOTHECARY_BREW ->
            "Remedy ${controller.apothRemedyIndex + 1}/${inlineApothecaryRemedies.size}: ${controller.currentApothRemedy.title}"
        HouseMiniGameType.QUANTUM_BAKERY ->
            "Order ${controller.bakeryOrderIndex + 1}/${inlineBakeryOrders.size}: ${controller.currentBakeryOrder.customerEmoji} ${controller.currentBakeryOrder.customer}"
        else -> controller.gameType.title
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SlateDeep.copy(alpha = 0.92f),
        border = BorderStroke(1.3.dp, BrassMid),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("inline_game_top_hud_${controller.gameType.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrassLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Score ${controller.score} • Best ${controller.bestScore} • Pinch or +/- to zoom",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CreamMutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!controller.isComplete) {
                    Surface(
                        onClick = { controller.triggerHint() },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1D3557),
                        border = BorderStroke(1.dp, Color(0xFF81D4FA)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("inline_game_hint_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Hint",
                                tint = Color(0xFF81D4FA),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Hint",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneText
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        controller.commitBeforeExit()
                        onExit()
                    },
                    modifier = Modifier.testTag("inline_game_exit_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Exit ${controller.gameType.title}",
                        tint = ChampagneText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Horizontal scrollable checklist chips (stays single-row so artwork stays maximally visible!)
            if (!controller.isComplete) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (controller.gameType) {
                        HouseMiniGameType.PANTRY_DASH -> {
                            controller.currentPantryRecipe.ingredients.forEach { ing ->
                                val gotIt = ing in controller.pantryCollected
                                val isHinted = controller.hintSpotId == ing && !gotIt
                                InlineChecklistChip(
                                    label = ing,
                                    collected = gotIt,
                                    highlighted = isHinted
                                )
                            }
                            if (controller.pantryStreak > 1) {
                                InlineChecklistChip(
                                    label = "Streak ×${controller.pantryStreak}",
                                    collected = true,
                                    highlighted = false
                                )
                            }
                        }
                        HouseMiniGameType.APOTHECARY_BREW -> {
                            controller.currentApothRemedy.ingredientIds.forEach { id ->
                                val spec = inlineApothecarySpecimens.firstOrNull { it.id == id } ?: return@forEach
                                val gotIt = id in controller.apothFound
                                val isHinted = controller.hintSpotId == id && !gotIt
                                InlineChecklistChip(
                                    label = "${spec.emoji} ${spec.label}",
                                    collected = gotIt,
                                    highlighted = isHinted
                                )
                            }
                        }
                        HouseMiniGameType.QUANTUM_BAKERY -> {
                            controller.currentBakeryOrder.itemIds.forEach { id ->
                                val item = inlineBakeryItems.firstOrNull { it.id == id } ?: return@forEach
                                val picked = id in controller.bakeryPicked
                                val isHinted = controller.hintSpotId == id && !picked
                                InlineChecklistChip(
                                    label = "${item.emoji} ${item.label}",
                                    collected = picked,
                                    highlighted = isHinted,
                                    onClick = if (!picked && controller.bakeryStep == 0) {
                                        { controller.pickBakeryItemById(id) }
                                    } else {
                                        null
                                    }
                                )
                            }
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineChecklistChip(
    label: String,
    collected: Boolean,
    highlighted: Boolean,
    onClick: (() -> Unit)? = null
) {
    val bg = when {
        collected -> EvergreenPine.copy(alpha = 0.90f)
        highlighted -> Color(0xFF4A3514)
        else -> WoodDark
    }
    val borderColor = when {
        collected -> Color(0xFF81C784)
        highlighted -> BrassLight
        else -> BrassMid.copy(alpha = 0.6f)
    }
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (collected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Found",
                    tint = Color(0xFFA5D6A7),
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (collected) Color(0xFFC8E6C9) else ChampagneText,
                maxLines = 1
            )
        }
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            color = bg,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.heightIn(min = 36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) { content() }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = bg,
            border = BorderStroke(1.dp, borderColor)
        ) {
            content()
        }
    }
}

/**
 * Renders cleanly inside the dedicated black bottom dock right above the Zoom Out/Fit/In controls,
 * so the player's room artwork is NEVER obscured by pop-out dialogs!
 */
@Composable
internal fun InlineSceneBottomDockPanel(
    controller: InlineSceneMiniGameController,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Completion summary right inside the bottom dock
        if (controller.isComplete) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EvergreenPine.copy(alpha = 0.94f),
                border = BorderStroke(1.4.dp, BrassLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inline_game_complete_banner")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "★ ${controller.gameType.title} Complete! • ${controller.score} pts (Best: ${controller.bestScore})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrassLight
                    )
                    Text(
                        text = controller.statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampagneText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { controller.reset() },
                            border = BorderStroke(1.2.dp, BrassLight),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("inline_game_replay_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = BrassLight, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Play Again", color = ChampagneText, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                controller.commitBeforeExit()
                                onExit()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassLight,
                                contentColor = ParchmentInk
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("inline_game_done_button")
                        ) {
                            Text("Back to Room", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
            return
        }

        // Live status line
        Text(
            text = controller.statusText,
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // Contextual controls per game
        when (controller.gameType) {
            HouseMiniGameType.PANTRY_DASH -> {
                val hintedBayId = controller.hintSpotId?.let { controller.findPantryBayFor(it)?.id }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = { controller.spinPantryBay(-1) },
                        shape = CircleShape,
                        color = WoodHighlight,
                        border = BorderStroke(1.2.dp, BrassLight),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("inline_pantry_spin_left")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Spin Pantry Left",
                                tint = ChampagneText,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        inlinePantryBays.forEach { bay ->
                            val selected = bay.id == controller.pantryBayIndex
                            val isHintBay = hintedBayId == bay.id && !selected
                            Surface(
                                onClick = { controller.selectPantryBay(bay.id) },
                                shape = RoundedCornerShape(999.dp),
                                color = when {
                                    selected -> BrassMid
                                    isHintBay -> Color(0xFF4A3514)
                                    else -> SlateCard
                                },
                                border = BorderStroke(
                                    1.2.dp,
                                    when {
                                        selected -> BrassLight
                                        isHintBay -> Color(0xFFFFD54F)
                                        else -> BrassMid.copy(alpha = 0.45f)
                                    }
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("inline_pantry_bay_${bay.id}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = if (isHintBay) "★ ${bay.shortTab}" else bay.shortTab,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) ParchmentInk else ChampagneText
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        onClick = { controller.spinPantryBay(1) },
                        shape = CircleShape,
                        color = WoodHighlight,
                        border = BorderStroke(1.2.dp, BrassLight),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("inline_pantry_spin_right")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Spin Pantry Right",
                                tint = ChampagneText,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            HouseMiniGameType.APOTHECARY_BREW -> {
                if (controller.apothPhase == 1) {
                    val progress = ((controller.apothGrinds + controller.apothDistills) / 5f).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        color = Color(0xFF81C784),
                        trackColor = SlateCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { controller.grindInMortar() },
                            enabled = controller.apothGrinds < 3,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassLight,
                                contentColor = ParchmentInk
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("inline_apothecary_grind_button")
                        ) {
                            Text(
                                text = if (controller.apothGrinds < 3) "🥣 Grind (${controller.apothGrinds}/3)" else "✓ Ground!",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                        Button(
                            onClick = { controller.distillInAlembic() },
                            enabled = controller.apothGrinds >= 3 && controller.apothDistills < 2,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("inline_apothecary_distill_button")
                        ) {
                            Text(
                                text = "⚗️ Distill (${controller.apothDistills}/2)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            HouseMiniGameType.QUANTUM_BAKERY -> {
                if (controller.bakeryStep == 1) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .border(1.2.dp, BrassMid, RoundedCornerShape(11.dp))
                    ) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF3E2723), Color(0xFF795548), Color(0xFFFF8F00), Color(0xFF795548), Color(0xFF3E2723))
                            )
                        )
                        drawRoundRect(
                            color = Color(0xAA66BB6A),
                            topLeft = Offset(size.width * 0.36f, 2f),
                            size = Size(size.width * 0.28f, size.height - 4f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        val nx = controller.bakeryGaugePos * size.width
                        drawRoundRect(
                            color = Color(0xFFFFF8E1),
                            topLeft = Offset(nx - 5f, 1f),
                            size = Size(10f, size.height - 2f),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                    }
                    Button(
                        onClick = { controller.pullFromBrickOven() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassLight,
                            contentColor = ParchmentInk
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("inline_bakery_pull_oven_button")
                    ) {
                        Text(
                            text = "🔥 Pull Pastries from Brick Oven",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                } else if (controller.bakeryStep == 2) {
                    Button(
                        onClick = { controller.ringServiceBell() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("inline_bakery_ring_bell_button")
                    ) {
                        Text(
                            text = "🔔 Ring Tilly's Brass Service Bell!",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            else -> Unit
        }
    }
}
