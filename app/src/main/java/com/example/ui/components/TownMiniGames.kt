package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.delay

// =============================================================================
// 1. TOM'S APOTHECARY — HERB & CRYSTAL REMEDY BREWING (IN-SCENE SEARCH + CRAFT)
// =============================================================================

private data class ApothecarySpecimen(
    val id: String,
    val name: String,
    val emoji: String,
    val cx: Float,
    val cy: Float,
    val w: Float,
    val h: Float,
    val clue: String
)

private data class ApothecaryRemedy(
    val title: String,
    val recipient: String,
    val ingredientIds: List<String>,
    val brewNote: String
)

private val apothecarySpecimens = listOf(
    ApothecarySpecimen("arnica_tincture", "Arnica Tincture", "🧴", 0.295f, 0.49f, 0.08f, 0.15f, "Amber bottle on the left of the stained-glass counter."),
    ApothecarySpecimen("comfrey_extract", "Comfrey Extract", "🌿", 0.335f, 0.49f, 0.07f, 0.15f, "Middle glass apothecary bottle beside Arnica."),
    ApothecarySpecimen("willow_tonic", "Willow Tonic", "🍃", 0.365f, 0.49f, 0.07f, 0.15f, "Greenish glass bottle just left of the stone mortar."),
    ApothecarySpecimen("citrine_geode", "Citrine Geode", "🧡", 0.365f, 0.175f, 0.12f, 0.13f, "Glowing orange crystal cluster on the upper wooden shelf."),
    ApothecarySpecimen("malachite", "Emerald Malachite", "💚", 0.31f, 0.39f, 0.10f, 0.11f, "Bright green mineral specimen on the middle-left shelf."),
    ApothecarySpecimen("quartz_fluorite", "Quartz & Fluorite", "💎", 0.89f, 0.44f, 0.15f, 0.14f, "Tall white quartz & blue fluorite on the top shelf of the right crystal case."),
    ApothecarySpecimen("amethyst_geode", "Amethyst Geode", "🔮", 0.84f, 0.55f, 0.11f, 0.12f, "Deep purple geode inside the middle of the right glass display case."),
    ApothecarySpecimen("labradorite", "Blue Labradorite", "💙", 0.92f, 0.635f, 0.12f, 0.13f, "Iridescent glowing blue stone on the lower-right shelf of the crystal case."),
    ApothecarySpecimen("fresh_fern", "Potted Fern", "🪴", 0.505f, 0.465f, 0.12f, 0.14f, "Lush green fern sitting right beside Tom's stone mortar."),
    ApothecarySpecimen("ammonite_geode", "Ammonite Fossil", "🐚", 0.09f, 0.69f, 0.17f, 0.21f, "Spiral fossil & sparkling geode under the glass dome on the front-left table.")
)

