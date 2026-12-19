package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HouseMiniGameType
import com.example.model.PassportBadgeId
import com.example.model.PassportStampId
import com.example.model.PuzzleType
import com.example.model.RoomId
import com.example.ui.components.ExplorerPassportDialog
import com.example.ui.components.SnowfallOverlay
import com.example.ui.theme.FrauncesFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class TitleModalState { NONE, BOOK_READER, PUZZLE_HUB, PASSPORT }

private enum class PlaqueTheme {
    CONTINUE_TWILIGHT,
    STORY_MAHOGANY,
    EXPLORE_EMERALD
}

private enum class PlaqueEmblem {
    CONTINUE_PLAY,
    SPARKLES,
    COMPASS
}

/**
 * Vintage Victorian scalloped/inward-notched plaque shape matching the illustrated storybook UI.
 */
private class OrnateNotchedPlaqueShape(private val notchRadius: Dp = 15.dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val r = with(density) { notchRadius.toPx() }.coerceAtMost(minOf(size.width, size.height) * 0.34f)
        return Outline.Generic(buildNotchedPlaquePath(size.width, size.height, r, inset = 0f))
    }
}

private fun buildNotchedPlaquePath(
    width: Float,
    height: Float,
    notchRadius: Float,
    inset: Float
): Path {
    val l = inset
    val t = inset
    val r = width - inset
    val b = height - inset
    val nr = (notchRadius - inset * 0.25f).coerceAtLeast(4f)
    return Path().apply {
        moveTo(l + nr, t)
        lineTo(r - nr, t)
        // Top-right concave notch
        arcTo(
            rect = Rect(r - nr, t - nr, r + nr, t + nr),
            startAngleDegrees = 180f,
            sweepAngleDegrees = -90f,
            forceMoveTo = false
        )
        lineTo(r, b - nr)
        // Bottom-right concave notch
        arcTo(
            rect = Rect(r - nr, b - nr, r + nr, b + nr),
            startAngleDegrees = 270f,
            sweepAngleDegrees = -90f,
            forceMoveTo = false
        )
        lineTo(l + nr, b)
        // Bottom-left concave notch
        arcTo(
            rect = Rect(l - nr, b - nr, l + nr, b + nr),
            startAngleDegrees = 0f,
            sweepAngleDegrees = -90f,
            forceMoveTo = false
        )
        lineTo(l, t + nr)
        // Top-left concave notch
        arcTo(
            rect = Rect(l - nr, t - nr, l + nr, t + nr),
            startAngleDegrees = 90f,
            sweepAngleDegrees = -90f,
            forceMoveTo = false
        )
        close()
    }
}

