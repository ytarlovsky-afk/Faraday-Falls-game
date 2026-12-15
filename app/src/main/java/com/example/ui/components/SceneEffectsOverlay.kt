package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameUiState
import com.example.model.KidsWingSubRoom
import com.example.model.RoomId
import com.example.model.SmartHouseView
import com.example.ui.theme.WoodVoid

/**
 * Canonical 10-scene effect profile mapped directly from the active room and sub-view.
 * Only the single active profile mounts an animation loop; inactive scenes run zero loops.
 */
enum class SceneEffectProfile(val assetId: String) {
    WHISTLE_STOP_KITCHEN("17601.png"),
    STERLING_ROCK_LAB("17602.png"),
    LITTLE_SPROUTS_DEPOT("17599.png"),
    GENERAL_GROCERY("17598.png"),
    APOTHECARY("17597.png"),
    RISING_SPOON("17596.png"),
    STERLING_LIVING_ROOM("17595.png"),
    STERLING_KITCHEN("17594.png"),
    STERLING_MUDROOM("17588.png"),
    STERLING_BATHROOM("17587.png");

    companion object {
        fun resolve(
            roomId: RoomId,
            isExteriorView: Boolean,
            smartHouseView: SmartHouseView,
            kidsWingSubRoom: KidsWingSubRoom
        ): SceneEffectProfile? {
            if (isExteriorView) return null
            return when (roomId) {
                RoomId.GRAVY_TRAIN -> WHISTLE_STOP_KITCHEN
                RoomId.SECRET_LAB -> STERLING_ROCK_LAB
                RoomId.LITTLE_SPROUTS_DEPOT -> LITTLE_SPROUTS_DEPOT
                RoomId.CLOCKWORK_MERCANTILE -> GENERAL_GROCERY
                RoomId.APOTHECARY -> APOTHECARY
                RoomId.RISING_SPOON -> RISING_SPOON
                RoomId.SMART_HOUSE -> when (smartHouseView) {
                    SmartHouseView.KITCHEN_PANTRY -> STERLING_KITCHEN
                    SmartHouseView.LIVING_HEARTH -> STERLING_LIVING_ROOM
                    SmartHouseView.GREAT_ROOM, SmartHouseView.UPSTAIRS_HALLWAY -> null
                }
                RoomId.MUDROOM -> STERLING_MUDROOM
                RoomId.KIDS_WING -> when (kidsWingSubRoom) {
                    KidsWingSubRoom.OCEAN_BATHROOM -> STERLING_BATHROOM
                    KidsWingSubRoom.AURORA_LAB, KidsWingSubRoom.STARRY_NEST -> null
                }
                else -> null
            }
        }
    }
}

/**
 * Unified percentage-scaled scene effects overlay mounted directly over the active background
 * artwork container. Only the currently active scene mounts a particle/animation loop so
 * inactive scenes remain completely paused.
 */
@Composable
fun SceneEffectsOverlay(
    roomId: RoomId,
    isExteriorView: Boolean,
    state: GameUiState,
    onMudroomFloodSequenceComplete: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeProfile = SceneEffectProfile.resolve(
        roomId = roomId,
        isExteriorView = isExteriorView,
        smartHouseView = state.smartHouseState.activeView,
        kidsWingSubRoom = state.kidsWingSubRoom
    ) ?: return

    // Keying by activeProfile disposes inactive scene loops automatically and starts only the active one.
    key(activeProfile) {
        val cycleMs = when (activeProfile) {
            SceneEffectProfile.RISING_SPOON,
            SceneEffectProfile.STERLING_LIVING_ROOM -> 3600
            SceneEffectProfile.STERLING_BATHROOM -> 4200
            else -> 4000
        }
        val infiniteTransition = rememberInfiniteTransition(label = "scene_fx_${activeProfile.name}")
        val phase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = cycleMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "scene_fx_phase_${activeProfile.name}"
        )

        // Interactive 2-second brass gear & glowing floor arrow rotation for General Grocery
        val grocerySpinProgress = remember { Animatable(0f) }
        if (activeProfile == SceneEffectProfile.GENERAL_GROCERY) {
            LaunchedEffect(state.mercantileSpinNonce) {
                if (state.mercantileSpinNonce > 0) {
                    grocerySpinProgress.snapTo(0f)
                    grocerySpinProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 2000, easing = FastOutSlowInEasing)
                    )
                    grocerySpinProgress.snapTo(0f)
                }
            }
        }

        // Interactive 2.5-second Flood & Drain sequence for Sterling Mudroom
        val mudroomFloodProgress = remember { Animatable(0f) }
        var showFloodWarningBanner by remember { mutableStateOf(false) }
        if (activeProfile == SceneEffectProfile.STERLING_MUDROOM) {
            LaunchedEffect(state.mudroomState.floodSequenceNonce) {
                if (state.mudroomState.floodSequenceNonce > 0) {
                    showFloodWarningBanner = true
                    mudroomFloodProgress.snapTo(0f)
                    mudroomFloodProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 2500, easing = LinearEasing)
                    )
                    mudroomFloodProgress.snapTo(0f)
                    showFloodWarningBanner = false
                    onMudroomFloodSequenceComplete()
                }
            }
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("scene_effects_overlay_${activeProfile.name.lowercase()}")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.width <= 0f || size.height <= 0f) return@Canvas
                when (activeProfile) {
                    SceneEffectProfile.WHISTLE_STOP_KITCHEN -> drawWhistleStopEffects(
                        phase = phase,
                        hideAmbientTrains = state.whistleStopExpress.isActive
                    )
                    SceneEffectProfile.STERLING_ROCK_LAB -> drawRockLabEffects(phase)
                    SceneEffectProfile.LITTLE_SPROUTS_DEPOT -> drawLittleSproutsEffects(phase)
                    SceneEffectProfile.GENERAL_GROCERY -> drawGeneralGroceryEffects(
                        phase = phase,
                        spinProgress = grocerySpinProgress.value
                    )
                    SceneEffectProfile.APOTHECARY -> drawApothecaryEffects(phase)
                    SceneEffectProfile.RISING_SPOON -> drawRisingSpoonEffects(phase)
                    SceneEffectProfile.STERLING_LIVING_ROOM -> drawLivingRoomEffects(phase)
                    SceneEffectProfile.STERLING_KITCHEN -> drawKitchenEffects(phase)
                    SceneEffectProfile.STERLING_MUDROOM -> drawMudroomEffects(
                        phase = phase,
                        floodProgress = mudroomFloodProgress.value
                    )
                    SceneEffectProfile.STERLING_BATHROOM -> drawBathroomEffects(
                        phase = phase,
                        bubblesActive = state.kidsWingBubblesActive
                    )
                }
            }

            // Live Mudroom Flood Warning banner during the 2.5s Flood & Drain sequence
            if (activeProfile == SceneEffectProfile.STERLING_MUDROOM) {
                AnimatedVisibility(
                    visible = showFloodWarningBanner || state.mudroomState.isFlooding,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(260)),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp, start = 12.dp, end = 12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = WoodVoid.copy(alpha = 0.92f),
                        border = BorderStroke(1.6.dp, Color(0xFF40E8FF)),
                        shadowElevation = 8.dp,
                        modifier = Modifier.testTag("mudroom_flood_warning_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = "Flood Warning",
                                tint = Color(0xFF40E8FF),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Flood Warning: Clear Floor Items!",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = Color(0xFFE0F7FA)
                            )
                        }
                    }
                }
            }
        }
    }
}