private val apothecaryRemedies = listOf(
    ApothecaryRemedy(
        title = "Snow-Trail Ankle Salve",
        recipient = "For Lyra's snowy walk home",
        ingredientIds = listOf("arnica_tincture", "fresh_fern", "malachite"),
        brewNote = "Cool sage-green mineral salve smelling of pine and mountain stone!"
    ),
    ApothecaryRemedy(
        title = "Wintergreen Crystal Elixir",
        recipient = "For Tilly's busy bakery morning",
        ingredientIds = listOf("willow_tonic", "citrine_geode", "amethyst_geode"),
        brewNote = "Warm amber tonic shimmering with gentle citrine and amethyst light!"
    ),
    ApothecaryRemedy(
        title = "Aurora Resonance Tonic",
        recipient = "For Fluff & Faraday's bedrock crystals",
        ingredientIds = listOf("comfrey_extract", "quartz_fluorite", "labradorite", "ammonite_geode"),
        brewNote = "Sapphire-tinted elixir humming softly like winter starlight!"
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApothecaryBrewGameContent(
    bestScore: Int,
    onScoreChanged: (Int, Boolean) -> Unit,
    onExit: () -> Unit
) {
    var remedyIndex by remember { mutableIntStateOf(0) }
    val foundIds = remember { mutableStateListOf<String>() }
    var brewStage by remember { mutableIntStateOf(0) } // 0 = gather, 1 = mortar/alembic, 2 = all done
    var mortarGrinds by remember { mutableIntStateOf(0) }
    var alembicPulses by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var usedHintThisRound by remember { mutableStateOf(false) }
    var hintSpecimenId by remember { mutableStateOf<String?>(null) }
    var missPoint by remember { mutableStateOf<Offset?>(null) }
    var statusText by remember {
        mutableStateOf("Tap the glowing herbs, tinctures & crystals right on Tom's Apothecary shelves!")
    }

    val currentRemedy = apothecaryRemedies[remedyIndex.coerceAtMost(apothecaryRemedies.lastIndex)]
    val neededSpecimens = remember(remedyIndex) {
        currentRemedy.ingredientIds.mapNotNull { id -> apothecarySpecimens.firstOrNull { it.id == id } }
    }

    LaunchedEffect(missPoint) {
        if (missPoint != null) {
            delay(520)
            missPoint = null
        }
    }

    fun startFreshSession() {
        remedyIndex = 0
        foundIds.clear()
        brewStage = 0
        mortarGrinds = 0
        alembicPulses = 0
        score = 0
        usedHintThisRound = false
        hintSpecimenId = null
        statusText = "Tap the herbs, tinctures & crystals inside Tom's Apothecary!"
        onScoreChanged(0, false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Prescription Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SlateCard,
            border = BorderStroke(1.dp, BrassMid.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Remedy ${remedyIndex + 1}/${apothecaryRemedies.size} • ${currentRemedy.title}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = BrassLight
                        )
                        Text(
                            text = currentRemedy.recipient,
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamMutedText
                        )
                    }
                    if (brewStage == 0) {
                        OutlinedButton(
                            onClick = {
                                val nextMissing = neededSpecimens.firstOrNull { it.id !in foundIds }
                                if (nextMissing != null) {
                                    usedHintThisRound = true
                                    hintSpecimenId = nextMissing.id
                                    statusText = "Fluff sniffs toward ${nextMissing.name}: ${nextMissing.clue}"
                                }
                            },
                            border = BorderStroke(1.dp, BrassLight),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("apothecary_fluff_hint_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Fluff Hint",
                                tint = BrassLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Fluff Hint", color = ChampagneText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    neededSpecimens.forEach { spec ->
                        val collected = spec.id in foundIds
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (collected) EvergreenPine else WoodDark,
                            border = BorderStroke(
                                1.dp,
                                if (collected) Color(0xFF81C784) else BrassMid.copy(alpha = 0.55f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(spec.emoji, fontSize = 14.sp)
                                Text(
                                    text = spec.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (collected) Color(0xFFC8E6C9) else ChampagneText,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (collected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Found",
                                        tint = Color(0xFF81C784),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Illustrated Apothecary Scene (exact 4:3 image aspect)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(16.dp))
                .border(1.5.dp, BrassMid, RoundedCornerShape(16.dp))
                .testTag("apothecary_search_scene")
                .pointerInput(remedyIndex, brewStage, foundIds.size) {
                    detectTapGestures { tap ->
                        if (brewStage != 0) return@detectTapGestures
                        val nx = tap.x / size.width.toFloat().coerceAtLeast(1f)
                        val ny = tap.y / size.height.toFloat().coerceAtLeast(1f)
                        val hit = neededSpecimens.firstOrNull { spec ->
                            spec.id !in foundIds &&
                                abs(nx - spec.cx) <= (spec.w * 0.68f).coerceAtLeast(0.065f) &&
                                abs(ny - spec.cy) <= (spec.h * 0.68f).coerceAtLeast(0.075f)
                        }
                        if (hit != null) {
                            foundIds.add(hit.id)
                            if (hintSpecimenId == hit.id) hintSpecimenId = null
                            score += 50
                            onScoreChanged(score, true)
                            if (foundIds.size >= neededSpecimens.size) {
                                brewStage = 1
                                mortarGrinds = 0
                                alembicPulses = 0
                                statusText = "All specimens gathered! Grind them in Tom's stone mortar & distill in the copper alembic!"
                            } else {
                                statusText = "Found ${hit.emoji} ${hit.name}! (+50 pts)"
                            }
                        } else {
                            val clickedOther = apothecarySpecimens.firstOrNull { spec ->
                                abs(nx - spec.cx) <= spec.w * 0.6f && abs(ny - spec.cy) <= spec.h * 0.6f
                            }
                            missPoint = Offset(nx, ny)
                            statusText = if (clickedOther != null && clickedOther.id in foundIds) {
                                "${clickedOther.name} is already on the bench!"
                            } else if (clickedOther != null) {
                                "That's ${clickedOther.name} — not needed for ${currentRemedy.title}."
                            } else {
                                "Keep scanning the herb bottles, glowing shelves, and crystal case — or tap Fluff Hint!"
                            }
                        }
                    }
                }
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_room_apothecary_cellar),
                contentDescription = "Tom's Faraday Falls Apothecary shelves and crystal display case",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                neededSpecimens.forEach { spec ->
                    val center = Offset(spec.cx * size.width, spec.cy * size.height)
                    val radius = (spec.w.coerceAtLeast(spec.h) * 0.42f * size.minDimension).coerceIn(18f, 44f)
                    if (spec.id in foundIds) {
                        drawCircle(
                            color = Color(0x554CAF50),
                            radius = radius,
                            center = center
                        )
                        drawCircle(
                            color = Color(0xFF81C784),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 3.5f)
                        )
                    } else if (spec.id == hintSpecimenId) {
                        drawCircle(
                            color = Color(0x44FFD54F),
                            radius = radius * 1.25f,
                            center = center
                        )
                        drawCircle(
                            color = BrassLight,
                            radius = radius * 1.25f,
                            center = center,
                            style = Stroke(width = 4.5f)
                        )
                    }
                }
                missPoint?.let { pt ->
                    drawCircle(
                        color = Color(0xAAFFAB91),
                        radius = 22f,
                        center = Offset(pt.x * size.width, pt.y * size.height),
                        style = Stroke(width = 3f)
                    )
                }
            }
        }

        Text(
            text = statusText,
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // Phase B: Mortar & Copper Alembic Crafting Bench
        AnimatedVisibility(visible = brewStage == 1, enter = fadeIn(), exit = fadeOut()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WoodDark,
                border = BorderStroke(1.5.dp, BrassLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Mortar & Copper Alembic Bench",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrassLight
                    )
                    val totalSteps = 5f
                    val progress = ((mortarGrinds + alembicPulses) / totalSteps).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        color = Color(0xFF81C784),
                        trackColor = SlateCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (mortarGrinds < 3) {
                                    mortarGrinds++
                                    score += 15
                                    onScoreChanged(score, true)
                                    statusText = if (mortarGrinds < 3) {
                                        "Crunch! Grinding herbs & minerals ($mortarGrinds/3)..."
                                    } else {
                                        "Finely powdered! Now distill twice in the glowing Copper Alembic!"
                                    }
                                }
                            },
                            enabled = mortarGrinds < 3,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassLight,
                                contentColor = ParchmentInk
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("apothecary_grind_button")
                        ) {
                            Text(
                                text = if (mortarGrinds < 3) "🥣 Grind ($mortarGrinds/3)" else "✓ Ground!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = {
                                if (mortarGrinds >= 3 && alembicPulses < 2) {
                                    alembicPulses++
                                    if (alembicPulses >= 2) {
                                        val cleanBonus = if (!usedHintThisRound) 40 else 0
                                        score += 75 + cleanBonus
                                        onScoreChanged(score, true)
                                        if (remedyIndex + 1 < apothecaryRemedies.size) {
                                            val finishedNote = currentRemedy.brewNote
                                            remedyIndex++
                                            foundIds.clear()
                                            brewStage = 0
                                            mortarGrinds = 0
                                            alembicPulses = 0
                                            usedHintThisRound = false
                                            hintSpecimenId = null
                                            statusText = "Bottled! $finishedNote Next up: ${apothecaryRemedies[remedyIndex].title}!"
                                        } else {
                                            brewStage = 2
                                            statusText = "All 3 winter remedies brewed and bottled! Tom beams with pride!"
                                        }
                                    } else {
                                        score += 20
                                        onScoreChanged(score, true)
                                        statusText = "Bubble-glow! Copper alembic warming (1/2) — tap once more to bottle!"
                                    }
                                }
                            },
                            enabled = mortarGrinds >= 3 && alembicPulses < 2,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("apothecary_distill_button")
                        ) {
                            Text(
                                text = "⚗️ Distill ($alembicPulses/2)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Completion Banner
        if (brewStage == 2) {
            TownGameCompleteCard(
                headline = "Master Apothecary Batch Complete!",
                summary = "You gathered every herb & crystal across Tom's shelves and distilled all 3 remedies for $score pts (Best: ${maxOf(score, bestScore)}).",
                replayLabel = "Brew Fresh Remedies",
                onReplay = ::startFreshSession,
                onExit = onExit
            )
        }
    }
}

// =============================================================================
// 2. TILLY'S RISING SPOON — QUANTUM BAKERY ORDERS (SCENE PICK + OVEN RHYTHM)
// =============================================================================

private data class BakeryMenuItem(
    val id: String,
    val name: String,
    val emoji: String,
    val cx: Float,
    val cy: Float,
    val w: Float,
    val h: Float,
    val spotClue: String
)

private data class BakeryOrderTicket(
    val customer: String,
    val customerEmoji: String,
    val requestLine: String,
    val itemIds: List<String>
)

private val bakeryMenuItems = listOf(
    BakeryMenuItem("croissant", "Schrödinger's Croissant", "🥐", 0.165f, 0.495f, 0.16f, 0.11f, "Top shelf of the curved glass display case."),
    BakeryMenuItem("turnover", "Newton's Apple Turnover", "🥧", 0.245f, 0.50f, 0.11f, 0.11f, "Top-right shelf inside the curved glass case."),
    BakeryMenuItem("muffin", "Heisenberg Muffin", "🧁", 0.145f, 0.575f, 0.13f, 0.11f, "Middle-left tier inside the pastry case."),
    BakeryMenuItem("berry_tart", "Quantum Berry Tart", "🍓", 0.23f, 0.585f, 0.12f, 0.11f, "Middle-right berry tarts in the glass case."),
    BakeryMenuItem("quantum_club", "Shortcake & Club", "🍰", 0.18f, 0.655f, 0.20f, 0.11f, "Bottom tier of the glowing glass pastry case."),
    BakeryMenuItem("cookie_cloche", "Cookie Cloche", "🍪", 0.175f, 0.355f, 0.11f, 0.13f, "Tall glass cake dome perched on top of the pastry case."),
    BakeryMenuItem("counter_tart", "Warm Counter Tart", "🍮", 0.675f, 0.49f, 0.12f, 0.13f, "Glass cloche sitting on the brass counter right of the oven.")
)

private val bakeryOrders = listOf(
    BakeryOrderTicket(
        customer = "Lyra & Fluff",
        customerEmoji = "🦊",
        requestLine = "\"Warm flaky classics before exploring Main Street!\"",
        itemIds = listOf("croissant", "cookie_cloche")
    ),
    BakeryOrderTicket(
        customer = "Tom from the Apothecary",
        customerEmoji = "🌿",
        requestLine = "\"An apple turnover and a berry tart for the shop counter!\"",
        itemIds = listOf("turnover", "berry_tart")
    ),
    BakeryOrderTicket(
        customer = "Finn Sterling",
        customerEmoji = "🧣",
        requestLine = "\"Give me the Heisenberg Muffin, Shortcake, and Counter Tart!\"",
        itemIds = listOf("muffin", "quantum_club", "counter_tart")
    ),
    BakeryOrderTicket(
        customer = "Tilly's Solstice Rush",
        customerEmoji = "✨",
        requestLine = "\"Three quantum favorites fresh from the brick oven!\"",
        itemIds = listOf("croissant", "turnover", "muffin")
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuantumBakeryGameContent(
    bestScore: Int,
    onScoreChanged: (Int, Boolean) -> Unit,
    onExit: () -> Unit
) {
    var orderIndex by remember { mutableIntStateOf(0) }
    val pickedIds = remember { mutableStateListOf<String>() }
    var step by remember { mutableIntStateOf(0) } // 0 = pick, 1 = oven warmth, 2 = ring bell, 3 = done
    var gaugePos by remember { mutableFloatStateOf(0.2f) }
    var gaugeDir by remember { mutableFloatStateOf(1f) }
    var lastBakeQuality by remember { mutableStateOf("") }
    var hintItemId by remember { mutableStateOf<String?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var statusText by remember {
        mutableStateOf("Tap the ordered pastries in Tilly's display case or counter cloche!")
    }

    val currentOrder = bakeryOrders[orderIndex.coerceAtMost(bakeryOrders.lastIndex)]
    val orderItems = remember(orderIndex) {
        currentOrder.itemIds.mapNotNull { id -> bakeryMenuItems.firstOrNull { it.id == id } }
    }

    // Gentle oscillating oven warmth gauge when step == 1
    LaunchedEffect(step) {
        if (step == 1) {
            gaugePos = 0.12f
            gaugeDir = 1f
            while (step == 1) {
                delay(24)
                val next = gaugePos + gaugeDir * 0.017f
                if (next >= 0.96f) {
                    gaugePos = 0.96f
                    gaugeDir = -1f
                } else if (next <= 0.04f) {
                    gaugePos = 0.04f
                    gaugeDir = 1f
                } else {
                    gaugePos = next
                }
            }
        }
    }

    fun pickItem(item: BakeryMenuItem) {
        if (step != 0) return
        if (item.id !in currentOrder.itemIds || item.id in pickedIds) return
        pickedIds.add(item.id)
        if (hintItemId == item.id) hintItemId = null
        score += 40
        onScoreChanged(score, true)
        if (pickedIds.size >= orderItems.size) {
            step = 1
            statusText = "Tray ready! Pull from the glowing Brick Oven in the golden zone for a Perfect Quantum Bake!"
        } else {
            statusText = "Plated ${item.emoji} ${item.name}! (+40 pts)"
        }
    }

    fun pullFromOven() {
        if (step != 1) return
        val inSweetSpot = gaugePos in 0.36f..0.64f
        val bonus = if (inSweetSpot) 90 else 45
        lastBakeQuality = if (inSweetSpot) "Perfect Quantum Bake! (+$bonus)" else "Cozy Warm Bake! (+$bonus)"
        score += bonus
        onScoreChanged(score, true)
        step = 2
        statusText = "$lastBakeQuality Tap Tilly's Brass Bell to serve ${currentOrder.customer}!"
    }

    fun ringServiceBell() {
        if (step != 2) return
        score += 60
        onScoreChanged(score, true)
        if (orderIndex + 1 < bakeryOrders.size) {
            orderIndex++
            pickedIds.clear()
            hintItemId = null
            step = 0
            statusText = "Ding! Served! Next guest: ${bakeryOrders[orderIndex].customer}!"
        } else {
            step = 3
            statusText = "Ding-ding! Every morning guest at Tilly's Rising Spoon left smiling!"
        }
    }

    fun restartBakery() {
        orderIndex = 0
        pickedIds.clear()
        step = 0
        hintItemId = null
        score = 0
        statusText = "Tap the ordered pastries in Tilly's display case or counter cloche!"
        onScoreChanged(0, false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Order Ticket Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SlateCard,
            border = BorderStroke(1.dp, BrassMid.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Order ${orderIndex + 1}/${bakeryOrders.size} • ${currentOrder.customerEmoji} ${currentOrder.customer}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = BrassLight
                        )
                        Text(
                            text = currentOrder.requestLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamMutedText
                        )
                    }
                    if (step == 0) {
                        OutlinedButton(
                            onClick = {
                                val nextMissing = orderItems.firstOrNull { it.id !in pickedIds }
                                if (nextMissing != null) {
                                    hintItemId = nextMissing.id
                                    statusText = "Tilly points: ${nextMissing.name} — ${nextMissing.spotClue}"
                                }
                            },
                            border = BorderStroke(1.dp, BrassLight),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("bakery_hint_button")
                        ) {
                            Text("Case Hint", color = ChampagneText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    orderItems.forEach { item ->
                        val picked = item.id in pickedIds
                        Surface(
                            onClick = { if (!picked && step == 0) pickItem(item) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) EvergreenPine else WoodDark,
                            border = BorderStroke(
                                1.dp,
                                if (picked) Color(0xFF81C784) else BrassMid.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(item.emoji, fontSize = 15.sp)
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (picked) Color(0xFFC8E6C9) else ChampagneText,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (picked) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Picked",
                                        tint = Color(0xFF81C784),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Rising Spoon Scene (exact 16:9 image aspect)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .border(1.5.dp, BrassMid, RoundedCornerShape(16.dp))
                .testTag("bakery_scene_stage")
                .pointerInput(orderIndex, step, pickedIds.size) {
                    detectTapGestures { tap ->
                        val nx = tap.x / size.width.toFloat().coerceAtLeast(1f)
                        val ny = tap.y / size.height.toFloat().coerceAtLeast(1f)
                        when (step) {
                            0 -> {
                                val hit = orderItems.firstOrNull { item ->
                                    item.id !in pickedIds &&
                                        abs(nx - item.cx) <= (item.w * 0.72f).coerceAtLeast(0.07f) &&
                                        abs(ny - item.cy) <= (item.h * 0.72f).coerceAtLeast(0.08f)
                                }
                                if (hit != null) {
                                    pickItem(hit)
                                } else {
                                    statusText = "Scan the glass pastry case on the left or counter cloche — or tap an order chip!"
                                }
                            }
                            1 -> {
                                // Tapping the glowing brick oven pulls the pastries out
                                if (abs(nx - 0.52f) <= 0.18f && abs(ny - 0.44f) <= 0.18f) {
                                    pullFromOven()
                                }
                            }
                            2 -> {
                                // Tapping the brass bell rings service
                                if (abs(nx - 0.465f) <= 0.12f && abs(ny - 0.54f) <= 0.14f) {
                                    ringServiceBell()
                                }
                            }
                        }
                    }
                }
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_room_rising_spoon),
                contentDescription = "Tilly's Rising Spoon Quantum Bakery counter and steampunk brick oven",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (step == 0) {
                    orderItems.forEach { item ->
                        val c = Offset(item.cx * size.width, item.cy * size.height)
                        val r = (item.w.coerceAtLeast(item.h) * 0.36f * size.minDimension).coerceIn(16f, 38f)
                        if (item.id in pickedIds) {
                            drawCircle(Color(0x554CAF50), radius = r, center = c)
                            drawCircle(Color(0xFF81C784), radius = r, center = c, style = Stroke(3.5f))
                        } else if (item.id == hintItemId) {
                            drawCircle(Color(0x44FFD54F), radius = r * 1.25f, center = c)
                            drawCircle(BrassLight, radius = r * 1.25f, center = c, style = Stroke(4.5f))
                        }
                    }
                } else if (step == 1) {
                    val ovenCenter = Offset(0.52f * size.width, 0.44f * size.height)
                    drawCircle(Color(0x33FFB74D), radius = size.minDimension * 0.24f, center = ovenCenter)
                    drawCircle(BrassLight, radius = size.minDimension * 0.24f, center = ovenCenter, style = Stroke(4f))
                } else if (step == 2) {
                    val bellCenter = Offset(0.465f * size.width, 0.545f * size.height)
                    drawCircle(Color(0x44FFD54F), radius = size.minDimension * 0.13f, center = bellCenter)
                    drawCircle(BrassLight, radius = size.minDimension * 0.13f, center = bellCenter, style = Stroke(4f))
                }
            }
        }

        Text(
            text = statusText,
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // Step 1: Cozy Brick Oven Warmth Gauge
        AnimatedVisibility(visible = step == 1, enter = fadeIn(), exit = fadeOut()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WoodDark,
                border = BorderStroke(1.5.dp, BrassLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Steampunk Brick Oven Warmth Gauge",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrassLight
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SlateDeep)
                    ) {
                        val h = size.height
                        val w = size.width
                        // Golden sweet spot (0.36..0.64)
                        drawRoundRect(
                            color = Color(0xFF4CAF50).copy(alpha = 0.45f),
                            topLeft = Offset(w * 0.36f, 4f),
                            size = Size(w * 0.28f, h - 8f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = Color(0xFF81C784),
                            topLeft = Offset(w * 0.36f, 4f),
                            size = Size(w * 0.28f, h - 8f),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = Stroke(2.5f)
                        )
                        // Moving warmth needle
                        val nx = w * gaugePos
                        drawLine(
                            color = BrassLight,
                            start = Offset(nx, 2f),
                            end = Offset(nx, h - 2f),
                            strokeWidth = 8f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 7f,
                            center = Offset(nx, h / 2f)
                        )
                    }
                    Button(
                        onClick = ::pullFromOven,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassLight,
                            contentColor = ParchmentInk
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("bakery_pull_oven_button")
                    ) {
                        Text("🔥 Pull Pastries from Brick Oven", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Step 2: Brass Service Bell
        AnimatedVisibility(visible = step == 2, enter = fadeIn(), exit = fadeOut()) {
            Button(
                onClick = ::ringServiceBell,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("bakery_ring_bell_button")
            ) {
                Text("🔔 Ring Tilly's Brass Service Bell!", fontWeight = FontWeight.ExtraBold)
            }
        }

        if (step == 3) {
            TownGameCompleteCard(
                headline = "Quantum Menu Mastered!",
                summary = "Every guest at Tilly's Rising Spoon got warm, flaky pastries for $score pts (Best: ${maxOf(score, bestScore)}).",
                replayLabel = "Bake Fresh Morning Rush",
                onReplay = ::restartBakery,
                onExit = onExit
            )
        }
    }
}

// =============================================================================
// 3. FARADAY ACADEMY — MOON LAB CONTRAPTIONS (3-STAGE SCIENCE LOGIC BENCH)
// =============================================================================

private enum class RoverCmd(val label: String, val shortIcon: String) {
    FORWARD("Forward", "⬆️"),
    LEFT("Turn L", "↺"),
    RIGHT("Turn R", "↻")
}

@Composable
fun MoonLabContraptionsGameContent(
    bestScore: Int,
    onScoreChanged: (Int, Boolean) -> Unit,
    onExit: () -> Unit
) {
    var stage by remember { mutableIntStateOf(0) } // 0 = Orrery, 1 = Radio Tuner, 2 = Lunar Rover, 3 = Complete
    var score by remember { mutableIntStateOf(0) }
    val solvedStages = remember { mutableStateListOf<Int>() }

    // Stage 1: Brass Orrery (3 coupled rings, 6 positions each, target = 0 for all 3)
    var outerPos by remember { mutableIntStateOf(4) }
    var middlePos by remember { mutableIntStateOf(2) }
    var innerPos by remember { mutableIntStateOf(5) }
    var orreryFeedback by remember {
        mutableStateOf("Rotate the 3 coupled brass rings until Comet, Moon & Earth align on the golden Solstice Beam!")
    }

    // Stage 2: Bedrock & Moon Radio Harmonic Tuner
    val targetFreq = 4
    val targetAmp = 3
    var playerFreq by remember { mutableIntStateOf(2) }
    var playerAmp by remember { mutableIntStateOf(1) }
    var wavePhase by remember { mutableFloatStateOf(0f) }
    var radioFeedback by remember {
        mutableStateOf("Tune Frequency & Amplitude until the golden signal locks onto the dashed Moon Harmonic!")
    }

    // Stage 3: Lunar Rover Crater Run (5 cols x 4 rows)
    val gridCols = 5
    val gridRows = 4
    val boulders = remember { setOf(1 to 2, 2 to 1, 3 to 2) }
    val cores = remember { setOf(1 to 3, 2 to 2, 4 to 1) }
    val commandQueue = remember { mutableStateListOf<RoverCmd>() }
    var roverCol by remember { mutableIntStateOf(0) }
    var roverRow by remember { mutableIntStateOf(3) }
    var roverDir by remember { mutableIntStateOf(1) } // 0=N, 1=E, 2=S, 3=W
    val collectedCores = remember { mutableStateListOf<Pair<Int, Int>>() }
    var roverRunning by remember { mutableStateOf(false) }
    var roverFeedback by remember {
        mutableStateOf("Program a path to collect all 3 glowing Moon-Rock Cores without bumping crater boulders!")
    }

    LaunchedEffect(stage) {
        while (stage == 1) {
            delay(32)
            wavePhase = (wavePhase + 0.14f) % (2f * PI.toFloat())
        }
    }

    LaunchedEffect(roverRunning) {
        if (!roverRunning) return@LaunchedEffect
        roverCol = 0
        roverRow = 3
        roverDir = 1
        collectedCores.clear()
        val cmds = commandQueue.toList()
        var bumped = false
        for (cmd in cmds) {
            delay(260)
            when (cmd) {
                RoverCmd.LEFT -> roverDir = (roverDir + 3) % 4
                RoverCmd.RIGHT -> roverDir = (roverDir + 1) % 4
                RoverCmd.FORWARD -> {
                    val dc = when (roverDir) {
                        1 -> 1
                        3 -> -1
                        else -> 0
                    }
                    val dr = when (roverDir) {
                        0 -> -1
                        2 -> 1
                        else -> 0
                    }
                    val nc = roverCol + dc
                    val nr = roverRow + dr
                    if (nc !in 0 until gridCols || nr !in 0 until gridRows || (nc to nr) in boulders) {
                        bumped = true
                        roverFeedback = "Boing! Gentle crater bump — adjust your steps and launch again!"
                        break
                    } else {
                        roverCol = nc
                        roverRow = nr
                        if ((nc to nr) in cores && (nc to nr) !in collectedCores) {
                            collectedCores.add(nc to nr)
                        }
                    }
                }
            }
        }
        roverRunning = false
        if (!bumped && collectedCores.size == cores.size) {
            if (2 !in solvedStages) {
                solvedStages.add(2)
                score += 240
                onScoreChanged(score, true)
            }
            roverFeedback = "All 3 Moon-Rock Cores collected! Moon Lab certified!"
            delay(500)
            stage = 3
        } else if (!bumped) {
            roverFeedback = "Collected ${collectedCores.size}/${cores.size} cores! Add a few more moves to grab the rest!"
        }
    }

    fun resetAllLab() {
        stage = 0
        score = 0
        solvedStages.clear()
        outerPos = 4
        middlePos = 2
        innerPos = 5
        playerFreq = 2
        playerAmp = 1
        commandQueue.clear()
        roverCol = 0
        roverRow = 3
        roverDir = 1
        collectedCores.clear()
        roverRunning = false
        orreryFeedback = "Rotate the 3 coupled brass rings until Comet, Moon & Earth align on the golden Solstice Beam!"
        radioFeedback = "Tune Frequency & Amplitude until the golden signal locks onto the dashed Moon Harmonic!"
        roverFeedback = "Program a path to collect all 3 glowing Moon-Rock Cores without bumping crater boulders!"
        onScoreChanged(0, false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Stage Stepper Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("1. Orrery", "2. Radio", "3. Rover").forEachIndexed { idx, label ->
                val done = idx in solvedStages
                val active = stage == idx
                Surface(
                    onClick = { if (!roverRunning) stage = idx },
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        active -> BrassLight
                        done -> EvergreenPine
                        else -> SlateCard
                    },
                    border = BorderStroke(
                        1.dp,
                        if (done) Color(0xFF81C784) else BrassMid.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("moonlab_stage_tab_$idx")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                        Text(
                            text = if (done) "✓ $label" else label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (active) ParchmentInk else ChampagneText
                        )
                    }
                }
            }
        }

        when (stage) {
            0 -> {
                // Stage 1: Brass Orrery Alignment
                val aligned = outerPos == 0 && middlePos == 0 && innerPos == 0
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.radialGradient(listOf(Color(0xFF20304D), Color(0xFF0E1626)))
                        )
                        .border(1.5.dp, BrassMid, RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension * 0.43f
                        val rOuter = maxR
                        val rMid = maxR * 0.70f
                        val rInner = maxR * 0.42f

                        // Vertical golden Solstice Beam
                        drawLine(
                            color = if (aligned) Color(0xFF81C784) else BrassLight.copy(alpha = 0.55f),
                            start = Offset(center.x, 8f),
                            end = Offset(center.x, center.y),
                            strokeWidth = if (aligned) 8f else 5f,
                            cap = StrokeCap.Round
                        )

                        listOf(
                            Triple(rOuter, outerPos, Color(0xFFFFD54F)),
                            Triple(rMid, middlePos, Color(0xFF80DEEA)),
                            Triple(rInner, innerPos, Color(0xFF81C784))
                        ).forEach { (rad, pos, orbColor) ->
                            drawCircle(
                                color = BrassMid.copy(alpha = 0.55f),
                                radius = rad,
                                center = center,
                                style = Stroke(width = 4f)
                            )
                            val angleRad = (-90.0 + pos * 60.0) * PI / 180.0
                            val orb = Offset(
                                center.x + (rad * cos(angleRad)).toFloat(),
                                center.y + (rad * sin(angleRad)).toFloat()
                            )
                            drawCircle(color = orbColor.copy(alpha = 0.28f), radius = 19f, center = orb)
                            drawCircle(color = orbColor, radius = 11f, center = orb)
                            if (pos == 0) {
                                drawCircle(Color.White, radius = 14f, center = orb, style = Stroke(2.5f))
                            }
                        }

                        // Central sun gear
                        drawCircle(color = BrassLight, radius = 14f, center = center)
                    }
                }

                Text(
                    text = orreryFeedback,
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampagneText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            outerPos = (outerPos + 1) % 6
                            middlePos = (middlePos + 1) % 6
                            if (outerPos == 0 && middlePos == 0 && innerPos == 0 && 0 !in solvedStages) {
                                solvedStages.add(0)
                                score += 200
                                onScoreChanged(score, true)
                                orreryFeedback = "Solstice Alignment Locked! (+200 pts) Ready for Stage 2: Moon Radio!"
                            } else {
                                orreryFeedback = "Outer Comet & Middle Moon rotated together!"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrassLight, contentColor = ParchmentInk),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("orrery_outer_button")
                    ) {
                        Text("Comet Ring", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            middlePos = (middlePos + 1) % 6
                            innerPos = (innerPos + 1) % 6
                            if (outerPos == 0 && middlePos == 0 && innerPos == 0 && 0 !in solvedStages) {
                                solvedStages.add(0)
                                score += 200
                                onScoreChanged(score, true)
                                orreryFeedback = "Solstice Alignment Locked! (+200 pts) Ready for Stage 2: Moon Radio!"
                            } else {
                                orreryFeedback = "Middle Moon & Inner Earth rotated together!"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4DD0E1), contentColor = ParchmentInk),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("orrery_middle_button")
                    ) {
                        Text("Moon Ring", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            innerPos = (innerPos + 1) % 6
                            if (outerPos == 0 && middlePos == 0 && innerPos == 0 && 0 !in solvedStages) {
                                solvedStages.add(0)
                                score += 200
                                onScoreChanged(score, true)
                                orreryFeedback = "Solstice Alignment Locked! (+200 pts) Ready for Stage 2: Moon Radio!"
                            } else {
                                orreryFeedback = "Inner Earth ring clicked one notch clockwise!"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF81C784), contentColor = ParchmentInk),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("orrery_inner_button")
                    ) {
                        Text("Earth Ring", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                if (0 in solvedStages) {
                    Button(
                        onClick = { stage = 1 },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50), contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("moonlab_next_to_radio")
                    ) {
                        Text("Next Contraption: Moon Radio Tuner →", fontWeight = FontWeight.Bold)
                    }
                }
            }

            1 -> {
                // Stage 2: Bedrock & Moon Radio Harmonic Tuner
                val matched = playerFreq == targetFreq && playerAmp == targetAmp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0A141E))
                        .border(1.5.dp, if (matched) Color(0xFF81C784) else BrassMid, RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val midY = h / 2f

                        // Oscilloscope grid
                        for (i in 1..3) {
                            val gy = h * i / 4f
                            drawLine(Color(0x2280DEEA), Offset(0f, gy), Offset(w, gy), strokeWidth = 1.5f)
                        }
                        for (i in 1..5) {
                            val gx = w * i / 6f
                            drawLine(Color(0x2280DEEA), Offset(gx, 0f), Offset(gx, h), strokeWidth = 1.5f)
                        }

                        fun buildWave(freq: Int, amp: Int): Path {
                            val path = Path()
                            val ampPx = (h * 0.082f) * amp
                            val steps = 90
                            for (i in 0..steps) {
                                val t = i.toFloat() / steps
                                val x = t * w
                                val y = midY - sin((t * freq * 2f * PI.toFloat()) + wavePhase) * ampPx
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            return path
                        }

                        // Target dashed cyan wave
                        drawPath(
                            path = buildWave(targetFreq, targetAmp),
                            color = Color(0xFF80DEEA).copy(alpha = 0.85f),
                            style = Stroke(
                                width = 5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f))
                            )
                        )
                        // Player golden wave
                        drawPath(
                            path = buildWave(playerFreq, playerAmp),
                            color = if (matched) Color(0xFF81C784) else BrassLight,
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                    }
                }

                Text(
                    text = if (matched) "Perfect Harmonic Lock! Tap Lock Radio Signal below!" else radioFeedback,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (matched) Color(0xFF81C784) else ChampagneText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Frequency & Amplitude Controls (48dp touch targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TunerStepperCard(
                        label = "Frequency",
                        valueText = "$playerFreq Hz",
                        onMinus = { if (playerFreq > 1) playerFreq-- },
                        onPlus = { if (playerFreq < 6) playerFreq++ },
                        tagPrefix = "radio_freq",
                        modifier = Modifier.weight(1f)
                    )
                    TunerStepperCard(
                        label = "Amplitude",
                        valueText = "$playerAmp mV",
                        onMinus = { if (playerAmp > 1) playerAmp-- },
                        onPlus = { if (playerAmp < 5) playerAmp++ },
                        tagPrefix = "radio_amp",
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = {
                        if (matched) {
                            if (1 !in solvedStages) {
                                solvedStages.add(1)
                                score += 200
                                onScoreChanged(score, true)
                            }
                            stage = 2
                        } else {
                            radioFeedback = "Almost! Watch how the dashed cyan peaks compare to your golden wave."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (matched) Color(0xFF4CAF50) else BrassLight,
                        contentColor = if (matched) Color.White else ParchmentInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("radio_lock_signal_button")
                ) {
                    Text(
                        text = if (matched) "📡 Lock Harmonic & Launch Lunar Rover →" else "Check Harmonic Lock",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            2 -> {
                // Stage 3: Lunar Rover Crater Run
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF121A2B))
                        .border(1.5.dp, BrassMid, RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cellW = size.width / gridCols
                        val cellH = size.height / gridRows
                        for (r in 0 until gridRows) {
                            for (c in 0 until gridCols) {
                                val x = c * cellW
                                val y = r * cellH
                                drawRect(
                                    color = if ((r + c) % 2 == 0) Color(0xFF1A2438) else Color(0xFF151E30),
                                    topLeft = Offset(x, y),
                                    size = Size(cellW, cellH)
                                )
                                drawRect(
                                    color = Color(0x28FFD54F),
                                    topLeft = Offset(x, y),
                                    size = Size(cellW, cellH),
                                    style = Stroke(1.2f)
                                )
                                val center = Offset(x + cellW / 2f, y + cellH / 2f)
                                if ((c to r) in boulders) {
                                    drawCircle(Color(0xFF5D6A7E), radius = cellH * 0.30f, center = center)
                                    drawCircle(Color(0xFF394456), radius = cellH * 0.16f, center = Offset(center.x - 5f, center.y - 4f))
                                } else if ((c to r) in cores) {
                                    val got = (c to r) in collectedCores
                                    drawCircle(
                                        color = if (got) Color(0x444CAF50) else Color(0x554DD0E1),
                                        radius = cellH * 0.28f,
                                        center = center
                                    )
                                    drawCircle(
                                        color = if (got) Color(0xFF81C784) else Color(0xFF80DEEA),
                                        radius = cellH * 0.15f,
                                        center = center
                                    )
                                }
                            }
                        }
                        // Rover
                        val rc = Offset((roverCol + 0.5f) * cellW, (roverRow + 0.5f) * cellH)
                        drawCircle(BrassLight, radius = cellH * 0.27f, center = rc)
                        val nose = when (roverDir) {
                            0 -> Offset(rc.x, rc.y - cellH * 0.24f)
                            1 -> Offset(rc.x + cellW * 0.22f, rc.y)
                            2 -> Offset(rc.x, rc.y + cellH * 0.24f)
                            else -> Offset(rc.x - cellW * 0.22f, rc.y)
                        }
                        drawLine(ParchmentInk, rc, nose, strokeWidth = 6f, cap = StrokeCap.Round)
                    }
                }

                Text(
                    text = roverFeedback,
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampagneText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Queued Commands Preview
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SlateCard,
                    border = BorderStroke(1.dp, BrassMid.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (commandQueue.isEmpty()) {
                            "Program Queue: (tap commands below to build a path)"
                        } else {
                            "Queue (${commandQueue.size}/14): " + commandQueue.joinToString(" ") { it.shortIcon }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = BrassLight,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RoverCmd.entries.forEach { cmd ->
                        Button(
                            onClick = {
                                if (!roverRunning && commandQueue.size < 14) {
                                    commandQueue.add(cmd)
                                }
                            },
                            enabled = !roverRunning && commandQueue.size < 14,
                            colors = ButtonDefaults.buttonColors(containerColor = WoodHighlight, contentColor = ChampagneText),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("rover_cmd_${cmd.name.lowercase()}")
                        ) {
                            Text("${cmd.shortIcon} ${cmd.label}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (!roverRunning && commandQueue.isNotEmpty()) {
                                commandQueue.removeAt(commandQueue.lastIndex)
                            }
                        },
                        enabled = !roverRunning && commandQueue.isNotEmpty(),
                        border = BorderStroke(1.dp, BrassMid),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Undo", color = ChampagneText, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            if (!roverRunning) {
                                commandQueue.clear()
                                roverCol = 0
                                roverRow = 3
                                roverDir = 1
                                collectedCores.clear()
                            }
                        },
                        enabled = !roverRunning,
                        border = BorderStroke(1.dp, BrassMid),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Clear", color = ChampagneText, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            if (!roverRunning && commandQueue.isNotEmpty()) {
                                roverRunning = true
                                roverFeedback = "Launching student lunar rover across the crater floor!"
                            }
                        },
                        enabled = !roverRunning && commandQueue.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50), contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("rover_launch_button")
                    ) {
                        Text("🚀 Launch Rover", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            else -> {
                TownGameCompleteCard(
                    headline = "Faraday Moon Lab Scholar!",
                    summary = "You aligned the Brass Orrery, tuned the Moon Radio Harmonic, and piloted the Lunar Rover for $score pts (Best: ${maxOf(score, bestScore)}).",
                    replayLabel = "Run New Lab Experiments",
                    onReplay = ::resetAllLab,
                    onExit = onExit
                )
            }
        }
    }
}

@Composable
private fun TunerStepperCard(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, BrassMid.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = CreamMutedText)
            Text(valueText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = BrassLight)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onMinus,
                    border = BorderStroke(1.dp, BrassLight),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${tagPrefix}_minus")
                ) {
                    Text("−", color = ChampagneText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onPlus,
                    border = BorderStroke(1.dp, BrassLight),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${tagPrefix}_plus")
                ) {
                    Text("+", color = ChampagneText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TownGameCompleteCard(
    headline: String,
    summary: String,
    replayLabel: String,
    onReplay: () -> Unit,
    onExit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = EvergreenPine,
        border = BorderStroke(1.5.dp, BrassLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = "Complete",
                tint = BrassLight,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = headline,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = ChampagneText,
                textAlign = TextAlign.Center
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = CreamMutedText,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReplay,
                    border = BorderStroke(1.dp, BrassLight),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = BrassLight, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(replayLabel, color = ChampagneText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = onExit,
                    colors = ButtonDefaults.buttonColors(containerColor = BrassLight, contentColor = ParchmentInk),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("Back to Town", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
