package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.ChapterOneData
import com.example.data.FaradayStoryData
import com.example.model.ActiveOverlay
import com.example.model.ApothecaryActionType
import com.example.model.ChapterOneStage
import com.example.model.ChoiceId
import com.example.model.DialogueDockZone
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.GeneralGroceryAisle
import com.example.model.GravyTrainActionType
import com.example.model.GravyTrainDishId
import com.example.model.Hotspot
import com.example.model.HotspotKind
import com.example.model.HouseMiniGameType
import com.example.model.ItemId
import com.example.model.KidsWingActionType
import com.example.model.KidsWingSubRoom
import com.example.model.MercantileActionType
import com.example.model.MudroomActionType
import com.example.model.MudroomDropZone
import com.example.model.MudroomItemId
import com.example.model.RoomId
import com.example.model.SceneGeometry
import com.example.model.SmartHouseActionType
import com.example.model.SmartHouseView
import com.example.model.StoryChoiceOption
import com.example.style.StyleConfig
import com.example.ui.components.ActiveDrag
import com.example.ui.components.ChapterOneCompleteDialog
import com.example.ui.components.ChapterOneObjectiveBar
import com.example.ui.components.ChapterOneScenePropsOverlay
import com.example.ui.components.ChaoticLabNotebookDialog
import com.example.ui.components.ClockworkMercantileRegisterOverlay
import com.example.ui.components.ClockworkMercantileSceneCanvas
import com.example.ui.components.ContraptionInspectionDialog
import com.example.ui.components.DominiAdaptiveCabinet
import com.example.ui.components.DominiLandscapeSideHud
import com.example.ui.components.DominiOrnateWoodHeader
import com.example.ui.components.DominiParchmentNarrativeFrame
import com.example.ui.components.DominiSlateBottomHud
import com.example.ui.components.DragPayload
import com.example.ui.components.EndlessPantryDialog
import com.example.ui.components.ExplorerPassportDialog
import com.example.ui.components.FloatingDialogueOverlay
import com.example.ui.components.HouseMiniGameDialogHost
import com.example.ui.components.InlineSceneBottomDockPanel
import com.example.ui.components.InlineSceneTopHudOverlay
import com.example.ui.components.InlineSceneZoomedTargetLayer
import com.example.ui.components.rememberInlineSceneMiniGameController
import com.example.ui.components.GravyTrainFinnFoodDialog
import com.example.ui.components.GravyTrainKidsFoodDialog
import com.example.ui.components.ItemInspectDialog
import com.example.ui.components.KidsWingSceneCanvas
import com.example.ui.components.MudroomSceneCanvas
import com.example.ui.components.PuzzleDialogHost
import com.example.ui.components.SceneEffectsOverlay
import com.example.ui.components.SmartHouseSceneCanvas
import com.example.ui.components.StoryChoiceDialog
import com.example.ui.components.StoryJournalDialog
import com.example.ui.components.VillageMapDialog
import com.example.ui.components.WhistleStopExpressHudOverlay
import com.example.ui.components.WhistleStopExpressTracksLayer
import com.example.ui.components.rememberExpressTrackPhase
import com.example.ui.components.InventoryItemSpriteImage
import com.example.ui.components.MudroomItemSpriteImage
import com.example.ui.components.itemIconVector
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassLight
import com.example.ui.theme.BrassMid
import com.example.ui.theme.ChampagneText
import com.example.ui.theme.EvergreenPine
import com.example.ui.theme.FestivePalette
import com.example.ui.theme.SlateMid
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodVoid
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private data class SceneCrossfadeKey(
    val roomId: RoomId,
    val isExterior: Boolean
)

