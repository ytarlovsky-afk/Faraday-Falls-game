package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.model.ExpressDish

/**
 * Renders a crisp, visually distinct hand-crafted mini illustration for every Whistle-Stop Express
 * dish—covering the expanded 7-dish Mexican menu, 6-dish Irish Pub menu, and Italia/Paris/China classics.
 */
@Composable
fun ExpressDishIcon(
    dish: ExpressDish,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.semantics {
            contentDescription = "${dish.label} (${dish.region.label})"
        }
    ) {
        drawExpressDishArtwork(dish)
    }
}

private fun DrawScope.drawExpressDishArtwork(dish: ExpressDish) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    when (dish) {
        // --- MÉXICO (7 visually distinct dishes) ---
        ExpressDish.ENCHILADAS -> {
            // Oval terracotta plate + 3 crimson chili-sauced rolled tortillas + golden queso & crema drizzle
            drawOval(Color(0xFF5D2A1E), Offset(w * 0.06f, h * 0.24f), Size(w * 0.88f, h * 0.60f))
            val rollColors = listOf(Color(0xFFC62828), Color(0xFFD84315), Color(0xFFB71C1C))
            for (i in 0..2) {
                val y = h * (0.31f + i * 0.15f)
                drawRoundRect(
                    color = rollColors[i],
                    topLeft = Offset(w * 0.16f, y),
                    size = Size(w * 0.68f, h * 0.13f),
                    cornerRadius = CornerRadius(h * 0.06f, h * 0.06f)
                )
            }
            // Melted queso stripes & cilantro flecks
            drawLine(Color(0xFFFFF176), Offset(w * 0.24f, h * 0.34f), Offset(w * 0.76f, h * 0.68f), w * 0.06f, StrokeCap.Round)
            drawLine(Color(0xFFFFF8E1), Offset(w * 0.30f, h * 0.66f), Offset(w * 0.72f, h * 0.36f), w * 0.045f, StrokeCap.Round)
            drawCircle(Color(0xFF66BB6A), w * 0.05f, Offset(w * 0.42f, h * 0.48f))
            drawCircle(Color(0xFF66BB6A), w * 0.045f, Offset(w * 0.60f, h * 0.56f))
        }

        ExpressDish.SOPES -> {
            // Thick pinched golden masa boat filled with refried beans, shredded lettuce, salsa & queso fresco
            drawOval(Color(0xFFE0A952), Offset(w * 0.10f, h * 0.36f), Size(w * 0.80f, h * 0.48f))
            drawOval(Color(0xFFC68A32), Offset(w * 0.10f, h * 0.36f), Size(w * 0.80f, h * 0.48f), style = Stroke(w * 0.07f))
            drawOval(Color(0xFF6D4C41), Offset(w * 0.20f, h * 0.43f), Size(w * 0.60f, h * 0.30f))
            drawCircle(Color(0xFF66BB6A), w * 0.14f, Offset(w * 0.42f, h * 0.48f))
            drawCircle(Color(0xFF81C784), w * 0.13f, Offset(w * 0.58f, h * 0.50f))
            drawCircle(Color(0xFFEF5350), w * 0.08f, Offset(w * 0.50f, h * 0.44f))
            drawCircle(Color(0xFFFAFAFA), w * 0.055f, Offset(w * 0.38f, h * 0.56f))
            drawCircle(Color(0xFFFAFAFA), w * 0.055f, Offset(w * 0.62f, h * 0.56f))
        }

        ExpressDish.QUESADILLAS -> {
            // Folded golden griddle-toasted tortilla half-moon with charred grill marks & oozing cheddar
            val shell = Path().apply {
                moveTo(w * 0.10f, h * 0.72f)
                quadraticTo(w * 0.50f, h * 0.06f, w * 0.90f, h * 0.72f)
                close()
            }
            drawPath(shell, Color(0xFFF3C669))
            drawPath(shell, Color(0xFFB57A28), style = Stroke(w * 0.05f))
            // Grill char lines
            drawLine(Color(0xFF8D5524), Offset(w * 0.32f, h * 0.46f), Offset(w * 0.42f, h * 0.64f), w * 0.045f, StrokeCap.Round)
            drawLine(Color(0xFF8D5524), Offset(w * 0.54f, h * 0.38f), Offset(w * 0.64f, h * 0.64f), w * 0.045f, StrokeCap.Round)
            // Melted golden cheese oozing along bottom edge
            drawRoundRect(Color(0xFFFFB300), Offset(w * 0.16f, h * 0.68f), Size(w * 0.68f, h * 0.14f), CornerRadius(h * 0.07f, h * 0.07f))
            drawCircle(Color(0xFFE53935), w * 0.055f, Offset(w * 0.46f, h * 0.74f))
            drawCircle(Color(0xFF43A047), w * 0.05f, Offset(w * 0.60f, h * 0.75f))
        }

        ExpressDish.TACOS -> {
            // Street Taco: curved golden corn tortilla + seasoned carne + onion/cilantro + bright lime wedge
            drawArc(
                color = Color(0xFFF4C542),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.10f, h * 0.24f),
                size = Size(w * 0.76f, h * 0.88f)
            )
            // Carne filling tucked inside top opening
            drawCircle(Color(0xFF6D3B22), w * 0.11f, Offset(w * 0.36f, h * 0.48f))
            drawCircle(Color(0xFF8D4E2A), w * 0.12f, Offset(w * 0.52f, h * 0.44f))
            drawCircle(Color(0xFF5D2F19), w * 0.10f, Offset(w * 0.64f, h * 0.50f))
            // Fresh cilantro & white onion
            drawCircle(Color(0xFF43A047), w * 0.065f, Offset(w * 0.42f, h * 0.40f))
            drawCircle(Color(0xFF66BB6A), w * 0.06f, Offset(w * 0.58f, h * 0.40f))
            drawCircle(Color(0xFFFAFAFA), w * 0.045f, Offset(w * 0.49f, h * 0.46f))
            // Bright lime wedge beside taco
            drawArc(
                color = Color(0xFF7CB342),
                startAngle = 20f,
                sweepAngle = 160f,
                useCenter = true,
                topLeft = Offset(w * 0.64f, h * 0.56f),
                size = Size(w * 0.28f, h * 0.28f)
            )
        }

        ExpressDish.TAMALES -> {
            // Golden cornhusk bundle tied in the center with warm masa peeking out
            rotate(-22f, pivot = Offset(w * 0.50f, h * 0.50f)) {
                drawRoundRect(
                    color = Color(0xFFD9B26F),
                    topLeft = Offset(w * 0.12f, h * 0.34f),
                    size = Size(w * 0.76f, h * 0.32f),
                    cornerRadius = CornerRadius(h * 0.15f, h * 0.15f)
                )
                drawRoundRect(
                    color = Color(0xFFF7E2A4),
                    topLeft = Offset(w * 0.24f, h * 0.39f),
                    size = Size(w * 0.42f, h * 0.20f),
                    cornerRadius = CornerRadius(h * 0.08f, h * 0.08f)
                )
                // Red chili stripe & husk tie string
                drawCircle(Color(0xFFC62828), w * 0.06f, Offset(w * 0.40f, h * 0.49f))
                drawLine(Color(0xFF8D6E63), Offset(w * 0.58f, h * 0.30f), Offset(w * 0.58f, h * 0.70f), w * 0.06f, StrokeCap.Round)
            }
        }

        ExpressDish.ELOTE -> {
            // Mexican street corn on a stick with crema bands, cotija cheese & chili dust
            rotate(-32f, pivot = Offset(w * 0.50f, h * 0.50f)) {
                // Wooden skewer stick
                drawLine(Color(0xFFBCAAA4), Offset(w * 0.10f, h * 0.50f), Offset(w * 0.34f, h * 0.50f), w * 0.07f, StrokeCap.Round)
                // Golden roasted corn cob
                drawRoundRect(
                    color = Color(0xFFFFCA28),
                    topLeft = Offset(w * 0.26f, h * 0.30f),
                    size = Size(w * 0.62f, h * 0.40f),
                    cornerRadius = CornerRadius(h * 0.20f, h * 0.20f)
                )
                // Crema & cotija white drizzle + chili flecks
                for (i in 0..2) {
                    val x = w * (0.40f + i * 0.14f)
                    drawLine(Color(0xFFFFFDE7), Offset(x, h * 0.32f), Offset(x, h * 0.68f), w * 0.06f, StrokeCap.Round)
                    drawCircle(Color(0xFFD84315), w * 0.038f, Offset(x + w * 0.04f, h * 0.46f))
                }
            }
        }

        ExpressDish.CHURROS -> {
            // Crisp cinnamon-sugar pastry sticks + chocolate dipping cup
            rotate(-24f, pivot = Offset(w * 0.42f, h * 0.48f)) {
                drawRoundRect(Color(0xFFD48B3B), Offset(w * 0.14f, h * 0.24f), Size(w * 0.58f, h * 0.14f), CornerRadius(h * 0.07f, h * 0.07f))
                drawRoundRect(Color(0xFFC27829), Offset(w * 0.16f, h * 0.44f), Size(w * 0.58f, h * 0.14f), CornerRadius(h * 0.07f, h * 0.07f))
                drawLine(Color(0xFFFFE0B2), Offset(w * 0.20f, h * 0.30f), Offset(w * 0.66f, h * 0.30f), w * 0.03f, StrokeCap.Round)
            }
            // Dark hot chocolate dipping bowl
            drawRoundRect(Color(0xFF4E342E), Offset(w * 0.56f, h * 0.56f), Size(w * 0.34f, h * 0.30f), CornerRadius(h * 0.09f, h * 0.09f))
            drawOval(Color(0xFF2B1611), Offset(w * 0.59f, h * 0.54f), Size(w * 0.28f, h * 0.12f))
        }

        // --- IRISH PUB (6 visually distinct dishes) ---
        ExpressDish.SHEPHERDS_PIE -> {
            // Deep cast-iron baking dish + golden browned piped potato crust + herb garnish
            drawRoundRect(Color(0xFF37474F), Offset(w * 0.10f, h * 0.44f), Size(w * 0.80f, h * 0.40f), CornerRadius(h * 0.14f, h * 0.14f))
            drawOval(Color(0xFF8D4B28), Offset(w * 0.15f, h * 0.36f), Size(w * 0.70f, h * 0.24f))
            // Fluffy golden-browned mashed potato peaks
            drawCircle(Color(0xFFFFE082), w * 0.16f, Offset(w * 0.34f, h * 0.40f))
            drawCircle(Color(0xFFFFD54F), w * 0.18f, Offset(w * 0.52f, h * 0.34f))
            drawCircle(Color(0xFFF5B942), w * 0.15f, Offset(w * 0.68f, h * 0.40f))
            // Parsley sprig
            drawCircle(Color(0xFF2E9B5F), w * 0.07f, Offset(w * 0.50f, h * 0.28f))
        }

        ExpressDish.FISH_AND_CHIPS -> {
            // Crisp beer-battered golden fish fillet + thick pub chips + bright lemon wedge
            // Pub chips fan
            drawRoundRect(Color(0xFFFFCA28), Offset(w * 0.14f, h * 0.56f), Size(w * 0.44f, h * 0.11f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFFF5B014), Offset(w * 0.20f, h * 0.70f), Size(w * 0.46f, h * 0.11f), CornerRadius(3f, 3f))
            // Crisp battered fish fillet on top
            rotate(-16f, pivot = Offset(w * 0.52f, h * 0.42f)) {
                drawOval(Color(0xFFD9822B), Offset(w * 0.14f, h * 0.24f), Size(w * 0.74f, h * 0.34f))
                drawOval(Color(0xFFF2AA4C), Offset(w * 0.22f, h * 0.29f), Size(w * 0.54f, h * 0.20f))
            }
            // Lemon wedge
            drawArc(Color(0xFFFFEE58), 180f, 180f, true, Offset(w * 0.62f, h * 0.58f), Size(w * 0.28f, h * 0.28f))
        }

        ExpressDish.BANGERS_AND_MASH -> {
            // Pub plate + creamy mash mound + 2 seared bangers + rich onion gravy
            drawOval(Color(0xFFECEFF1), Offset(w * 0.08f, h * 0.42f), Size(w * 0.84f, h * 0.44f))
            drawCircle(Color(0xFFFFF8DC), w * 0.24f, Offset(w * 0.48f, h * 0.50f))
            // Two plump seared sausages
            rotate(-18f, pivot = Offset(w * 0.44f, h * 0.42f)) {
                drawRoundRect(Color(0xFF8D3E24), Offset(w * 0.16f, h * 0.30f), Size(w * 0.56f, h * 0.16f), CornerRadius(h * 0.08f, h * 0.08f))
            }
            rotate(16f, pivot = Offset(w * 0.58f, h * 0.48f)) {
                drawRoundRect(Color(0xFF79311B), Offset(w * 0.28f, h * 0.42f), Size(w * 0.56f, h * 0.16f), CornerRadius(h * 0.08f, h * 0.08f))
            }
            // Onion gravy pool & green peas
            drawOval(Color(0xFF4E2A1A).copy(alpha = 0.85f), Offset(w * 0.36f, h * 0.52f), Size(w * 0.30f, h * 0.16f))
            drawCircle(Color(0xFF43A047), w * 0.055f, Offset(w * 0.26f, h * 0.66f))
            drawCircle(Color(0xFF43A047), w * 0.055f, Offset(w * 0.36f, h * 0.70f))
        }

        ExpressDish.IRISH_STEW -> {
            // Rustic stoneware bowl with rich lamb stew, orange carrot discs, potatoes & thyme
            drawArc(Color(0xFF2E5947), 0f, 180f, true, Offset(w * 0.10f, h * 0.24f), Size(w * 0.80f, h * 0.70f))
            drawOval(Color(0xFF5C2E1B), Offset(w * 0.14f, h * 0.30f), Size(w * 0.72f, h * 0.28f))
            drawCircle(Color(0xFFFF7043), w * 0.08f, Offset(w * 0.36f, h * 0.42f))
            drawCircle(Color(0xFFFFE082), w * 0.09f, Offset(w * 0.56f, h * 0.40f))
            drawCircle(Color(0xFF3E1F13), w * 0.085f, Offset(w * 0.46f, h * 0.48f))
            drawCircle(Color(0xFF66BB6A), w * 0.06f, Offset(w * 0.64f, h * 0.46f))
        }

        ExpressDish.IRISH_SODA_BREAD -> {
            // Rustic round golden-crust loaf scored with a classic cross + yellow butter pat
            drawCircle(Color(0xFFC98A42), w * 0.38f, Offset(w * 0.48f, h * 0.54f))
            drawCircle(Color(0xFFE0AC69), w * 0.31f, Offset(w * 0.47f, h * 0.50f))
            // Traditional cross score on top of loaf
            drawLine(Color(0xFF6D3E18), Offset(w * 0.30f, h * 0.50f), Offset(w * 0.66f, h * 0.50f), w * 0.07f, StrokeCap.Round)
            drawLine(Color(0xFF6D3E18), Offset(w * 0.48f, h * 0.32f), Offset(w * 0.48f, h * 0.68f), w * 0.07f, StrokeCap.Round)
            // Melting Kerry butter pat on top-right
            drawRoundRect(Color(0xFFFFEE58), Offset(w * 0.56f, h * 0.22f), Size(w * 0.28f, h * 0.22f), CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFFF9A825), Offset(w * 0.56f, h * 0.22f), Size(w * 0.28f, h * 0.22f), CornerRadius(4f, 4f), style = Stroke(w * 0.04f))
        }

        ExpressDish.BOXTY_PANCAKES -> {
            // Stack of 3 golden griddled Irish potato pancakes with butter pat & chives
            val ys = listOf(h * 0.60f, h * 0.47f, h * 0.34f)
            ys.forEachIndexed { idx, y ->
                drawOval(
                    color = if (idx == 2) Color(0xFFE9AE4E) else Color(0xFFC8832E),
                    topLeft = Offset(w * 0.14f, y),
                    size = Size(w * 0.72f, h * 0.26f)
                )
            }
            // Melting butter square + fresh green chives
            drawRoundRect(Color(0xFFFFF176), Offset(w * 0.40f, h * 0.34f), Size(w * 0.20f, h * 0.14f), CornerRadius(3f, 3f))
            drawCircle(Color(0xFF2E9B5F), w * 0.045f, Offset(w * 0.34f, h * 0.46f))
            drawCircle(Color(0xFF2E9B5F), w * 0.045f, Offset(w * 0.66f, h * 0.44f))
        }

        // --- ITALIA (2 classics) ---
        ExpressDish.RAVIOLI -> {
            drawRoundRect(Color(0xFFF6D27D), Offset(w * 0.18f, h * 0.22f), Size(w * 0.64f, h * 0.56f), CornerRadius(w * 0.14f, w * 0.14f))
            drawRoundRect(Color(0xFFC9973E), Offset(w * 0.18f, h * 0.22f), Size(w * 0.64f, h * 0.56f), CornerRadius(w * 0.14f, w * 0.14f), style = Stroke(w * 0.06f))
            drawCircle(Color(0xFFD32F2F), w * 0.14f, Offset(w * 0.50f, h * 0.50f))
            drawCircle(Color(0xFF43A047), w * 0.07f, Offset(w * 0.58f, h * 0.40f))
        }

        ExpressDish.BRUSCHETTA -> {
            drawOval(Color(0xFFC68A48), Offset(w * 0.10f, h * 0.40f), Size(w * 0.80f, h * 0.44f))
            drawCircle(Color(0xFFE53935), w * 0.12f, Offset(w * 0.38f, h * 0.48f))
            drawCircle(Color(0xFFEF5350), w * 0.12f, Offset(w * 0.58f, h * 0.46f))
            drawCircle(Color(0xFF2E7D32), w * 0.08f, Offset(w * 0.50f, h * 0.38f))
        }

        // --- PARIS (2 classics) ---
        ExpressDish.CROISSANTS -> {
            drawArc(Color(0xFFE5A443), 185f, 170f, false, Offset(w * 0.16f, h * 0.28f), Size(w * 0.68f, h * 0.62f), style = Stroke(w * 0.22f, cap = StrokeCap.Round))
            drawArc(Color(0xFFF6C873), 205f, 130f, false, Offset(w * 0.22f, h * 0.32f), Size(w * 0.56f, h * 0.50f), style = Stroke(w * 0.10f, cap = StrokeCap.Round))
        }

        ExpressDish.MACARONS -> {
            drawOval(Color(0xFFF48FB1), Offset(w * 0.16f, h * 0.24f), Size(w * 0.68f, h * 0.28f))
            drawRoundRect(Color(0xFFFFF8E1), Offset(w * 0.18f, h * 0.46f), Size(w * 0.64f, h * 0.12f), CornerRadius(4f, 4f))
            drawOval(Color(0xFFEC407A), Offset(w * 0.16f, h * 0.54f), Size(w * 0.68f, h * 0.26f))
        }

        // --- CHINA (2 classics) ---
        ExpressDish.DUMPLINGS -> {
            drawArc(Color(0xFFFFF3E0), 180f, 180f, true, Offset(w * 0.12f, h * 0.26f), Size(w * 0.76f, h * 0.78f))
            drawArc(Color(0xFFD7CCC8), 180f, 180f, false, Offset(w * 0.12f, h * 0.26f), Size(w * 0.76f, h * 0.78f), style = Stroke(w * 0.06f))
            drawLine(Color(0xFFBCAAA4), Offset(w * 0.34f, h * 0.42f), Offset(w * 0.40f, h * 0.54f), w * 0.04f, StrokeCap.Round)
            drawLine(Color(0xFFBCAAA4), Offset(w * 0.50f, h * 0.36f), Offset(w * 0.50f, h * 0.52f), w * 0.04f, StrokeCap.Round)
            drawLine(Color(0xFFBCAAA4), Offset(w * 0.66f, h * 0.42f), Offset(w * 0.60f, h * 0.54f), w * 0.04f, StrokeCap.Round)
        }

        ExpressDish.BAO -> {
            drawOval(Color(0xFFFFFBF2), Offset(w * 0.14f, h * 0.24f), Size(w * 0.72f, h * 0.58f))
            drawOval(Color(0xFFD7CCC8), Offset(w * 0.14f, h * 0.24f), Size(w * 0.72f, h * 0.58f), style = Stroke(w * 0.05f))
            drawCircle(Color(0xFFE0CFC1), w * 0.08f, Offset(w * 0.50f, h * 0.34f))
        }
    }
}