@Composable
fun TitleScreen(
    hasProgress: Boolean,
    savedRoomTitle: String = "",
    quarkEnergy: Int = 60,
    solvedPuzzlesCount: Int = 0,
    solvedPuzzles: Set<PuzzleType> = emptySet(),
    expressHighScore: Int = 0,
    houseMiniGameBestScores: Map<HouseMiniGameType, Int> = emptyMap(),
    unlockedPassportStamps: Set<PassportStampId> = emptySet(),
    unlockedPassportBadges: Set<PassportBadgeId> = emptySet(),
    onExploreWorld: () -> Unit = {},
    onStartNew: () -> Unit,
    onContinue: () -> Unit,
    onJumpToRoom: (RoomId) -> Unit = {},
    onOpenPuzzle: (RoomId, PuzzleType?) -> Unit = { roomId, _ -> onJumpToRoom(roomId) },
    onOpenHouseMiniGame: (HouseMiniGameType) -> Unit = {},
    onQuickPlayExpress: () -> Unit = {},
    onToggleOrientation: () -> Unit = {}
) {
    var activeModal by rememberSaveable { mutableStateOf(TitleModalState.NONE) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed illustrated snow-covered Faraday Falls valley painting
        Image(
            painter = painterResource(id = R.drawable.img_world_faraday_map),
            contentDescription = "Illustrated snow-covered Faraday Falls valley town at twilight",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Rich twilight sunset-sky top glow + subtle warm riverside bottom framing
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color(0xFF0E1B36).copy(alpha = 0.88f),
                            0.18f to Color(0xFF1F2A4C).copy(alpha = 0.64f),
                            0.30f to Color(0xFF6B425E).copy(alpha = 0.24f),
                            0.44f to Color.Transparent,
                            0.66f to Color.Transparent,
                            0.82f to Color(0xFF0B1629).copy(alpha = 0.56f),
                            1.00f to Color(0xFF060E1B).copy(alpha = 0.88f)
                        )
                    )
                )
        )

        // Soft warm golden lantern shimmer behind the bottom plaque stack
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFC96B).copy(alpha = 0.18f),
                        Color(0xFFE08C34).copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.50f, size.height * 0.82f),
                    radius = size.minDimension * 0.62f
                ),
                radius = size.minDimension * 0.62f,
                center = Offset(size.width * 0.50f, size.height * 0.82f)
            )
        }

        // Gentle falling twilight snowflakes
        SnowfallOverlay(
            flakeCount = 34,
            includeGoldenSparks = true
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val isLandscape = maxWidth > maxHeight
            val compactHeight = maxHeight < 520.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = if (isLandscape) 24.dp else 18.dp,
                        vertical = if (compactHeight) 8.dp else 14.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Unobtrusive floating utility icons tucked quietly at top corners
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SubtleCornerIconButton(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = "Open Story Chapters 1 to 15",
                            tag = "title_chapters_badge",
                            onClick = { activeModal = TitleModalState.BOOK_READER }
                        )
                        SubtleCornerIconButton(
                            icon = Icons.Rounded.Extension,
                            contentDescription = "Open Cozy Puzzles Hub",
                            tag = "feature_card_cozy_puzzles",
                            onClick = { activeModal = TitleModalState.PUZZLE_HUB }
                        )
                        SubtleCornerIconButton(
                            icon = Icons.Rounded.EmojiEvents,
                            contentDescription = "Open Explorer's Stamp Passport (${unlockedPassportStamps.size}/${PassportStampId.entries.size})",
                            tag = "title_passport_button",
                            onClick = { activeModal = TitleModalState.PASSPORT }
                        )
                    }

                    SubtleCornerIconButton(
                        icon = Icons.Rounded.ScreenRotation,
                        contentDescription = "Switch Portrait or Landscape orientation",
                        tag = "title_rotate_button",
                        onClick = onToggleOrientation
                    )
                }

                Spacer(modifier = Modifier.height(if (compactHeight) 4.dp else 10.dp))

                // Storybook Title Lockup floating cleanly in the twilight sky
                TitleHeaderLockup(compact = compactHeight)

                // Open breathing room so the snow-lit valley, waterfall, and hilltop house shine!
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = if (compactHeight) 28.dp else 120.dp)
                )

                // Ornate Victorian Clockwork Plaque Buttons anchored over the wintry riverbank
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .padding(bottom = if (compactHeight) 8.dp else 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (compactHeight) 10.dp else 14.dp)
                ) {
                    if (hasProgress) {
                        val resumeHint = savedRoomTitle.takeIf { it.isNotBlank() }?.let {
                            "Resume at $it"
                        } ?: "Resume Your Saved Journey"
                        OrnateStoryPlaqueButton(
                            title = "Continue Game",
                            subtitle = resumeHint,
                            theme = PlaqueTheme.CONTINUE_TWILIGHT,
                            emblem = PlaqueEmblem.CONTINUE_PLAY,
                            compact = compactHeight,
                            tag = "continue_adventure_button",
                            onClick = onContinue
                        )
                    }

                    OrnateStoryPlaqueButton(
                        title = "Begin Story Adventure",
                        subtitle = null,
                        theme = PlaqueTheme.STORY_MAHOGANY,
                        emblem = PlaqueEmblem.SPARKLES,
                        compact = compactHeight,
                        tag = "new_game_button",
                        onClick = onStartNew
                    )

                    OrnateStoryPlaqueButton(
                        title = "Explore Town Mode",
                        subtitle = null,
                        theme = PlaqueTheme.EXPLORE_EMERALD,
                        emblem = PlaqueEmblem.COMPASS,
                        compact = compactHeight,
                        tag = "explore_world_button",
                        onClick = onExploreWorld
                    )
                }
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
            houseMiniGameBestScores = houseMiniGameBestScores,
            onDismiss = { activeModal = TitleModalState.NONE },
            onLaunchPuzzle = { entry ->
                when (entry.mode) {
                    CozyPuzzleMode.EXPRESS -> onQuickPlayExpress()
                    CozyPuzzleMode.PUZZLE -> onOpenPuzzle(entry.roomId, entry.puzzleType)
                    CozyPuzzleMode.ROOM -> onJumpToRoom(entry.roomId)
                    CozyPuzzleMode.HOUSE_MINIGAME -> entry.houseMiniGameType?.let(onOpenHouseMiniGame)
                }
            }
        )

        TitleModalState.PASSPORT -> ExplorerPassportDialog(
            unlockedStamps = unlockedPassportStamps,
            unlockedBadges = unlockedPassportBadges,
            houseBestScores = houseMiniGameBestScores,
            expressHighScore = expressHighScore,
            onLaunchMiniGame = onOpenHouseMiniGame,
            onLaunchExpress = onQuickPlayExpress,
            onDismiss = { activeModal = TitleModalState.NONE }
        )

        TitleModalState.NONE -> Unit
    }
}