@Composable
fun EscapeRoomScreen(
    state: GameUiState,
    onHotspotTapped: (Hotspot) -> Unit,
    onItemTapped: (ItemId) -> Unit,
    onSelectMudroomItem: (MudroomItemId) -> Unit,
    onDropMudroomItem: (MudroomItemId, MudroomDropZone) -> Unit,
    onDropInventoryItem: (ItemId, String) -> Unit,
    onQuickUseItem: (ItemId, String) -> Unit,
    onSelectChoice: (ChoiceId, StoryChoiceOption) -> Unit,
    onCheckFluff: () -> Unit,
    onOpenWorld: () -> Unit = {},
    onEnterBuildingInterior: () -> Unit = {},
    onExitBuilding: () -> Unit = {},
    onSelectSmartHouseView: (SmartHouseView) -> Unit = {},
    onSelectKidsWingSubRoom: (KidsWingSubRoom) -> Unit = {},
    onNavigateSterlingRoom: (RoomId, SmartHouseView?, KidsWingSubRoom?) -> Unit = { _, _, _ -> },
    onOpenContraptionInspection: () -> Unit = {},
    onSetQuarkCharged: (Boolean) -> Unit = {},
    onSetGateOpen: (Boolean) -> Unit = {},
    onSelectGroceryAisle: (GeneralGroceryAisle) -> Unit = {},
    onMudroomFloodSequenceComplete: () -> Unit = {},
    onOpenWhistleStopExpress: () -> Unit = {},
    onStartNewExpressOrder: () -> Unit = {},
    onResetExpressRun: () -> Unit = {},
    onCloseWhistleStopExpress: () -> Unit = {},
    onToggleExpressSpeed: () -> Unit = {},
    onToggleExpressPlate: () -> Unit = {},
    onTapExpressCar: (String, Float, Float) -> Unit = { _, _, _ -> },
    onDropExpressPlate: (String) -> Unit = {},
    onOpenMap: () -> Unit,
    onOpenJournal: () -> Unit,
    onToggleDebugHotspots: () -> Unit,
    onToggleOrientation: () -> Unit = {},
    onTravelToRoom: (RoomId) -> Unit,
    onAdvanceNextRoom: () -> Unit,
    onDismissOverlay: () -> Unit,
    onReturnToTitle: () -> Unit,
    onTapSmartHouseControl: (Int) -> Unit,
    onResetSmartHouse: () -> Unit,
    onCycleOvenDial: (Int, Int) -> Unit,
    onSubmitOvenDial: () -> Unit,
    onTapTrainBell: (Int) -> Unit,
    onResetTrainChimes: () -> Unit,
    onSelectGravyTrainKidsDish: (GravyTrainDishId) -> Unit,
    onSelectGravyTrainFinnDish: (GravyTrainDishId) -> Unit,
    onOpenGravyTrainKidsModal: () -> Unit,
    onOpenGravyTrainFinnModal: () -> Unit,
    onFlipBedrockSwitch: (Int) -> Unit,
    onResetBedrock: () -> Unit,
    onRotateRing: (Int) -> Unit,
    onResetRings: () -> Unit,
    onAdvanceDialogueBeat: () -> Unit = {},
    onRunDialogueCta: (String) -> Unit = {},
    onToggleDialogueMinimized: () -> Unit = {},
    onReopenDialogue: (String) -> Unit = {},
    onOpenLabNotebook: () -> Unit = {},
    onSelectLabNotebookPage: (Int) -> Unit = {},
    onPantryAction: (String) -> Unit = {},
    onResumeStory: () -> Unit = {},
    onOpenHouseMiniGame: (HouseMiniGameType) -> Unit = {},
    onRecordHouseMiniGameScore: (HouseMiniGameType, Int) -> Unit = { _, _ -> },
    onOpenPassport: () -> Unit = {},
    onDismissPassportBanner: () -> Unit = {},
    onQuickPlayExpressFromPassport: () -> Unit = {}
) {
    BackHandler {
        when {
            state.activeOverlay != ActiveOverlay.None -> onDismissOverlay()
            state.whistleStopExpress.isActive -> onCloseWhistleStopExpress()
            !state.isShowingBuildingExterior && state.currentRoom.exteriorView != null -> onExitBuilding()
            state.worldMapState.hasVisitedWorld -> onOpenWorld()
            else -> onReturnToTitle()
        }
    }

    val isPreFluffChapter = state.gameMode == GameMode.STORY || state.currentRoomId in setOf(
        RoomId.EXTERIOR,
        RoomId.PORCH,
        RoomId.MUDROOM,
        RoomId.SMART_HOUSE
    )

    val density = LocalDensity.current
    val dragLiftPx = with(density) { 36.dp.toPx() }
    var cabinetRootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var sceneContentBounds by remember { mutableStateOf<Rect?>(null) }
    var activeDrag by remember { mutableStateOf<ActiveDrag?>(null) }

    fun resolveMudroomDropZoneAt(rootPos: Offset): MudroomDropZone? {
        val bounds = sceneContentBounds ?: return null
        val adjusted = Offset(rootPos.x, rootPos.y - dragLiftPx)
        if (!bounds.contains(adjusted)) return null
        val normX = (adjusted.x - bounds.left) / bounds.width
        val normY = (adjusted.y - bounds.top) / bounds.height
        val room = FaradayStoryData.roomFor(RoomId.MUDROOM)
        val targets = room.hotspots.mapNotNull { h ->
            val kind = h.kind as? HotspotKind.MudroomDropTarget ?: return@mapNotNull null
            Pair(h, kind.zone)
        }
        // Check generous bounding box match first, falling back to closest drop zone in the mudroom cabinet/floor
        val direct = targets.firstOrNull { (h, _) ->
            val padX = h.normWidth / 2f + 0.06f
            val padY = h.normHeight / 2f + 0.06f
            abs(normX - h.normX) <= padX && abs(normY - h.normY) <= padY
        }
        return direct?.second
    }

    fun resolveInventoryHotspotAt(rootPos: Offset): Hotspot? {
        val bounds = sceneContentBounds ?: return null
        val adjusted = Offset(rootPos.x, rootPos.y - dragLiftPx)
        if (!bounds.contains(adjusted)) return null
        val normX = (adjusted.x - bounds.left) / bounds.width
        val normY = (adjusted.y - bounds.top) / bounds.height
        return state.activeSceneHotspots.firstOrNull { h ->
            val padX = h.normWidth / 2f + 0.07f
            val padY = h.normHeight / 2f + 0.07f
            abs(normX - h.normX) <= padX && abs(normY - h.normY) <= padY
        }
    }

    val hoveredDropZone: MudroomDropZone? = activeDrag?.let { drag ->
        if (drag.payload is DragPayload.MudroomGear && state.currentRoomId == RoomId.MUDROOM) {
            resolveMudroomDropZoneAt(drag.rootPosition)
        } else null
    }

    val startDrag: (DragPayload, Offset) -> Unit = { payload, rootPos ->
        activeDrag = ActiveDrag(payload = payload, rootPosition = rootPos)
    }
    val moveDrag: (Offset) -> Unit = { delta ->
        activeDrag = activeDrag?.let { it.copy(rootPosition = it.rootPosition + delta) }
    }
    val finishDrag: () -> Unit = {
        val finished = activeDrag
        activeDrag = null
        if (finished != null) {
            when (val payload = finished.payload) {
                is DragPayload.MudroomGear -> {
                    val zone = resolveMudroomDropZoneAt(finished.rootPosition)
                    if (zone != null) {
                        onDropMudroomItem(payload.itemId, zone)
                    }
                }
                is DragPayload.InventoryGear -> {
                    val hotspot = resolveInventoryHotspotAt(finished.rootPosition)
                    if (hotspot != null) {
                        onDropInventoryItem(payload.itemId, hotspot.id)
                    }
                }
            }
        }
    }

    DominiAdaptiveCabinet(
        modifier = Modifier.onGloballyPositioned { cabinetRootTopLeft = it.positionInRoot() }
    ) { isLandscape ->
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    DominiOrnateWoodHeader(
                        state = state,
                        compactLandscape = true,
                        onOpenWorld = onOpenWorld,
                        onOpenMap = onOpenMap,
                        onOpenJournal = onOpenJournal,
                        onOpenPassport = onOpenPassport,
                        onToggleOrientation = onToggleOrientation,
                        onToggleDebugHotspots = onToggleDebugHotspots
                    )

                    if (state.gameMode == GameMode.STORY) {
                        ChapterOneObjectiveBar(
                            ch1 = state.chapterOneState,
                            onOpenNotebook = onOpenLabNotebook,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Crossfade(
                        targetState = SceneCrossfadeKey(state.currentRoomId, state.isShowingBuildingExterior),
                        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                        label = "room_scene_crossfade_land",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { sceneKey ->
                        ZoomableDominiSceneViewport(
                            roomId = sceneKey.roomId,
                            isExteriorView = sceneKey.isExterior,
                            state = state,
                            isLandscape = true,
                            isPreFluffChapter = isPreFluffChapter,
                            activeDragMudroomItem = (activeDrag?.payload as? DragPayload.MudroomGear)?.itemId,
                            hoveredDropZone = hoveredDropZone,
                            onSceneContentBoundsChanged = { sceneContentBounds = it },
                            onHotspotTapped = onHotspotTapped,
                            onOpenWorld = onOpenWorld,
                            onEnterBuildingInterior = onEnterBuildingInterior,
                            onExitBuilding = onExitBuilding,
                            onSelectSmartHouseView = onSelectSmartHouseView,
                            onSelectKidsWingSubRoom = onSelectKidsWingSubRoom,
                            onNavigateSterlingRoom = onNavigateSterlingRoom,
                            onOpenContraptionInspection = onOpenContraptionInspection,
                            onSelectGroceryAisle = onSelectGroceryAisle,
                            onMudroomFloodSequenceComplete = onMudroomFloodSequenceComplete,
                            onOpenWhistleStopExpress = onOpenWhistleStopExpress,
                            onStartNewExpressOrder = onStartNewExpressOrder,
                            onResetExpressRun = onResetExpressRun,
                            onCloseWhistleStopExpress = onCloseWhistleStopExpress,
                            onToggleExpressSpeed = onToggleExpressSpeed,
                            onToggleExpressPlate = onToggleExpressPlate,
                            onTapExpressCar = onTapExpressCar,
                            onDropExpressPlate = onDropExpressPlate,
                            onTravelToRoom = onTravelToRoom,
                            onToggleDialogueMinimized = onToggleDialogueMinimized,
                            onDismissOverlay = onDismissOverlay,
                            onAdvanceDialogueBeat = onAdvanceDialogueBeat,
                            onRunDialogueCta = onRunDialogueCta,
                            onQuickUseItem = onQuickUseItem,
                            onOpenHouseMiniGame = onOpenHouseMiniGame,
                            onRecordHouseMiniGameScore = onRecordHouseMiniGameScore
                        )
                    }
                }

                DominiLandscapeSideHud(
                    state = state,
                    onItemTapped = onItemTapped,
                    onSelectMudroomItem = onSelectMudroomItem,
                    onStartDrag = startDrag,
                    onDragMove = moveDrag,
                    onEndDrag = finishDrag,
                    onOpenMap = onOpenMap,
                    onCheckFluff = onCheckFluff,
                    onAdvanceNextRoom = onAdvanceNextRoom,
                    modifier = Modifier.width(236.dp)
                )
            }
        } else {
            var expandSceneInPortrait by remember { mutableStateOf(false) }

            Column(modifier = Modifier.fillMaxSize()) {
                DominiOrnateWoodHeader(
                    state = state,
                    compactLandscape = false,
                    onOpenWorld = onOpenWorld,
                    onOpenMap = onOpenMap,
                    onOpenJournal = onOpenJournal,
                    onOpenPassport = onOpenPassport,
                    onToggleOrientation = onToggleOrientation,
                    onToggleDebugHotspots = onToggleDebugHotspots
                )

                if (state.gameMode == GameMode.STORY) {
                    ChapterOneObjectiveBar(
                        ch1 = state.chapterOneState,
                        onOpenNotebook = onOpenLabNotebook,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Crossfade(
                        targetState = SceneCrossfadeKey(state.currentRoomId, state.isShowingBuildingExterior),
                        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                        label = "room_scene_crossfade_port",
                        modifier = Modifier.fillMaxSize()
                    ) { sceneKey ->
                        ZoomableDominiSceneViewport(
                            roomId = sceneKey.roomId,
                            isExteriorView = sceneKey.isExterior,
                            state = state,
                            isLandscape = false,
                            isPreFluffChapter = isPreFluffChapter,
                            activeDragMudroomItem = (activeDrag?.payload as? DragPayload.MudroomGear)?.itemId,
                            hoveredDropZone = hoveredDropZone,
                            onSceneContentBoundsChanged = { sceneContentBounds = it },
                            onHotspotTapped = onHotspotTapped,
                            onOpenWorld = onOpenWorld,
                            onEnterBuildingInterior = onEnterBuildingInterior,
                            onExitBuilding = onExitBuilding,
                            onSelectSmartHouseView = onSelectSmartHouseView,
                            onSelectKidsWingSubRoom = onSelectKidsWingSubRoom,
                            onNavigateSterlingRoom = onNavigateSterlingRoom,
                            onOpenContraptionInspection = onOpenContraptionInspection,
                            onSelectGroceryAisle = onSelectGroceryAisle,
                            onMudroomFloodSequenceComplete = onMudroomFloodSequenceComplete,
                            onOpenWhistleStopExpress = onOpenWhistleStopExpress,
                            onStartNewExpressOrder = onStartNewExpressOrder,
                            onResetExpressRun = onResetExpressRun,
                            onCloseWhistleStopExpress = onCloseWhistleStopExpress,
                            onToggleExpressSpeed = onToggleExpressSpeed,
                            onToggleExpressPlate = onToggleExpressPlate,
                            onTapExpressCar = onTapExpressCar,
                            onDropExpressPlate = onDropExpressPlate,
                            onTravelToRoom = onTravelToRoom,
                            onToggleDialogueMinimized = onToggleDialogueMinimized,
                            onDismissOverlay = onDismissOverlay,
                            onAdvanceDialogueBeat = onAdvanceDialogueBeat,
                            onRunDialogueCta = onRunDialogueCta,
                            onQuickUseItem = onQuickUseItem,
                            onOpenHouseMiniGame = onOpenHouseMiniGame,
                            onRecordHouseMiniGameScore = onRecordHouseMiniGameScore,
                            expandSceneInPortrait = expandSceneInPortrait,
                            onToggleExpandSceneInPortrait = { expandSceneInPortrait = !expandSceneInPortrait }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .background(
                            Brush.horizontalGradient(listOf(BrassDark, BrassLight, BrassMid, BrassLight, BrassDark))
                        )
                )

                val isInlineGameActive =
                    (state.activeOverlay as? ActiveOverlay.HouseMiniGameModal)?.gameType?.isInlineSceneGame == true
                if ((!expandSceneInPortrait || state.isCurrentRoomSolved) && !isInlineGameActive) {
                    DominiParchmentNarrativeFrame(
                        state = state,
                        onAdvanceNextRoom = onAdvanceNextRoom,
                        compactPortrait = true
                    )
                }

                DominiSlateBottomHud(
                    state = state,
                    onItemTapped = onItemTapped,
                    onSelectMudroomItem = onSelectMudroomItem,
                    onStartDrag = startDrag,
                    onDragMove = moveDrag,
                    onEndDrag = finishDrag,
                    onOpenMap = onOpenMap,
                    onCheckFluff = onCheckFluff
                )
            }
        }

        // Free-floating high-res painterly item cutout (no box!) smoothly tracking above fingertip
        activeDrag?.let { drag ->
            val ghostSize = 114.dp
            val ghostSizePx = with(density) { ghostSize.roundToPx() }
            val localX = (drag.rootPosition.x - cabinetRootTopLeft.x - ghostSizePx / 2f).roundToInt()
            val localY = (drag.rootPosition.y - cabinetRootTopLeft.y - dragLiftPx - ghostSizePx / 2f).roundToInt()
            val isSnappingOverTarget = hoveredDropZone != null

            Box(
                modifier = Modifier
                    .offset { IntOffset(localX, localY) }
                    .size(ghostSize)
                    .graphicsLayer {
                        rotationZ = if (isSnappingOverTarget) 0f else -5f
                        scaleX = if (isSnappingOverTarget) 1.12f else 1.04f
                        scaleY = if (isSnappingOverTarget) 1.12f else 1.04f
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val haloColor = if (isSnappingOverTarget) Color(0xFF69F0AE) else Color(0xFFFFD875)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                haloColor.copy(alpha = if (isSnappingOverTarget) 0.52f else 0.30f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.50f
                        ),
                        radius = size.minDimension * 0.50f,
                        center = center
                    )
                    // Soft floating drop shadow directly underneath the lifted garment/object
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.36f), Color.Transparent),
                            center = Offset(center.x, size.height * 0.88f),
                            radius = size.width * 0.36f
                        ),
                        topLeft = Offset(size.width * 0.16f, size.height * 0.78f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.68f, size.height * 0.18f)
                    )
                }

                when (val payload = drag.payload) {
                    is DragPayload.MudroomGear -> {
                        MudroomItemSpriteImage(
                            itemId = payload.itemId,
                            contentDescription = payload.itemId.displayName,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        )
                    }
                    is DragPayload.InventoryGear -> {
                        InventoryItemSpriteImage(
                            itemId = payload.itemId,
                            contentDescription = FaradayStoryData.items[payload.itemId]?.name,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp)
                        )
                    }
                }
            }
        }

        // Celebratory floating Passport Stamp / Badge unlock toast
        state.passportUnlockBanner?.let { banner ->
            Surface(
                onClick = {
                    onDismissPassportBanner()
                    onOpenPassport()
                },
                shape = RoundedCornerShape(16.dp),
                color = EvergreenPine.copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, BrassLight),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 84.dp, start = 16.dp, end = 16.dp)
                    .heightIn(min = 48.dp)
                    .testTag("passport_unlock_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$banner  •  View Passport",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ChampagneText
                    )
                }
            }
        }

        // Story & Puzzle Modals (DialogueSequenceModal, MessageCard, and FluffHintModal are rendered
        // non-blockingly inside ZoomableDominiSceneViewport via FloatingDialogueOverlay!)
        when (val overlay = state.activeOverlay) {
            ActiveOverlay.None,
            is ActiveOverlay.MessageCard,
            is ActiveOverlay.FluffHintModal,
            is ActiveOverlay.DialogueSequenceModal -> Unit

            is ActiveOverlay.StoryChoiceModal -> StoryChoiceDialog(
                event = overlay.event,
                onSelectOption = onSelectChoice,
                onDismiss = onDismissOverlay
            )

            is ActiveOverlay.PuzzleModal -> PuzzleDialogHost(
                puzzleType = overlay.puzzleType,
                state = state,
                onDismiss = onDismissOverlay,
                onTapSmartHouseControl = onTapSmartHouseControl,
                onResetSmartHouse = onResetSmartHouse,
                onCycleOvenDial = onCycleOvenDial,
                onSubmitOvenDial = onSubmitOvenDial,
                onTapTrainBell = onTapTrainBell,
                onResetTrainChimes = onResetTrainChimes,
                onFlipBedrockSwitch = onFlipBedrockSwitch,
                onResetBedrock = onResetBedrock,
                onRotateRing = onRotateRing,
                onResetRings = onResetRings
            )

            is ActiveOverlay.HouseMiniGameModal -> {
                if (!overlay.gameType.isInlineSceneGame) {
                    HouseMiniGameDialogHost(
                        gameType = overlay.gameType,
                        bestScore = state.houseMiniGameBestScores[overlay.gameType] ?: 0,
                        onRecordScore = onRecordHouseMiniGameScore,
                        onDismiss = onDismissOverlay
                    )
                }
            }

            ActiveOverlay.PassportModal -> ExplorerPassportDialog(
                unlockedStamps = state.unlockedPassportStamps,
                unlockedBadges = state.unlockedPassportBadges,
                houseBestScores = state.houseMiniGameBestScores,
                expressHighScore = state.whistleStopExpress.highScore,
                onLaunchMiniGame = onOpenHouseMiniGame,
                onLaunchExpress = onQuickPlayExpressFromPassport,
                onDismiss = onDismissOverlay
            )

            is ActiveOverlay.ItemInspectModal -> ItemInspectDialog(
                item = overlay.item,
                onDismiss = onDismissOverlay
            )

            ActiveOverlay.GravyTrainKidsModal -> GravyTrainKidsFoodDialog(
                mealState = state.gravyTrainMealState,
                onSelectDish = onSelectGravyTrainKidsDish,
                onSwitchToFinnEnds = onOpenGravyTrainFinnModal,
                onDismiss = onDismissOverlay
            )

            ActiveOverlay.GravyTrainFinnModal -> GravyTrainFinnFoodDialog(
                mealState = state.gravyTrainMealState,
                onSelectDish = onSelectGravyTrainFinnDish,
                onSwitchToKidsTrain = onOpenGravyTrainKidsModal,
                onDismiss = onDismissOverlay
            )

            ActiveOverlay.ContraptionInspectionModal -> ContraptionInspectionDialog(
                state = state,
                onSetQuarkCharged = onSetQuarkCharged,
                onSetGateOpen = onSetGateOpen,
                onDismiss = onDismissOverlay
            )

            ActiveOverlay.JournalModal -> StoryJournalDialog(
                state = state,
                onOpenLabNotebook = onOpenLabNotebook,
                onReopenDialogue = onReopenDialogue,
                onDismiss = onDismissOverlay
            )

            ActiveOverlay.MapModal -> VillageMapDialog(
                state = state,
                onOpenWorld = onOpenWorld,
                onResumeStory = onResumeStory,
                onTravelToRoom = onTravelToRoom,
                onDismiss = onDismissOverlay
            )

            ActiveOverlay.LabNotebookModal -> ChaoticLabNotebookDialog(
                selectedPage = state.chapterOneState.notebookPage,
                onSelectPage = onSelectLabNotebookPage,
                onOpenOrganizedJournal = onOpenJournal,
                onDismiss = onDismissOverlay
            )

            ActiveOverlay.EndlessPantryModal -> EndlessPantryDialog(
                state = state,
                onPantryAction = onPantryAction,
                onDismiss = onDismissOverlay
            )

            ActiveOverlay.ChapterOneCompleteModal -> ChapterOneCompleteDialog(
                ch1 = state.chapterOneState,
                onOpenTownMap = {
                    onDismissOverlay()
                    onOpenWorld()
                },
                onDismiss = onDismissOverlay
            )
        }
    }
}

