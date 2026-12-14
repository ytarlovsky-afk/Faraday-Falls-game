package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ItemId
import com.example.model.MudroomItemId
import com.example.ui.theme.BrassMid

/**
 * High-resolution hand-inked painterly transparent PNG drawables matching the exact
 * Faraday Falls mudroom and village room artwork for every searchable & draggable item.
 */
@DrawableRes
fun mudroomItemDrawableRes(itemId: MudroomItemId): Int = when (itemId) {
    MudroomItemId.FALLEN_PARKA -> R.drawable.img_item_fallen_parka
    MudroomItemId.PUFFER_COAT -> R.drawable.img_item_puffer_coat
    MudroomItemId.KNIT_MITTENS -> R.drawable.img_item_knit_mittens
    MudroomItemId.PLAID_SCARF -> R.drawable.img_item_plaid_scarf
    MudroomItemId.SNOW_BOOTS -> R.drawable.img_item_snow_boots
    MudroomItemId.WET_SNEAKERS -> R.drawable.img_item_wet_sneakers
}

@DrawableRes
fun inventoryItemDrawableRes(itemId: ItemId): Int? = when (itemId) {
    ItemId.BRASS_OVERRIDE_KEY -> R.drawable.img_item_brass_key
    ItemId.CRYSTALLIZED_HONEY -> R.drawable.img_item_honey_jar
    ItemId.CONDUCTOR_KEY -> R.drawable.img_item_conductor_key
    ItemId.COPPER_LEAD -> R.drawable.img_item_copper_lead
    ItemId.RIDGE_CRYSTAL -> R.drawable.img_item_ridge_crystal
    ItemId.MINERAL_CHARM -> R.drawable.img_item_mineral_charm
    else -> null
}

@Composable
fun MudroomItemSpriteImage(
    itemId: MudroomItemId,
    contentDescription: String? = itemId.displayName,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = mudroomItemDrawableRes(itemId)),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
fun InventoryItemSpriteImage(
    itemId: ItemId,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    val drawableRes = inventoryItemDrawableRes(itemId)
    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
    } else {
        // Leather-bound clue notebook / recipe card fallback for non-draggable paper clues
        Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            val strokeW = (w * 0.045f).coerceIn(1.2.dp.toPx(), 2.4.dp.toPx())
            drawRoundRect(
                color = Color(0xFF7B4A27),
                topLeft = Offset(w * 0.18f, h * 0.12f),
                size = Size(w * 0.64f, h * 0.76f),
                cornerRadius = CornerRadius(7f, 7f)
            )
            drawRoundRect(
                color = BrassMid,
                topLeft = Offset(w * 0.18f, h * 0.12f),
                size = Size(w * 0.64f, h * 0.76f),
                cornerRadius = CornerRadius(7f, 7f),
                style = Stroke(strokeW)
            )
            drawLine(Color(0xFFF6E7C8), Offset(w * 0.30f, h * 0.34f), Offset(w * 0.70f, h * 0.34f), strokeW)
            drawLine(Color(0xFFF6E7C8), Offset(w * 0.30f, h * 0.50f), Offset(w * 0.65f, h * 0.50f), strokeW)
            drawLine(Color(0xFFF6E7C8), Offset(w * 0.30f, h * 0.66f), Offset(w * 0.58f, h * 0.66f), strokeW)
        }
    }
}