@Composable
private fun SubtleCornerIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color(0xFF0E1B33).copy(alpha = 0.56f),
        border = BorderStroke(1.dp, Color(0xFFEBC374).copy(alpha = 0.45f)),
        modifier = Modifier
            .size(48.dp)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color(0xFFFCE5B0),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TitleHeaderLockup(compact: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .padding(horizontal = 8.dp)
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = TextStyle(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 30.sp else 40.sp,
                lineHeight = if (compact) 34.sp else 46.sp,
                letterSpacing = 0.4.sp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFAF0),
                        Color(0xFFFDE9BA),
                        Color(0xFFF3CA7A)
                    )
                ),
                shadow = Shadow(
                    color = Color(0xCC060C1A),
                    offset = Offset(0f, 5f),
                    blurRadius = 16f
                )
            ),
            textAlign = TextAlign.Center,
            maxLines = 2
        )

        Spacer(modifier = Modifier.height(if (compact) 4.dp else 8.dp))

        // Ornate brass gear divider: ────── ✦ ⚙ ✦ ──────
        BrassGearDivider(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .widthIn(max = 270.dp)
                .height(if (compact) 22.dp else 26.dp)
        )

        Spacer(modifier = Modifier.height(if (compact) 3.dp else 6.dp))

        Text(
            text = "The Fuzz That Changed It All",
            style = TextStyle(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontStyle = FontStyle.Italic,
                fontSize = if (compact) 16.sp else 20.sp,
                lineHeight = if (compact) 20.sp else 26.sp,
                letterSpacing = 0.3.sp,
                color = Color(0xFFF8DFA4),
                shadow = Shadow(
                    color = Color(0xD9050B18),
                    offset = Offset(0f, 3f),
                    blurRadius = 12f
                )
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BrassGearDivider(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val gearOuter = size.height * 0.40f
        val gearInner = gearOuter * 0.68f
        val goldLight = Color(0xFFFFEAB0)
        val goldMid = Color(0xFFE5AD4E)
        val goldDark = Color(0xFF9F6B1E)

        // Left tapering golden hairline
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, goldMid, goldLight),
                startX = 0f,
                endX = cx - gearOuter * 1.9f
            ),
            start = Offset(0f, cy),
            end = Offset(cx - gearOuter * 1.9f, cy),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )

        // Right tapering golden hairline
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(goldLight, goldMid, Color.Transparent),
                startX = cx + gearOuter * 1.9f,
                endX = size.width
            ),
            start = Offset(cx + gearOuter * 1.9f, cy),
            end = Offset(size.width, cy),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )

        // Delicate filigree diamonds flanking the gear
        val arrowOffset = gearOuter * 1.65f
        listOf(-1f, 1f).forEach { dir ->
            val tipX = cx + dir * (arrowOffset + 6f)
            val baseX = cx + dir * (arrowOffset - 5f)
            val diamond = Path().apply {
                moveTo(tipX, cy)
                lineTo((tipX + baseX) / 2f, cy - 3.6f)
                lineTo(baseX, cy)
                lineTo((tipX + baseX) / 2f, cy + 3.6f)
                close()
            }
            drawPath(diamond, color = goldLight)
        }

        // Crisp 8-tooth central clockwork gear
        drawClockworkGear(
            center = Offset(cx, cy),
            outerRadius = gearOuter,
            innerRadius = gearInner,
            teeth = 8,
            color = goldLight,
            strokeColor = goldDark
        )
    }
}

