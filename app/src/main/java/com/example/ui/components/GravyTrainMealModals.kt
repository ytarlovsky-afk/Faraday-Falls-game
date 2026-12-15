package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dining
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.GravyTrainDishId
import com.example.model.GravyTrainFoodSource
import com.example.model.GravyTrainMealState
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassLight
import com.example.ui.theme.BrassMid
import com.example.ui.theme.ChampagneText
import com.example.ui.theme.FestivePalette
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.SlateMid
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodVoid

@Composable
fun GravyTrainKidsFoodDialog(
    mealState: GravyTrainMealState,
    onSelectDish: (GravyTrainDishId) -> Unit,
    onSwitchToFinnEnds: () -> Unit,
    onDismiss: () -> Unit
) {
    val trainDishes = GravyTrainDishId.entries.filter { it.source == GravyTrainFoodSource.TUSCAN_TRAIN }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            val responsiveMaxHeight = (maxHeight - 8.dp).coerceAtLeast(220.dp)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .heightIn(max = responsiveMaxHeight)
                    .testTag("gravy_kids_food_dialog"),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = WoodVoid),
                border = BorderStroke(2.5.dp, BrassMid),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(FestivePalette.RubyBell),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Train,
                                contentDescription = null,
                                tint = ChampagneText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Tuscan Train — Kids' Pasta",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = BrassLight
                            )
                            Text(
                                text = "Lift glass warming domes off the passing train cars!",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneText.copy(alpha = 0.85f)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("gravy_kids_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = ChampagneText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Passenger order cards for Ayla & Zoey
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PassengerOrderCard(
                        name = "Ayla ('Pa-ta!')",
                        progress = if (mealState.aylaServed) "1/1 Served" else "0/1 Needed",
                        details = "Classic Spaghetti",
                        complete = mealState.aylaServed,
                        accent = FestivePalette.RubyBell,
                        modifier = Modifier.weight(1f)
                    )
                    PassengerOrderCard(
                        name = "Zoey's Pasta Flight",
                        progress = "${mealState.zoeyPastaCount}/3 Served",
                        details = "Penne • Rigatoni • Fusilli",
                        complete = mealState.zoeyPastaCount == 3,
                        accent = FestivePalette.GoldBell,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Polished steel rail track accent bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(BrassDark, BrassLight, Color(0xFFD6DEE8), BrassLight, BrassDark)
                            )
                        )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 2-column grid of passing flatbed train warming-dome dishes
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    trainDishes.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { dish ->
                                val isServed = dish in mealState.kidsSelectedDishes
                                val accentColor = when (dish.targetDiner) {
                                    "Ayla" -> FestivePalette.RubyBell
                                    "Zoey" -> FestivePalette.GoldBell
                                    else -> SlateMid
                                }
                                FoodStationCard(
                                    dish = dish,
                                    isServed = isServed,
                                    accentColor = accentColor,
                                    tag = "gravy_kids_dish_${dish.name.lowercase()}",
                                    onClick = { onSelectDish(dish) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Parchment story feedback strip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ParchmentLight,
                    border = BorderStroke(1.5.dp, BrassMid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = mealState.kidsFeedback,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = ParchmentInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                if (mealState.kidsMealComplete) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (!mealState.finnMealComplete) onSwitchToFinnEnds() else onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("gravy_kids_continue_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FestivePalette.PineBell,
                            contentColor = ChampagneText
                        )
                    ) {
                        Text(
                            text = if (!mealState.finnMealComplete) {
                                "Kids Served! Pick Finn's Food from Track Ends"
                            } else {
                                "Family Dinner Served! Back to Dining Room"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                }
            }
        }
    }
}

@Composable
fun GravyTrainFinnFoodDialog(
    mealState: GravyTrainMealState,
    onSelectDish: (GravyTrainDishId) -> Unit,
    onSwitchToKidsTrain: () -> Unit,
    onDismiss: () -> Unit
) {
    val endDishes = GravyTrainDishId.entries.filter { it.source == GravyTrainFoodSource.GENERAL_PICKUP_ENDS }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            val responsiveMaxHeight = (maxHeight - 8.dp).coerceAtLeast(220.dp)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .heightIn(max = responsiveMaxHeight)
                    .testTag("gravy_finn_food_dialog"),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = WoodVoid),
                border = BorderStroke(2.5.dp, BrassMid),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(FestivePalette.PineBell),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = ChampagneText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "General Pickup Ends — Finn",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = BrassLight
                            )
                            Text(
                                text = "Grab global plates at the curved ends of the other aisles!",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneText.copy(alpha = 0.85f)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("gravy_finn_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = ChampagneText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                PassengerOrderCard(
                    name = "Finn's Global Sampler Platter",
                    progress = "${mealState.finnDishCount}/3 Loop Ends",
                    details = "Mexican End (Tacos)  •  Asian End (Sushi)  •  Ireland Counter (Shepherd's Pie)",
                    complete = mealState.finnMealComplete,
                    accent = FestivePalette.PineBell,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    endDishes.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { dish ->
                                val isServed = dish in mealState.finnSelectedDishes
                                val accentColor = when {
                                    dish.stationLabel.contains("Mexican") -> Color(0xFFD46A2E)
                                    dish.stationLabel.contains("Asian") -> FestivePalette.RubyBell
                                    dish.stationLabel.contains("Ireland") || dish.stationLabel.contains("Irish") -> FestivePalette.PineBell
                                    else -> FestivePalette.GoldBell
                                }
                                FoodStationCard(
                                    dish = dish,
                                    isServed = isServed,
                                    accentColor = accentColor,
                                    tag = "gravy_finn_dish_${dish.name.lowercase()}",
                                    onClick = { onSelectDish(dish) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ParchmentLight,
                    border = BorderStroke(1.5.dp, BrassMid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = mealState.finnFeedback,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = ParchmentInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                if (mealState.finnMealComplete) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (!mealState.kidsMealComplete) onSwitchToKidsTrain() else onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("gravy_finn_continue_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FestivePalette.PineBell,
                            contentColor = ChampagneText
                        )
                    ) {
                        Text(
                            text = if (!mealState.kidsMealComplete) {
                                "Finn's Platter Ready! Pick Kids' Pasta from Train"
                            } else {
                                "Family Dinner Served! Back to Dining Room"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun PassengerOrderCard(
    name: String,
    progress: String,
    details: String,
    complete: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (complete) FestivePalette.PineBell.copy(alpha = 0.24f) else SlateDeep,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (complete) Color(0xFF69F0AE) else accent.copy(alpha = 0.75f)
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ChampagneText,
                    maxLines = 1
                )
                if (complete) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Complete",
                        tint = Color(0xFF69F0AE),
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = progress,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = BrassLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = details,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = ChampagneText.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun FoodStationCard(
    dish: GravyTrainDishId,
    isServed: Boolean,
    accentColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 96.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(16.dp),
        color = if (isServed) FestivePalette.PineBell.copy(alpha = 0.30f) else WoodDark,
        border = BorderStroke(
            width = if (isServed) 2.dp else 1.5.dp,
            color = if (isServed) Color(0xFF69F0AE) else accentColor.copy(alpha = 0.85f)
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = dish.stationLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = BrassLight,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
                Icon(
                    imageVector = if (isServed) {
                        Icons.Rounded.CheckCircle
                    } else if (dish.source == GravyTrainFoodSource.TUSCAN_TRAIN) {
                        Icons.Rounded.Dining
                    } else {
                        Icons.Rounded.Restaurant
                    },
                    contentDescription = null,
                    tint = if (isServed) Color(0xFF69F0AE) else BrassLight,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = dish.displayName,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ChampagneText,
                maxLines = 1
            )
            Text(
                text = dish.description,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, lineHeight = 13.sp),
                color = ChampagneText.copy(alpha = 0.78f),
                maxLines = 3
            )
        }
    }
}