@Composable
private fun ZoomableDominiSceneViewport(
    roomId: RoomId,
    isExteriorView: Boolean,
    state: GameUiState,
    isLandscape: Boolean,
    isPreFluffChapter: Boolean,
    activeDragMudroomItem: MudroomItemId?,
    hoveredDropZone: MudroomDropZone?,
    onSceneContentBoundsChanged: (Rect) -> Unit,
    onHotspotTapped: (Hotspot) -> Unit,
    onOpenWorld: () -> Unit,
    onEnterBuildingInterior: () -> Unit,
    onExitBuilding: () -> Unit,
    onSelectSmartHouseView: (SmartHouseView) -> Unit,
    onSelectKidsWingSubRoom: (KidsWingSubRoom) -> Unit,
    onNavigateSterlingRoom: (RoomId, SmartHouseView?, KidsWingSubRoom?) -> Unit,
    onOpenContraptionInspection: () -> Unit,
    onSelectGroceryAisle: (GeneralGroceryAisle) -> Unit,
    onMudroomFloodSequenceComplete: () -> Unit,
    onOpenWhistleStopExpress: () -> Unit,
    onStartNewExpressOrder: () -> Unit,
    onResetExpressRun: () -> Unit,
    onCloseWhistleStopExpress: () -> Unit,
    onToggleExpressSpeed: () -> Unit,
    onToggleExpressPlate: () -> Unit,
    onTapExpressCar: (String, Float, Float) -> Unit,
    onDropExpressPlate: (String) -> Unit,
    onTravelToRoom: (RoomId) -> Unit,
    onToggleDialogueMinimized: () -> Unit,
    onDismissOverlay: () -> Unit,
    onAdvanceDialogueBeat: () -> Unit,
    onRunDialogueCta: (String) -> Unit,
    onQuickUseItem: (ItemId, String) -> Unit,
    onOpenHouseMiniGame: (HouseMiniGameType) -> Unit = {},
    onRecordHouseMiniGameScore: (HouseMiniGameType, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    expandSceneInPortrait: Boolean = false,
    onToggleExpandSceneInPortrait: (() -> Unit)? = null
) {
    val room = FaradayStoryData.roomFor(roomId)
    val exterior = if (isExteriorView) room.exteriorView else null
    val activeInlineGameType = (state.activeOverlay as? ActiveOverlay.HouseMiniGameModal)
        ?.gameType
        ?.takeIf { it.isInlineSceneGame && !isExteriorView && it.roomId == roomId }
    var pendingInlineFocus by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    val inlineController = rememberInlineSceneMiniGameController(
        gameType = activeInlineGameType,
        bestScore = activeInlineGameType?.let { state.houseMiniGameBestScores[it] ?: 0 } ?: 0,
        onScoreCommit = onRecordHouseMiniGameScore,
        onFocusPoint = { nx, ny -> pendingInlineFocus = nx to ny }
    )
    val activeImageSize = SceneGeometry.activeImageSize(
        roomId = roomId,
        viewingBuildingExterior = isExteriorView,
        smartHouseView = state.smartHouseState.activeView,
        kidsWingSubRoom = state.kidsWingSubRoom
    )
    val activeAspectRatio = inlineController?.activeAspectRatioOverride() ?: activeImageSize.aspectRatio
    val activeHotspots = if (exterior != null) {
        exterior.hotspots
    } else if (state.gameMode == GameMode.STORY) {
        ChapterOneData.storyModeHotspots(
            roomId = roomId,
            smartHouseView = state.smartHouseState.activeView,
            ch1 = state.chapterOneState
        ) ?: room.hotspots
    } else {
        room.hotspots.filter { h ->
            (h.smartHouseView == null || h.smartHouseView == state.smartHouseState.activeView) &&
                (h.kidsWingSubRoom == null || h.kidsWingSubRoom == state.kidsWingSubRoom)
        }
    }
    val auditIssues = remember(activeHotspots, state.debugHotspots) {
        if (state.debugHotspots) SceneGeometry.auditHotspots(activeHotspots) else emptyList()
    }
    val flaggedIds = remember(auditIssues) {
        auditIssues.flatMap { listOfNotNull(it.hotspotId, it.otherHotspotId) }.toSet()
    }
    val activeTitle = exterior?.title ?: room.title
    val canExitBuilding = (!isExteriorView && room.exteriorView != null) ||
        roomId in setOf(
            RoomId.PORCH,
            RoomId.MUDROOM,
            RoomId.SMART_HOUSE,
            RoomId.KIDS_WING,
            RoomId.MASTER_SUITE,
            RoomId.SECRET_LAB
        )

    val shimmerTransition = rememberInfiniteTransition(label = "domini_shimmer")
    val shimmerPhaseState = shimmerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_phase"
    )
    val hintPulseState = shimmerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hint_pulse"
    )

    val minScale = 0.78f
    val fitScale = 1.0f
    val wideScale = 0.84f
    val defaultScale = fitScale
    var zoomScale by remember(roomId, isExteriorView, isLandscape) { mutableFloatStateOf(defaultScale) }
    var panOffset by remember(roomId, isExteriorView, isLandscape) { mutableStateOf(Offset.Zero) }
    var viewportSizePx by remember { mutableStateOf(Pair(1f, 1f)) }
    var fitSizePx by remember { mutableStateOf(Pair(1f, 1f)) }

    val (lastViewportW, lastViewportH) = viewportSizePx
    val (lastFitW, lastFitH) = fitSizePx
    val fillScale = max(lastViewportW / lastFitW.coerceAtLeast(1f), lastViewportH / lastFitH.coerceAtLeast(1f))
    val maxScale = max(fillScale * 2.2f, 3.2f)

    fun clampPanFor(rawPan: Offset, scale: Float, vw: Float, vh: Float, fw: Float, fh: Float): Offset {
        val contentW = fw * scale
        val contentH = fh * scale
        val maxPanX = max(0f, (contentW - vw) / 2f)
        val maxPanY = max(0f, (contentH - vh) / 2f)
        return Offset(
            x = rawPan.x.coerceIn(-maxPanX, maxPanX),
            y = rawPan.y.coerceIn(-maxPanY, maxPanY)
        )
    }

    val isExpressActive = roomId == RoomId.GRAVY_TRAIN && !isExteriorView && state.whistleStopExpress.isActive

    // Edge-panning targets for multi-image areas (or Pantry Carousel bays during inline Pantry Search)
    val edgePanPair: Pair<SceneEdgePanTarget?, SceneEdgePanTarget?> = if (inlineController != null) {
        if (inlineController.gameType == HouseMiniGameType.PANTRY_DASH && !inlineController.isComplete) {
            SceneEdgePanTarget("Prev Bay") { inlineController.spinPantryBay(-1) } to
                SceneEdgePanTarget("Next Bay") { inlineController.spinPantryBay(1) }
        } else {
            null to null
        }
    } else if (exterior == null && !isExpressActive) {
        when (roomId) {
            RoomId.SMART_HOUSE -> {
                val ch1 = state.chapterOneState
                val isStory = state.gameMode == GameMode.STORY
                when (state.smartHouseState.activeView) {
                    SmartHouseView.KITCHEN_PANTRY -> {
                        val rightTarget = if (isStory && !ch1.isStageUnlocked(ChapterOneStage.DINING_ROOM)) {
                            SceneEdgePanTarget("Living Room") { onSelectSmartHouseView(SmartHouseView.LIVING_HEARTH) }
                        } else {
                            SceneEdgePanTarget("Great Room") { onSelectSmartHouseView(SmartHouseView.GREAT_ROOM) }
                        }
                        null to rightTarget
                    }
                    SmartHouseView.GREAT_ROOM -> {
                        val leftTarget = SceneEdgePanTarget("Kitchen") { onSelectSmartHouseView(SmartHouseView.KITCHEN_PANTRY) }
                        val rightTarget = SceneEdgePanTarget("Living Room") { onSelectSmartHouseView(SmartHouseView.LIVING_HEARTH) }
                        leftTarget to rightTarget
                    }
                    SmartHouseView.LIVING_HEARTH -> {
                        val leftTarget = when {
                            !isStory -> SceneEdgePanTarget("Great Room") { onSelectSmartHouseView(SmartHouseView.GREAT_ROOM) }
                            ch1.isStageUnlocked(ChapterOneStage.DINING_ROOM) ->
                                SceneEdgePanTarget("Dining Room") { onSelectSmartHouseView(SmartHouseView.GREAT_ROOM) }
                            ch1.isStageUnlocked(ChapterOneStage.KITCHEN) ->
                                SceneEdgePanTarget("Kitchen") { onSelectSmartHouseView(SmartHouseView.KITCHEN_PANTRY) }
                            else -> null
                        }
                        val rightTarget = if (!isStory || ch1.isStageUnlocked(ChapterOneStage.UPSTAIRS_HALLWAY)) {
                            SceneEdgePanTarget("Upstairs") { onSelectSmartHouseView(SmartHouseView.UPSTAIRS_HALLWAY) }
                        } else {
                            null
                        }
                        leftTarget to rightTarget
                    }
                    SmartHouseView.UPSTAIRS_HALLWAY -> {
                        SceneEdgePanTarget("Living Room") { onSelectSmartHouseView(SmartHouseView.LIVING_HEARTH) } to null
                    }
                }
            }
            RoomId.KIDS_WING -> when (state.kidsWingSubRoom) {
                KidsWingSubRoom.AURORA_LAB -> null to SceneEdgePanTarget("Ocean Bath") {
                    onSelectKidsWingSubRoom(KidsWingSubRoom.OCEAN_BATHROOM)
                }
                KidsWingSubRoom.OCEAN_BATHROOM -> SceneEdgePanTarget("Aurora Lab") {
                    onSelectKidsWingSubRoom(KidsWingSubRoom.AURORA_LAB)
                } to SceneEdgePanTarget("Starry Nest") {
                    onSelectKidsWingSubRoom(KidsWingSubRoom.STARRY_NEST)
                }
                KidsWingSubRoom.STARRY_NEST -> SceneEdgePanTarget("Ocean Bath") {
                    onSelectKidsWingSubRoom(KidsWingSubRoom.OCEAN_BATHROOM)
                } to null
            }
            else -> null to null
        }
    } else {
        null to null
    }
    val leftEdgePan = edgePanPair.first
    val rightEdgePan = edgePanPair.second

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black)
                .clipToBounds()
        ) {
        val viewportW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val viewportH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val imageRatio = activeAspectRatio

        val (fitW, fitH) = SceneGeometry.computeBaseSceneSize(
            viewportWidth = viewportW,
            viewportHeight = viewportH,
            imageAspectRatio = imageRatio,
            fillViewport = false
        )

        LaunchedEffect(viewportW, viewportH, fitW, fitH) {
            viewportSizePx = Pair(viewportW, viewportH)
            fitSizePx = Pair(fitW, fitH)
        }

        val localFillScale = max(viewportW / fitW.coerceAtLeast(1f), viewportH / fitH.coerceAtLeast(1f))
        val localMaxScale = max(localFillScale * 2.2f, 3.2f)

        fun clampPan(rawPan: Offset, scale: Float): Offset =
            clampPanFor(rawPan, scale, viewportW, viewportH, fitW, fitH)

        fun focusOnNormalizedPoint(normX: Float, normY: Float, targetScale: Float = zoomScale) {
            val contentW = fitW * targetScale
            val contentH = fitH * targetScale
            val desiredX = (0.5f - normX) * contentW
            val desiredY = (0.5f - normY) * contentH
            panOffset = clampPan(Offset(desiredX, desiredY), targetScale)
        }

        LaunchedEffect(roomId, isExteriorView, isLandscape) {
            zoomScale = defaultScale
            val initialFocusX = if (exterior != null) {
                0.50f
            } else when (roomId) {
                RoomId.EXTERIOR -> 0.48f
                RoomId.PORCH -> 0.54f
                RoomId.MUDROOM -> if (state.mudroomState.systemActivated) 0.86f else 0.56f
                else -> 0.50f
            }
            focusOnNormalizedPoint(initialFocusX, 0.50f, defaultScale)
        }

        LaunchedEffect(state.smartHouseState.activeView, state.kidsWingSubRoom, imageRatio) {
            val clampedScale = zoomScale.coerceIn(minScale, localMaxScale)
            zoomScale = clampedScale
            panOffset = clampPan(Offset.Zero, clampedScale)
        }

        LaunchedEffect(state.hintTargetHotspotId) {
            val targetId = state.hintTargetHotspotId ?: return@LaunchedEffect
            val target = activeHotspots.firstOrNull { it.id == targetId } ?: return@LaunchedEffect
            focusOnNormalizedPoint(target.normX, target.normY, zoomScale)
        }

        LaunchedEffect(roomId, state.mudroomState.systemActivated) {
            if (roomId == RoomId.MUDROOM && state.mudroomState.systemActivated) {
                focusOnNormalizedPoint(0.86f, 0.52f, zoomScale)
            }
        }

        LaunchedEffect(pendingInlineFocus) {
            val pt = pendingInlineFocus ?: return@LaunchedEffect
            focusOnNormalizedPoint(pt.first, pt.second, zoomScale)
            pendingInlineFocus = null
        }

        val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
            val nextScale = (zoomScale * zoomChange).coerceIn(minScale, localMaxScale)
            val nextPan = clampPan(panOffset + panChange, nextScale)
            zoomScale = nextScale
            panOffset = nextPan
        }

        val contentW = (fitW * zoomScale).roundToInt().coerceAtLeast(1)
        val contentH = (fitH * zoomScale).roundToInt().coerceAtLeast(1)
        val clampedPan = clampPan(panOffset, zoomScale)
        val minTouchPx = with(LocalDensity.current) { 48.dp.roundToPx() }
        val edgeMarginPx = with(LocalDensity.current) { 2.dp.roundToPx() }
        val expressPhase = if (isExpressActive) {
            rememberExpressTrackPhase(
                speed = state.whistleStopExpress.speed,
                speedMultiplier = state.whistleStopExpress.speedMultiplier
            )
        } else {
            0f
        }
        var isDraggingExpressPlate by remember(isExpressActive) { mutableStateOf(false) }
        var expressSceneBounds by remember { mutableStateOf<Rect?>(null) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .transformable(state = transformableState),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(clampedPan.x.roundToInt(), clampedPan.y.roundToInt()) }
                    .layout { measurable, _ ->
                        val placeable = measurable.measure(Constraints.fixed(contentW, contentH))
                        layout(placeable.width, placeable.height) {
                            placeable.placeRelative(0, 0)
                        }
                    }
                    .onGloballyPositioned { coords ->
                        val bounds = coords.boundsInRoot()
                        expressSceneBounds = bounds
                        onSceneContentBoundsChanged(bounds)
                    }
            ) {
                val inlineImageOverride = inlineController?.activeImageResOverride()
                if (inlineImageOverride != null) {
                    Image(
                        painter = painterResource(id = inlineImageOverride),
                        contentDescription = "Inside Sterling Rotating Pantry",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (exterior != null) {
                    Image(
                        painter = painterResource(id = exterior.imageRes),
                        contentDescription = stringResource(R.string.cd_room_scene, activeTitle),
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    when (room.id) {
                        RoomId.MUDROOM -> MudroomSceneCanvas(
                            mudroomState = state.mudroomState,
                            activeDragItem = activeDragMudroomItem,
                            hoveredDropZone = hoveredDropZone,
                            modifier = Modifier.fillMaxSize()
                        )

                        RoomId.SMART_HOUSE -> SmartHouseSceneCanvas(
                            smartHouseState = state.smartHouseState,
                            brassKeyFound = ItemId.BRASS_OVERRIDE_KEY in state.inventory ||
                                ItemId.BRASS_OVERRIDE_KEY in state.usedItems,
                            modifier = Modifier.fillMaxSize()
                        )

                        RoomId.KIDS_WING -> KidsWingSceneCanvas(
                            subRoom = state.kidsWingSubRoom,
                            auroraOn = state.kidsWingAuroraOn,
                            bubblesActive = state.kidsWingBubblesActive,
                            modifier = Modifier.fillMaxSize()
                        )

                        RoomId.CLOCKWORK_MERCANTILE -> ClockworkMercantileSceneCanvas(
                            selectedAisle = state.mercantileSelectedAisle,
                            modifier = Modifier.fillMaxSize()
                        )

                        else -> Image(
                            painter = painterResource(id = room.imageRes),
                            contentDescription = stringResource(R.string.cd_room_scene, activeTitle),
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Unified percentage-scaled SceneEffectsOverlay (runs only the active scene's animation loop)
                if (inlineImageOverride == null) {
                    SceneEffectsOverlay(
                        roomId = room.id,
                        isExteriorView = isExteriorView,
                        state = state,
                        onMudroomFloodSequenceComplete = onMudroomFloodSequenceComplete,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Chapter 1 Story Mode animated contraption props (Stealth TV, Star Projector, Faucet, Dining Button/Table, Ceiling Ladder)
                if (state.gameMode == GameMode.STORY && !isExteriorView && inlineController == null) {
                    ChapterOneScenePropsOverlay(
                        roomId = room.id,
                        smartHouseView = state.smartHouseState.activeView,
                        ch1 = state.chapterOneState,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Interactive Whistle-Stop Express train tracks overlay when active
                if (isExpressActive) {
                    WhistleStopExpressTracksLayer(
                        expressState = state.whistleStopExpress,
                        contentW = contentW,
                        contentH = contentH,
                        globalPhase = expressPhase,
                        isDraggingPlate = isDraggingExpressPlate,
                        onTapCar = onTapExpressCar,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Interactive inline scene mini-game targets anchored directly inside the zoomed artwork!
                if (inlineController != null) {
                    InlineSceneZoomedTargetLayer(
                        controller = inlineController,
                        contentW = contentW,
                        contentH = contentH,
                        minTouchPx = minTouchPx,
                        hintPulse = hintPulseState.value,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Render active image-anchored hotspots (hidden while Whistle-Stop Express or inline scene game is active)
                if (!isExpressActive && inlineController == null) activeHotspots.forEachIndexed { index, hotspot ->
                    if (hotspot.kind is HotspotKind.MudroomPickup) {
                        val pickedUp = hotspot.kind.itemId in state.mudroomState.collectedItems ||
                            hotspot.kind.itemId in state.mudroomState.placedItems
                        if (pickedUp && !state.debugHotspots) return@forEachIndexed
                    }

                    val isCompleted = isHotspotDone(hotspot, state)
                    val isHinted = state.hintTargetHotspotId == hotspot.id
                    val showSparkle = shouldShowSparkle(hotspot, isCompleted, state)
                    val tapDesc = stringResource(R.string.cd_hotspot, hotspot.label)
                    val interactionSource = remember(hotspot.id) { MutableInteractionSource() }
                    val isHovered by interactionSource.collectIsHoveredAsState()
                    val isPressed by interactionSource.collectIsPressedAsState()

                    val density = LocalDensity.current
                    val boxW = (hotspot.normWidth * contentW).roundToInt().coerceAtLeast(minTouchPx)
                    val boxH = (hotspot.normHeight * contentH).roundToInt().coerceAtLeast(minTouchPx)
                    val desiredX = (hotspot.normX * contentW - boxW / 2f).roundToInt()
                    val desiredY = (hotspot.normY * contentH - boxH / 2f).roundToInt()
                    val clampedX = desiredX.coerceIn(0, (contentW - boxW).coerceAtLeast(0))
                    val clampedY = desiredY.coerceIn(0, (contentH - boxH).coerceAtLeast(0))
                    val boxWDp = with(density) { boxW.toDp() }
                    val boxHDp = with(density) { boxH.toDp() }

                    val hotspotZ = when (hotspot.kind) {
                        is HotspotKind.MudroomPickup -> 4f
                        is HotspotKind.MudroomDropTarget -> if (state.mudroomState.selectedItem != null) 2.5f else 1f
                        is HotspotKind.FindItem, is HotspotKind.RescueFluff -> 3f
                        else -> 2f
                    }

                    Box(
                        modifier = Modifier
                            .zIndex(hotspotZ)
                            .offset { IntOffset(clampedX, clampedY) }
                            .size(boxWDp, boxHDp)
                            .hoverable(interactionSource = interactionSource)
                            .semantics { contentDescription = tapDesc }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Button
                            ) { onHotspotTapped(hotspot) }
                            .testTag("hotspot_${hotspot.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.debugHotspots) {
                            val hasIssue = hotspot.id in flaggedIds
                            val borderColor = if (hasIssue) Color(0xFFFF1744) else Color(0xFF00E5FF)
                            val fillColor = if (hasIssue) Color(0xFFFF1744).copy(alpha = 0.28f) else Color(0xFF00E5FF).copy(alpha = 0.20f)
                            val cxPct = (hotspot.normX * 100).roundToInt()
                            val cyPct = (hotspot.normY * 100).roundToInt()
                            val wPct = (hotspot.normWidth * 100).roundToInt()
                            val hPct = (hotspot.normHeight * 100).roundToInt()
                            val kindTag = hotspot.kind::class.simpleName ?: "Action"
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(fillColor, RoundedCornerShape(6.dp))
                                    .border(2.dp, borderColor, RoundedCornerShape(6.dp))
                                    .padding(2.dp),
                                contentAlignment = Alignment.TopStart
                            ) {
                                Text(
                                    text = "${hotspot.label}\nid:${hotspot.id} [$kindTag]\nc:$cxPct%,$cyPct% ${wPct}x${hPct}%",
                                    fontSize = 7.5.sp,
                                    lineHeight = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier
                                        .background(Color.Black.copy(alpha = 0.78f), RoundedCornerShape(3.dp))
                                        .padding(horizontal = 3.dp, vertical = 1.dp)
                                )
                            }
                        } else {
                            // Subtle hover (desktop) / press (mobile) feedback hugging the object's exact bounds
                            if (isHovered || isPressed) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            FestivePalette.WarmLanternGlow.copy(alpha = if (isPressed) 0.22f else 0.12f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .border(
                                            width = if (isPressed) 2.dp else 1.5.dp,
                                            color = FestivePalette.WarmLanternGlow.copy(alpha = if (isPressed) 0.92f else 0.72f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                )
                            }

                            if (isHinted) {
                                // Luminous hint frame directly matching the interactive object's bounds
                                val pulseAlpha = 0.55f + hintPulseState.value * 0.42f
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            FestivePalette.WarmLanternGlow.copy(alpha = 0.14f + hintPulseState.value * 0.14f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            width = (2.5f + hintPulseState.value * 1.5f).dp,
                                            color = FestivePalette.WarmLanternGlow.copy(alpha = pulseAlpha),
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    DominiHintBeaconCanvas(
                                        pulseState = hintPulseState,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                            } else if (showSparkle) {
                                DominiSubtleGlintCanvas(
                                    phaseState = shimmerPhaseState,
                                    phaseOffset = index * 0.21f,
                                    isSapphire = hotspot.kind is HotspotKind.RescueFluff,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }

                // Direct Aisle Control cash register hitboxes for Clockwork Mercantile interior
                if (room.id == RoomId.CLOCKWORK_MERCANTILE && !isExteriorView) {
                    ClockworkMercantileRegisterOverlay(
                        selectedAisle = state.mercantileSelectedAisle,
                        onSelectAisle = onSelectGroceryAisle,
                        debugHotspots = state.debugHotspots,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Subtle StyleConfig atmospheric Quark energy & palette edge tint
        val activePalette = remember(roomId, state.smartHouseState.activeView, state.kidsWingSubRoom) {
            StyleConfig.paletteFor(roomId, state.smartHouseState.activeView, state.kidsWingSubRoom)
        }
        if (!isExteriorView) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = if (state.isQuarkCharged) {
                                listOf(
                                    Color.Transparent,
                                    activePalette.primaryGlow.copy(alpha = 0.08f)
                                )
                            } else {
                                listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.24f)
                                )
                            }
                        )
                    )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.30f), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.32f))))
        )

        // Top-left warm-styled '← Back to Map' and optional 'Exit Building' navigation buttons (hidden during inline scene game)
        if (inlineController == null) Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = WoodDark.copy(alpha = 0.92f),
                border = BorderStroke(1.3.dp, BrassLight),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenWorld)
                    .testTag("scene_back_to_map_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Faraday Falls Map",
                        tint = BrassLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Back to Map",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = ChampagneText,
                        maxLines = 1
                    )
                }
            }

            if (canExitBuilding) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SlateMid.copy(alpha = 0.92f),
                    border = BorderStroke(1.2.dp, BrassMid),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onExitBuilding)
                        .testTag("scene_exit_building_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = "Exit Building to Exterior",
                            tint = FestivePalette.WarmLanternGlow,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Exit Building",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = ChampagneText,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Top-right close-up Contraption Inspector pill styled by active StyleConfig palette
        if (exterior == null && !isExpressActive && inlineController == null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = WoodDark.copy(alpha = 0.90f),
                border = BorderStroke(1.3.dp, activePalette.frameAccent),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenContraptionInspection)
                    .testTag("scene_inspect_contraption_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Inspect Room Contraption",
                        tint = activePalette.frameAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Inspect",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = ChampagneText,
                        maxLines = 1
                    )
                }
            }
        }

        // Welcoming storefront front-door callout pill when viewing a building's exterior
        val showSterlingInteriorNav = exterior == null && (
            roomId in setOf(
                RoomId.SMART_HOUSE,
                RoomId.KIDS_WING,
                RoomId.MASTER_SUITE,
                RoomId.SLEDDING_HILL,
                RoomId.SECRET_LAB
            ) || (roomId == RoomId.MUDROOM && (state.mudroomState.systemActivated || state.worldMapState.hasVisitedWorld))
        )

        if (inlineController != null) {
            InlineSceneTopHudOverlay(
                controller = inlineController,
                onExit = onDismissOverlay,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp, start = 8.dp, end = 8.dp)
            )
        } else if (exterior != null) {
            // Exterior front-door button is rendered cleanly inside the black bottom dock below the image!
        } else if (showSterlingInteriorNav) {
            SterlingHouseInteriorNavRow(
                roomId = roomId,
                state = state,
                onSelectSmartHouseView = onSelectSmartHouseView,
                onSelectKidsWingSubRoom = onSelectKidsWingSubRoom,
                onNavigateSterlingRoom = onNavigateSterlingRoom,
                onTravelToRoom = onTravelToRoom,
                onOpenHouseMiniGame = onOpenHouseMiniGame,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 56.dp, start = 8.dp, end = 8.dp)
            )
        } else if (roomId == RoomId.CLOCKWORK_MERCANTILE) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 56.dp, start = 8.dp, end = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GeneralGroceryAisle.entries.forEach { aisle ->
                    SterlingNavPill(
                        label = aisle.label,
                        selected = state.mercantileSelectedAisle == aisle,
                        onClick = { onSelectGroceryAisle(aisle) },
                        testTag = "grocery_aisle_btn_${aisle.name.lowercase()}"
                    )
                }
            }
        } else if (roomId == RoomId.GRAVY_TRAIN && !isExpressActive) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EvergreenPine.copy(alpha = 0.94f),
                border = BorderStroke(1.3.dp, BrassLight),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 56.dp, start = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenWhistleStopExpress)
                    .testTag("whistle_stop_express_launch_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalDining,
                        contentDescription = "Play Whistle-Stop Express",
                        tint = BrassLight,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (state.whistleStopExpress.rewardClaimed) {
                            "Whistle-Stop Express ✓"
                        } else {
                            "Whistle-Stop Express"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        color = ChampagneText,
                        maxLines = 1
                    )
                }
            }
        } else {
            val townMiniGame = when (roomId) {
                RoomId.APOTHECARY -> HouseMiniGameType.APOTHECARY_BREW
                RoomId.RISING_SPOON -> HouseMiniGameType.QUANTUM_BAKERY
                RoomId.FARADAY_ACADEMY -> HouseMiniGameType.MOON_LAB_CONTRAPTIONS
                else -> null
            }
            if (townMiniGame != null) {
                Surface(
                    onClick = { onOpenHouseMiniGame(townMiniGame) },
                    shape = RoundedCornerShape(14.dp),
                    color = BrassMid,
                    border = BorderStroke(1.3.dp, BrassLight),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 56.dp, start = 8.dp)
                        .heightIn(min = 48.dp)
                        .testTag("room_play_minigame_${townMiniGame.name.lowercase()}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "★ ${townMiniGame.shortCta}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            ),
                            color = Color(0xFF1A120B),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Edge-click panning tabs for multi-image areas (Sterling Smart House & Upstairs Kids' Wing)
        leftEdgePan?.let { target ->
            EdgePanTabButton(
                label = target.label,
                isLeft = true,
                onClick = target.onPan,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 4.dp)
                    .testTag("scene_edge_pan_left")
            )
        }
        rightEdgePan?.let { target ->
            EdgePanTabButton(
                label = target.label,
                isLeft = false,
                onClick = target.onPan,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 4.dp)
                    .testTag("scene_edge_pan_right")
            )
        }

        if (isExpressActive) {
            WhistleStopExpressHudOverlay(
                expressState = state.whistleStopExpress,
                quarkEnergy = state.quarkEnergy,
                sceneBoundsInRoot = expressSceneBounds,
                globalPhase = expressPhase,
                onToggleSpeed = onToggleExpressSpeed,
                onTogglePlateSelection = onToggleExpressPlate,
                onDropPlateOnFlatcar = onDropExpressPlate,
                onDraggingPlateChanged = { isDraggingExpressPlate = it },
                onStartNewOrder = onStartNewExpressOrder,
                onResetRun = onResetExpressRun,
                onClose = onCloseWhistleStopExpress,
                modifier = Modifier.fillMaxSize()
            )
        }
        }

        // Dedicated solid black bottom dock strictly BELOW the picture stage so bottom dialogue & commands NEVER overlay artwork!
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .testTag("scene_black_bottom_dock"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BrassDark.copy(alpha = 0.65f))
            )

            // Inline scene mini-game bottom dock controls (above the Zoom Out/Fit/In controls!)
            if (inlineController != null) {
                InlineSceneBottomDockPanel(
                    controller = inlineController,
                    onExit = onDismissOverlay
                )
            } else {
                // Active dialogue card / minimized pill docked cleanly in the black box beneath the illustration
                FloatingDialogueOverlay(
                    overlay = state.activeOverlay,
                    dockZone = DialogueDockZone.BOTTOM,
                    minimized = state.dialogueMinimized,
                    isPreFluffChapter = isPreFluffChapter,
                    onToggleMinimized = onToggleDialogueMinimized,
                    onDismiss = onDismissOverlay,
                    onAdvanceBeat = onAdvanceDialogueBeat,
                    onRunCta = onRunDialogueCta,
                    onQuickUseItem = onQuickUseItem,
                    onLaunchHouseMiniGame = onOpenHouseMiniGame,
                    dockedInBottomConsole = true
                )
            }

            // Developer Debug Inspector Bar (hidden by default; shown only when debugHotspots is toggled ON)
            if (state.debugHotspots) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0B1220),
                    border = BorderStroke(
                        1.2.dp,
                        if (auditIssues.isEmpty()) Color(0xFF00E5FF) else Color(0xFFFF1744)
                    ),
                    modifier = Modifier
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("debug_hotspot_inspector_bar")
                ) {
                    Text(
                        text = "DEBUG • ${activeImageSize.widthPx}×${activeImageSize.heightPx} • Zoom ${(zoomScale * 100).roundToInt()}% • ${activeHotspots.size} spots • ${auditIssues.size} issues",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (auditIssues.isEmpty()) Color(0xFF7DD3FC) else Color(0xFFFF8A80),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Bottom command bar inside the dedicated black box (Enter Front Door, Big View, and Zoom Out/Fit/In)
            if (!isExpressActive) {
                val isAtFit = abs(zoomScale - fitScale) <= 0.05f
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (exterior != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EvergreenPine.copy(alpha = 0.96f),
                            border = BorderStroke(1.4.dp, BrassLight),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onEnterBuildingInterior)
                                .testTag("exterior_enter_door_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "Enter Front Door",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ChampagneText
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Step inside ${room.title}",
                                    tint = BrassLight,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    } else if (onToggleExpandSceneInPortrait != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WoodDark.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, BrassMid.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onToggleExpandSceneInPortrait)
                                .testTag("portrait_expand_scene_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (expandSceneInPortrait) {
                                        Icons.Rounded.FullscreenExit
                                    } else {
                                        Icons.Rounded.Fullscreen
                                    },
                                    contentDescription = if (expandSceneInPortrait) "Show Story Bar" else "Expand Scene",
                                    tint = BrassLight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (expandSceneInPortrait) "Story" else "Big View",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = ChampagneText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF14110E),
                        border = BorderStroke(1.2.dp, BrassMid.copy(alpha = 0.85f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        val next = (zoomScale / 1.2f).coerceIn(minScale, maxScale)
                                        zoomScale = next
                                        panOffset = clampPanFor(panOffset, next, lastViewportW, lastViewportH, lastFitW, lastFitH)
                                    }
                                    .testTag("scene_zoom_out_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Zoom out",
                                    tint = ChampagneText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        val target = if (isAtFit) wideScale else fitScale
                                        zoomScale = target
                                        panOffset = clampPanFor(Offset.Zero, target, lastViewportW, lastViewportH, lastFitW, lastFitH)
                                    }
                                    .padding(horizontal = 7.dp, vertical = 6.dp)
                                    .testTag("scene_zoom_fit_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isAtFit) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                        contentDescription = if (isAtFit) "Zoom out slightly" else "Fit entire scene",
                                        tint = BrassLight,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isAtFit) "Wide" else "Fit ${(zoomScale * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ChampagneText
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        val next = min(zoomScale * 1.25f, maxScale)
                                        zoomScale = next
                                        panOffset = clampPanFor(panOffset, next, lastViewportW, lastViewportH, lastFitW, lastFitH)
                                    }
                                    .testTag("scene_zoom_in_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Zoom in",
                                    tint = ChampagneText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class SceneEdgePanTarget(
    val label: String,
    val onPan: () -> Unit
)

@Composable
private fun EdgePanTabButton(
    label: String,
    isLeft: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val shape = RoundedCornerShape(
        topStart = if (isLeft) 6.dp else 18.dp,
        bottomStart = if (isLeft) 6.dp else 18.dp,
        topEnd = if (isLeft) 18.dp else 6.dp,
        bottomEnd = if (isLeft) 18.dp else 6.dp
    )
    Surface(
        shape = shape,
        color = Color.Black.copy(alpha = if (isHovered) 0.88f else 0.72f),
        border = BorderStroke(
            width = if (isHovered) 1.6.dp else 1.2.dp,
            color = if (isHovered) FestivePalette.WarmLanternGlow else BrassLight.copy(alpha = 0.82f)
        ),
        shadowElevation = 6.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .hoverable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = if (isLeft) Icons.Rounded.ChevronLeft else Icons.Rounded.ChevronRight,
                contentDescription = if (isLeft) "Pan left to $label" else "Pan right to $label",
                tint = FestivePalette.WarmLanternGlow,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = ChampagneText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SterlingHouseInteriorNavRow(
    roomId: RoomId,
    state: GameUiState,
    onSelectSmartHouseView: (SmartHouseView) -> Unit,
    onSelectKidsWingSubRoom: (KidsWingSubRoom) -> Unit,
    onNavigateSterlingRoom: (RoomId, SmartHouseView?, KidsWingSubRoom?) -> Unit,
    onTravelToRoom: (RoomId) -> Unit,
    onOpenHouseMiniGame: (HouseMiniGameType) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeRoomMiniGame = when {
        roomId == RoomId.SMART_HOUSE && state.smartHouseState.activeView == SmartHouseView.KITCHEN_PANTRY ->
            HouseMiniGameType.PANTRY_DASH
        roomId == RoomId.SLEDDING_HILL ->
            HouseMiniGameType.SLEDDING_RUN
        roomId == RoomId.KIDS_WING && state.kidsWingSubRoom == KidsWingSubRoom.OCEAN_BATHROOM ->
            HouseMiniGameType.BUBBLE_POP
        roomId == RoomId.KIDS_WING && state.kidsWingSubRoom == KidsWingSubRoom.STARRY_NEST ->
            HouseMiniGameType.CONSTELLATION_CONNECT
        else -> null
    }
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (activeRoomMiniGame != null) {
            Surface(
                onClick = { onOpenHouseMiniGame(activeRoomMiniGame) },
                shape = RoundedCornerShape(12.dp),
                color = BrassMid,
                border = BorderStroke(1.3.dp, BrassLight),
                modifier = Modifier.testTag("room_play_minigame_${activeRoomMiniGame.name.lowercase()}")
            ) {
                Text(
                    text = "★ ${activeRoomMiniGame.shortCta}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    ),
                    color = Color(0xFF1A120B),
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        when (roomId) {
            RoomId.SMART_HOUSE -> {
                if (state.gameMode == GameMode.STORY) {
                    val ch1 = state.chapterOneState
                    val storyViews = listOf(
                        Triple(SmartHouseView.LIVING_HEARTH, "Living Room", ch1.isStageUnlocked(ChapterOneStage.LIVING_ROOM)),
                        Triple(SmartHouseView.KITCHEN_PANTRY, "Kitchen & Pantry", ch1.isStageUnlocked(ChapterOneStage.KITCHEN)),
                        Triple(SmartHouseView.GREAT_ROOM, "Dining Room", ch1.isStageUnlocked(ChapterOneStage.DINING_ROOM)),
                        Triple(SmartHouseView.UPSTAIRS_HALLWAY, "Upstairs Hallway", ch1.isStageUnlocked(ChapterOneStage.UPSTAIRS_HALLWAY))
                    )
                    storyViews.forEach { (view, title, unlocked) ->
                        SterlingNavPill(
                            label = if (unlocked) title else "🔒 $title",
                            selected = state.smartHouseState.activeView == view,
                            onClick = { onSelectSmartHouseView(view) },
                            testTag = "smart_house_view_${view.name.lowercase()}"
                        )
                    }
                    SterlingNavPill(
                        label = "Mudroom",
                        selected = false,
                        onClick = { onNavigateSterlingRoom(RoomId.MUDROOM, null, null) },
                        testTag = "sterling_nav_mudroom"
                    )
                } else {
                    SmartHouseView.entries.forEach { view ->
                        SterlingNavPill(
                            label = view.label,
                            selected = state.smartHouseState.activeView == view,
                            onClick = { onSelectSmartHouseView(view) },
                            testTag = "smart_house_view_${view.name.lowercase()}"
                        )
                    }
                    SterlingNavPill(
                        label = "Mudroom",
                        selected = false,
                        onClick = { onNavigateSterlingRoom(RoomId.MUDROOM, null, null) },
                        testTag = "sterling_nav_mudroom"
                    )
                    SterlingNavPill(
                        label = "Bathroom",
                        selected = false,
                        onClick = { onNavigateSterlingRoom(RoomId.KIDS_WING, null, KidsWingSubRoom.OCEAN_BATHROOM) },
                        testTag = "sterling_nav_bathroom"
                    )
                    SterlingNavPill(
                        label = "Rock Lab",
                        selected = false,
                        onClick = { onNavigateSterlingRoom(RoomId.SECRET_LAB, null, null) },
                        testTag = "sterling_nav_rock_lab"
                    )
                    SterlingNavPill(
                        label = "Master Suite",
                        selected = false,
                        onClick = { onTravelToRoom(RoomId.MASTER_SUITE) },
                        testTag = "smart_house_go_master_suite"
                    )
                    SterlingNavPill(
                        label = "Sledding Hill",
                        selected = false,
                        onClick = { onTravelToRoom(RoomId.SLEDDING_HILL) },
                        testTag = "smart_house_go_sledding_hill"
                    )
                }
            }

            RoomId.KIDS_WING -> {
                KidsWingSubRoom.entries.forEach { sub ->
                    SterlingNavPill(
                        label = sub.label,
                        selected = state.kidsWingSubRoom == sub,
                        onClick = { onSelectKidsWingSubRoom(sub) },
                        testTag = "kids_wing_subroom_${sub.name.lowercase()}"
                    )
                }
                SterlingNavPill(
                    label = "Living Room",
                    selected = false,
                    onClick = { onNavigateSterlingRoom(RoomId.SMART_HOUSE, SmartHouseView.LIVING_HEARTH, null) },
                    testTag = "sterling_nav_living_room"
                )
                SterlingNavPill(
                    label = "Kitchen",
                    selected = false,
                    onClick = { onNavigateSterlingRoom(RoomId.SMART_HOUSE, SmartHouseView.KITCHEN_PANTRY, null) },
                    testTag = "sterling_nav_kitchen"
                )
                SterlingNavPill(
                    label = "Mudroom",
                    selected = false,
                    onClick = { onNavigateSterlingRoom(RoomId.MUDROOM, null, null) },
                    testTag = "sterling_nav_mudroom"
                )
                SterlingNavPill(
                    label = "Rock Lab",
                    selected = false,
                    onClick = { onNavigateSterlingRoom(RoomId.SECRET_LAB, null, null) },
                    testTag = "sterling_nav_rock_lab"
                )
            }

            else -> {
                if (state.gameMode == GameMode.STORY && roomId == RoomId.MUDROOM) {
                    SterlingNavPill(
                        label = "Mudroom",
                        selected = true,
                        onClick = { onNavigateSterlingRoom(RoomId.MUDROOM, null, null) },
                        testTag = "sterling_nav_mudroom"
                    )
                    if (state.chapterOneState.mudroomCleaned) {
                        SterlingNavPill(
                            label = "Living Room",
                            selected = false,
                            onClick = { onNavigateSterlingRoom(RoomId.SMART_HOUSE, SmartHouseView.LIVING_HEARTH, null) },
                            testTag = "sterling_nav_living_room"
                        )
                    }
                } else {
                    SterlingNavPill(
                        label = "Living Room",
                        selected = false,
                        onClick = { onNavigateSterlingRoom(RoomId.SMART_HOUSE, SmartHouseView.LIVING_HEARTH, null) },
                        testTag = "master_suite_go_great_room"
                    )
                    SterlingNavPill(
                        label = "Kitchen",
                        selected = false,
                        onClick = { onNavigateSterlingRoom(RoomId.SMART_HOUSE, SmartHouseView.KITCHEN_PANTRY, null) },
                        testTag = "sterling_nav_kitchen"
                    )
                    SterlingNavPill(
                        label = "Mudroom",
                        selected = roomId == RoomId.MUDROOM,
                        onClick = { onNavigateSterlingRoom(RoomId.MUDROOM, null, null) },
                        testTag = "sterling_nav_mudroom"
                    )
                    SterlingNavPill(
                        label = "Bathroom",
                        selected = false,
                        onClick = { onNavigateSterlingRoom(RoomId.KIDS_WING, null, KidsWingSubRoom.OCEAN_BATHROOM) },
                        testTag = "master_suite_go_kids_wing"
                    )
                    SterlingNavPill(
                        label = "Rock Lab",
                        selected = roomId == RoomId.SECRET_LAB,
                        onClick = { onNavigateSterlingRoom(RoomId.SECRET_LAB, null, null) },
                        testTag = "sterling_nav_rock_lab"
                    )
                    SterlingNavPill(
                        label = "Master Suite",
                        selected = roomId == RoomId.MASTER_SUITE,
                        onClick = { onNavigateSterlingRoom(RoomId.MASTER_SUITE, null, null) },
                        testTag = "sterling_nav_master_suite"
                    )
                    SterlingNavPill(
                        label = "Sledding Hill",
                        selected = roomId == RoomId.SLEDDING_HILL,
                        onClick = { onNavigateSterlingRoom(RoomId.SLEDDING_HILL, null, null) },
                        testTag = "sterling_nav_sledding_hill"
                    )
                }
            }
        }
    }
}

@Composable
private fun SterlingNavPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) EvergreenPine.copy(alpha = 0.94f) else WoodDark.copy(alpha = 0.88f),
        border = BorderStroke(1.2.dp, if (selected) BrassLight else BrassMid.copy(alpha = 0.75f)),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            color = if (selected) ChampagneText else BrassLight,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        )
    }
}

private fun shouldShowSparkle(hotspot: Hotspot, isCompleted: Boolean, state: GameUiState): Boolean {
    if (isCompleted) return false
    return when (val kind = hotspot.kind) {
        is HotspotKind.MudroomPickup -> true
        is HotspotKind.MudroomDropTarget -> state.mudroomState.selectedItem?.targetZone == kind.zone
        is HotspotKind.MudroomAction -> when (kind.actionType) {
            MudroomActionType.ACTIVATE_SYSTEM_BUTTON -> state.mudroomState.allTasksComplete && !state.mudroomState.systemActivated
            MudroomActionType.ENTER_LIVING_ROOM -> state.mudroomState.systemActivated
        }
        is HotspotKind.SmartHouseAction -> when (kind.actionType) {
            SmartHouseActionType.PUSH_FIREPLACE_BUTTON -> !state.smartHouseState.fireplaceLit
            SmartHouseActionType.INSPECT_FIREPLACE -> false
            SmartHouseActionType.INTERACT_PANTRY -> ItemId.BRASS_OVERRIDE_KEY !in state.inventory &&
                ItemId.BRASS_OVERRIDE_KEY !in state.usedItems
        }
        is HotspotKind.GravyTrainAction -> when (kind.actionType) {
            GravyTrainActionType.SELECT_KIDS_TRAIN_FOOD -> !state.gravyTrainMealState.kidsMealComplete
            GravyTrainActionType.SELECT_FINN_END_FOOD -> !state.gravyTrainMealState.finnMealComplete
            GravyTrainActionType.LAUNCH_EXPRESS -> !state.whistleStopExpress.rewardClaimed
        }
        is HotspotKind.KidsWingAction -> when (kind.actionType) {
            KidsWingActionType.TOGGLE_AURORA_BED -> hotspot.id !in state.inspectedHotspots
            KidsWingActionType.CRAWL_SECRET_TUNNEL -> hotspot.id !in state.inspectedHotspots
            KidsWingActionType.TRIGGER_BUBBLE_BATHROOM -> !state.kidsWingBubblesActive
        }
        is HotspotKind.ApothecaryAction -> when (kind.actionType) {
            ApothecaryActionType.INSPECT_GLOWING_CELLAR -> hotspot.id !in state.inspectedHotspots
            ApothecaryActionType.MIX_TWO_ROCK_SALVE -> !state.apothecarySalveMixed
        }
        is HotspotKind.MercantileAction -> when (kind.actionType) {
            MercantileActionType.SPIN_CAROUSEL -> !state.mercantileCarouselSpun
        }
        is HotspotKind.ChapterOneAction -> kind.isRequired || kind.isDoorLike || kind.isOptional
        else -> true
    }
}

@Composable
private fun DominiSubtleGlintCanvas(
    phaseState: State<Float>,
    phaseOffset: Float,
    isSapphire: Boolean,
    modifier: Modifier = Modifier
) {
    val glowColor = if (isSapphire) FestivePalette.FrostBlueBell else FestivePalette.WarmLanternGlow

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val wave = 0.5f + 0.5f * sin(((phaseState.value + phaseOffset) * 2.0 * PI)).toFloat()
        val alpha = 0.16f + wave * 0.52f
        val starRadius = size.minDimension * (0.20f + wave * 0.13f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    glowColor.copy(alpha = alpha * 0.65f),
                    glowColor.copy(alpha = 0f)
                ),
                center = Offset(cx, cy),
                radius = starRadius * 2.1f
            ),
            radius = starRadius * 2.1f,
            center = Offset(cx, cy)
        )

        val inner = starRadius * 0.26f
        val starPath = Path().apply {
            moveTo(cx, cy - starRadius)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + starRadius, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + starRadius)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - starRadius, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }
        drawPath(
            path = starPath,
            color = Color.White.copy(alpha = (alpha + 0.18f).coerceAtMost(0.92f))
        )
    }
}