private fun DrawScope.drawClockworkGear(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    teeth: Int,
    color: Color,
    strokeColor: Color? = null,
    alpha: Float = 1f
) {
    val ringRadius = (outerRadius + innerRadius) * 0.5f
    val toothLen = outerRadius - innerRadius
    val step = (2.0 * PI) / teeth
    for (i in 0 until teeth) {
        val a = i * step
        val sx = center.x + cos(a).toFloat() * (innerRadius * 0.92f)
        val sy = center.y + sin(a).toFloat() * (innerRadius * 0.92f)
        val ex = center.x + cos(a).toFloat() * outerRadius
        val ey = center.y + sin(a).toFloat() * outerRadius
        drawLine(
            color = color.copy(alpha = alpha),
            start = Offset(sx, sy),
            end = Offset(ex, ey),
            strokeWidth = (toothLen * 0.92f).coerceAtLeast(2.2f),
            cap = StrokeCap.Butt
        )
    }
    drawCircle(
        color = color.copy(alpha = alpha),
        radius = innerRadius * 0.95f,
        center = center,
        style = Stroke(width = (innerRadius * 0.34f).coerceAtLeast(2.2f))
    )
    if (strokeColor != null) {
        drawCircle(
            color = strokeColor.copy(alpha = alpha * 0.7f),
            radius = ringRadius * 0.55f,
            center = center,
            style = Stroke(width = 1.2f)
        )
    }
    drawCircle(
        color = color.copy(alpha = alpha),
        radius = (innerRadius * 0.28f).coerceAtLeast(1.8f),
        center = center
    )
}

