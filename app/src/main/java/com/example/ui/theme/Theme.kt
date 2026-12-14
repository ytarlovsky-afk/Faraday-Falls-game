package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DominiCozyMysteryColorScheme = darkColorScheme(
    primary = BrassMid,
    onPrimary = ParchmentInk,
    primaryContainer = WoodHighlight,
    onPrimaryContainer = ChampagneText,
    secondary = EvergreenPine,
    onSecondary = OnEvergreenPine,
    secondaryContainer = SpruceMistContainer,
    onSecondaryContainer = OnSpruceMistContainer,
    tertiary = BrassLight,
    onTertiary = ParchmentInk,
    tertiaryContainer = CandleGlowContainer,
    onTertiaryContainer = OnCandleGlowContainer,
    background = WoodDark,
    onBackground = ChampagneText,
    surface = SlateDeep,
    onSurface = ChampagneText,
    surfaceVariant = SlateMid,
    onSurfaceVariant = CreamMutedText,
    surfaceContainerLowest = WoodVoid,
    surfaceContainerLow = WoodDark,
    surfaceContainer = SlateDeep,
    surfaceContainerHigh = SlateMid,
    surfaceContainerHighest = SlateCard,
    outline = BrassMid,
    outlineVariant = GingerOutlineSoft
)

val FaradayShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun FaradayFallsTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    // Always enforce the cohesive dark wood, slate, parchment & warm amber Domini aesthetic (never plain white!)
    MaterialTheme(
        colorScheme = DominiCozyMysteryColorScheme,
        typography = FaradayTypography,
        shapes = FaradayShapes,
        content = content
    )
}