@Composable
private fun DominiHintBeaconCanvas(
    pulseState: State<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val t = pulseState.value
        val maxR = size.minDimension * 0.46f
        val ringR = size.minDimension * (0.26f + t * 0.18f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    FestivePalette.WarmLanternGlow.copy(alpha = 0.45f),
                    FestivePalette.FrostBlueBell.copy(alpha = 0.20f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = maxR
            ),
            radius = maxR,
            center = Offset(cx, cy)
        )

        drawCircle(
            color = FestivePalette.WarmLanternGlow.copy(alpha = 0.92f - t * 0.35f),
            radius = ringR,
            center = Offset(cx, cy),
            style = Stroke(width = 4.5f)
        )

        val starR = size.minDimension * (0.16f + (1f - t) * 0.06f)
        val inner = starR * 0.28f
        val starPath = Path().apply {
            moveTo(cx, cy - starR)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + starR, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + starR)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - starR, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }
        drawPath(path = starPath, color = Color.White)
    }
}

private fun isHotspotDone(hotspot: Hotspot, state: GameUiState): Boolean = when (val kind = hotspot.kind) {
    is HotspotKind.SceneTransition -> false
    is HotspotKind.EnterBuildingInterior -> false
    is HotspotKind.MudroomPickup -> kind.itemId in state.mudroomState.collectedItems || kind.itemId in state.mudroomState.placedItems
    is HotspotKind.MudroomDropTarget -> when (kind.zone) {
        MudroomDropZone.COAT_HOOKS -> state.mudroomState.coatsHung
        MudroomDropZone.CUBBY_BASKETS -> state.mudroomState.accessoriesStored
        MudroomDropZone.FLOOR_TILES -> state.mudroomState.bootsLinedUp
    }
    is HotspotKind.MudroomAction -> when (kind.actionType) {
        MudroomActionType.ACTIVATE_SYSTEM_BUTTON -> state.mudroomState.systemActivated
        MudroomActionType.ENTER_LIVING_ROOM -> false
    }
    is HotspotKind.SmartHouseAction -> when (kind.actionType) {
        SmartHouseActionType.PUSH_FIREPLACE_BUTTON -> state.smartHouseState.fireplaceLit
        SmartHouseActionType.INSPECT_FIREPLACE -> state.smartHouseState.fireplaceLit && hotspot.id in state.inspectedHotspots
        SmartHouseActionType.INTERACT_PANTRY -> ItemId.BRASS_OVERRIDE_KEY in state.inventory ||
            ItemId.BRASS_OVERRIDE_KEY in state.usedItems
    }
    is HotspotKind.GravyTrainAction -> when (kind.actionType) {
        GravyTrainActionType.SELECT_KIDS_TRAIN_FOOD -> state.gravyTrainMealState.kidsMealComplete
        GravyTrainActionType.SELECT_FINN_END_FOOD -> state.gravyTrainMealState.finnMealComplete
        GravyTrainActionType.LAUNCH_EXPRESS -> state.whistleStopExpress.rewardClaimed
    }
    is HotspotKind.KidsWingAction -> when (kind.actionType) {
        KidsWingActionType.TOGGLE_AURORA_BED -> hotspot.id in state.inspectedHotspots
        KidsWingActionType.CRAWL_SECRET_TUNNEL -> hotspot.id in state.inspectedHotspots
        KidsWingActionType.TRIGGER_BUBBLE_BATHROOM -> state.kidsWingBubblesActive
    }
    is HotspotKind.ApothecaryAction -> when (kind.actionType) {
        ApothecaryActionType.INSPECT_GLOWING_CELLAR -> hotspot.id in state.inspectedHotspots
        ApothecaryActionType.MIX_TWO_ROCK_SALVE -> state.apothecarySalveMixed
    }
    is HotspotKind.MercantileAction -> when (kind.actionType) {
        MercantileActionType.SPIN_CAROUSEL -> state.mercantileCarouselSpun
    }
    is HotspotKind.ChapterOneAction -> !kind.isRequired && !kind.isDoorLike && !kind.isOptional
    is HotspotKind.RescueFluff -> state.fluffRescued
    is HotspotKind.FindItem -> kind.itemId in state.inventory || kind.itemId in state.usedItems
    is HotspotKind.StoryCharacter -> kind.choiceId in state.choicesMade
    is HotspotKind.UseItemOrPuzzle -> kind.puzzleType in state.solvedPuzzles
    is HotspotKind.InspectLore -> hotspot.id in state.inspectedHotspots
}