@Composable
private fun OrnateStoryPlaqueButton(
    title: String,
    subtitle: String?,
    theme: PlaqueTheme,
    emblem: PlaqueEmblem,
    compact: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val shape = remember { OrnateNotchedPlaqueShape(notchRadius = 15.dp) }
    val interactionSource = remember { MutableInteractionSource() }

    val fillColors = when (theme) {
        PlaqueTheme.CONTINUE_TWILIGHT -> listOf(
            Color(0xFF284166),
            Color(0xFF192B47),
            Color(0xFF0E1A2E)
        )
        PlaqueTheme.STORY_MAHOGANY -> listOf(
            Color(0xFF703816),
            Color(0xFF4D2109),
            Color(0xFF2E1103)
        )
        PlaqueTheme.EXPLORE_EMERALD -> listOf(
            Color(0xFF1A655A),
            Color(0xFF0F4740),
            Color(0xFF072C28)
        )
    }

    val topSheenColor = when (theme) {
        PlaqueTheme.CONTINUE_TWILIGHT -> Color(0xFFFFE5A0)
        PlaqueTheme.STORY_MAHOGANY -> Color(0xFFFFD87D)
        PlaqueTheme.EXPLORE_EMERALD -> Color(0xFFFFEAA3)
    }

    val minHeight = when {
        compact && subtitle != null -> 58.dp
        compact -> 54.dp
        subtitle != null -> 70.dp
        else -> 64.dp
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = Color.Black,
                spotColor = Color(0xFF040812)
            )
            .clip(shape)
            .background(Brush.verticalGradient(fillColors))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color(0xFFFFE7A3)),
                role = Role.Button,
                onClick = onClick
            )
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        // Ornate metallic gold double-border, top/bottom specular light flares & etched corner filigree
        Canvas(modifier = Modifier.matchParentSize()) {
            val notchPx = 15.dp.toPx().coerceAtMost(minOf(size.width, size.height) * 0.34f)
            val outerPath = buildNotchedPlaquePath(size.width, size.height, notchPx, inset = 1.6.dp.toPx())
            val innerPath = buildNotchedPlaquePath(size.width, size.height, notchPx, inset = 5.5.dp.toPx())

            // Subtle warm inner center-top sheen
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        topSheenColor.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width * 0.52f
                )
            )

            // Subtle corner filigree artwork (clockwork gears for Story/Continue, botanical scrolls for Explore)
            if (theme == PlaqueTheme.EXPLORE_EMERALD) {
                drawCornerScrollFiligree(
                    width = size.width,
                    height = size.height,
                    color = Color(0xFFE6BE6A).copy(alpha = 0.34f)
                )
            } else {
                val gearTint = Color(0xFFE7AD54)
                // Left corner gear cluster
                drawClockworkGear(
                    center = Offset(22.dp.toPx(), size.height - 14.dp.toPx()),
                    outerRadius = 17.dp.toPx(),
                    innerRadius = 11.5.dp.toPx(),
                    teeth = 10,
                    color = gearTint,
                    alpha = 0.32f
                )
                drawClockworkGear(
                    center = Offset(40.dp.toPx(), size.height - 6.dp.toPx()),
                    outerRadius = 10.dp.toPx(),
                    innerRadius = 6.5.dp.toPx(),
                    teeth = 8,
                    color = gearTint,
                    alpha = 0.24f
                )
                // Right corner gear cluster
                drawClockworkGear(
                    center = Offset(size.width - 22.dp.toPx(), size.height - 14.dp.toPx()),
                    outerRadius = 17.dp.toPx(),
                    innerRadius = 11.5.dp.toPx(),
                    teeth = 10,
                    color = gearTint,
                    alpha = 0.32f
                )
                drawClockworkGear(
                    center = Offset(size.width - 40.dp.toPx(), size.height - 6.dp.toPx()),
                    outerRadius = 10.dp.toPx(),
                    innerRadius = 6.5.dp.toPx(),
                    teeth = 8,
                    color = gearTint,
                    alpha = 0.24f
                )
            }

            // Recessed inner antique-gold hairline border
            drawPath(
                path = innerPath,
                color = Color(0xFFF3C86A).copy(alpha = 0.38f),
                style = Stroke(width = 1.dp.toPx())
            )

            // Outer burnished-gold metallic rim
            drawPath(
                path = outerPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFA97425),
                        Color(0xFFFFF0B8),
                        Color(0xFFD99B38),
                        Color(0xFFFFEA9E),
                        Color(0xFF9E681E)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                ),
                style = Stroke(width = 2.6.dp.toPx())
            )

            // Top golden edge specular highlight flare
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFFFF7D1).copy(alpha = 0.92f),
                        Color.Transparent
                    ),
                    startX = size.width * 0.16f,
                    endX = size.width * 0.84f
                ),
                start = Offset(size.width * 0.16f, 2.dp.toPx()),
                end = Offset(size.width * 0.84f, 2.dp.toPx()),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Bottom golden edge specular highlight flare
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFFFF2BC).copy(alpha = 0.82f),
                        Color.Transparent
                    ),
                    startX = size.width * 0.22f,
                    endX = size.width * 0.78f
                ),
                start = Offset(size.width * 0.22f, size.height - 2.dp.toPx()),
                end = Offset(size.width * 0.78f, size.height - 2.dp.toPx()),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Centered gold emblem + serif label inside the plaque
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            PlaqueEmblemGraphic(
                emblem = emblem,
                modifier = Modifier.size(if (compact) 24.dp else 28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (compact) 18.sp else 21.sp,
                        letterSpacing = 0.2.sp,
                        color = Color(0xFFFFF7E5),
                        shadow = Shadow(
                            color = Color(0xB3070402),
                            offset = Offset(0f, 2f),
                            blurRadius = 6f
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.2.sp,
                            color = Color(0xFFF6D997)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawCornerScrollFiligree(
    width: Float,
    height: Float,
    color: Color
) {
    val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
    // Left flourish
    val leftPath = Path().apply {
        moveTo(14.dp.toPx(), height - 10.dp.toPx())
        cubicTo(
            24.dp.toPx(), height - 24.dp.toPx(),
            38.dp.toPx(), height - 22.dp.toPx(),
            44.dp.toPx(), height - 12.dp.toPx()
        )
        moveTo(18.dp.toPx(), height - 16.dp.toPx())
        cubicTo(
            18.dp.toPx(), height - 28.dp.toPx(),
            28.dp.toPx(), height - 32.dp.toPx(),
            34.dp.toPx(), height - 24.dp.toPx()
        )
    }
    drawPath(leftPath, color = color, style = stroke)

    // Right mirrored flourish
    val rightPath = Path().apply {
        moveTo(width - 14.dp.toPx(), height - 10.dp.toPx())
        cubicTo(
            width - 24.dp.toPx(), height - 24.dp.toPx(),
            width - 38.dp.toPx(), height - 22.dp.toPx(),
            width - 44.dp.toPx(), height - 12.dp.toPx()
        )
        moveTo(width - 18.dp.toPx(), height - 16.dp.toPx())
        cubicTo(
            width - 18.dp.toPx(), height - 28.dp.toPx(),
            width - 28.dp.toPx(), height - 32.dp.toPx(),
            width - 34.dp.toPx(), height - 24.dp.toPx()
        )
    }
    drawPath(rightPath, color = color, style = stroke)
}

@Composable
private fun PlaqueEmblemGraphic(
    emblem: PlaqueEmblem,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val gold = Color(0xFFFFE5A3)
        val goldDeep = Color(0xFFD99E41)
        val w = size.width
        val h = size.height

        when (emblem) {
            PlaqueEmblem.SPARKLES -> {
                // Large 4-point storybook sparkle + two smaller companion stars (matching the mockup!)
                drawFourPointStar(Offset(w * 0.38f, h * 0.50f), w * 0.34f, gold)
                drawFourPointStar(Offset(w * 0.78f, h * 0.25f), w * 0.16f, gold)
                drawFourPointStar(Offset(w * 0.74f, h * 0.74f), w * 0.14f, goldDeep)
            }

            PlaqueEmblem.COMPASS -> {
                // Crisp Victorian compass rose inside a golden circle (matching the mockup!)
                val c = Offset(w * 0.50f, h * 0.50f)
                val r = minOf(w, h) * 0.42f
                drawCircle(
                    color = gold,
                    radius = r,
                    center = c,
                    style = Stroke(width = 2.dp.toPx())
                )
                // Cardinal ticks
                val tick = r * 0.22f
                drawLine(gold, Offset(c.x, c.y - r), Offset(c.x, c.y - r + tick), 1.6.dp.toPx())
                drawLine(gold, Offset(c.x, c.y + r), Offset(c.x, c.y + r - tick), 1.6.dp.toPx())
                drawLine(gold, Offset(c.x - r, c.y), Offset(c.x - r + tick, c.y), 1.6.dp.toPx())
                drawLine(gold, Offset(c.x + r, c.y), Offset(c.x + r - tick, c.y), 1.6.dp.toPx())

                // Diagonal compass needle pointing NE / SW
                val needle = Path().apply {
                    moveTo(c.x + r * 0.56f, c.y - r * 0.56f)
                    lineTo(c.x + r * 0.14f, c.y + r * 0.14f)
                    lineTo(c.x - r * 0.56f, c.y + r * 0.56f)
                    lineTo(c.x - r * 0.14f, c.y - r * 0.14f)
                    close()
                }
                drawPath(needle, color = gold)
                drawCircle(color = Color(0xFF0D3D37), radius = r * 0.14f, center = c)
            }

            PlaqueEmblem.CONTINUE_PLAY -> {
                // Ornate circular medallion with play chevron inside
                val c = Offset(w * 0.50f, h * 0.50f)
                val r = minOf(w, h) * 0.42f
                drawCircle(
                    color = gold,
                    radius = r,
                    center = c,
                    style = Stroke(width = 2.dp.toPx())
                )
                val playTri = Path().apply {
                    moveTo(c.x - r * 0.26f, c.y - r * 0.42f)
                    lineTo(c.x + r * 0.46f, c.y)
                    lineTo(c.x - r * 0.26f, c.y + r * 0.42f)
                    close()
                }
                drawPath(playTri, color = gold)
            }
        }
    }
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.4f, center.y - inner * 0.4f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.4f, center.y + inner * 0.4f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.4f, center.y + inner * 0.4f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.4f, center.y - inner * 0.4f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}
