package com.example

import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.SoundEffectPlayer
import com.example.data.SharedPrefsExpressHighScoreStore
import com.example.data.SharedPrefsGameProgressStore
import com.example.model.ScreenMode
import com.example.ui.screens.EscapeRoomScreen
import com.example.ui.screens.FaradayWorldScreen
import com.example.ui.screens.FinaleScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.FaradayFallsTheme
import com.example.viewmodel.FaradayGameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            lockedOrientation = savedInstanceState.getInt(
                KEY_LOCKED_ORIENTATION,
                lockedOrientation
            )
        }
        if (lockedOrientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
            requestedOrientation = lockedOrientation
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FaradayFallsTheme(darkTheme = true) {
                FaradayFallsApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (lockedOrientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED &&
            requestedOrientation != lockedOrientation
        ) {
            requestedOrientation = lockedOrientation
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_LOCKED_ORIENTATION, lockedOrientation)
    }

    fun toggleScreenOrientation(isCurrentlyLandscape: Boolean) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastToggleElapsedMs < 600L) return
        lastToggleElapsedMs = now

        val target = if (isCurrentlyLandscape ||
            lockedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        ) {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        lockedOrientation = target
        requestedOrientation = target
    }

    companion object {
        private const val KEY_LOCKED_ORIENTATION = "faraday_locked_orientation"
        private var lockedOrientation: Int = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        private var lastToggleElapsedMs: Long = 0L
    }
}

private tailrec fun Context.findActivity(): MainActivity? = when (this) {
    is MainActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun FaradayFallsApp(
    viewModel: FaradayGameViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val configuration = LocalConfiguration.current

    val toggleOrientation: () -> Unit = {
        val activity = context.findActivity()
        if (activity != null) {
            val isCurrentlyLandscape =
                configuration.orientation == Configuration.ORIENTATION_LANDSCAPE ||
                    configuration.screenWidthDp > configuration.screenHeightDp
            activity.toggleScreenOrientation(isCurrentlyLandscape)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.attachHighScoreStore(SharedPrefsExpressHighScoreStore(context))
        viewModel.attachProgressStore(SharedPrefsGameProgressStore(context))
    }

    LaunchedEffect(uiState.lastSoundEvent?.id) {
        val event = uiState.lastSoundEvent ?: return@LaunchedEffect
        SoundEffectPlayer.play(event.type)
        viewModel.consumeSoundEvent(event.id)
    }

    Crossfade(
        targetState = uiState.screenMode,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "screen_crossfade"
    ) { screen ->
        when (screen) {
            ScreenMode.TITLE -> TitleScreen(
                hasProgress = uiState.hasSavedProgress || uiState.journal.isNotEmpty(),
                savedRoomTitle = uiState.currentRoom.title,
                quarkEnergy = uiState.quarkEnergy,
                solvedPuzzlesCount = uiState.solvedPuzzles.size,
                solvedPuzzles = uiState.solvedPuzzles,
                expressHighScore = uiState.whistleStopExpress.highScore,
                houseMiniGameBestScores = uiState.houseMiniGameBestScores,
                unlockedPassportStamps = uiState.unlockedPassportStamps,
                unlockedPassportBadges = uiState.unlockedPassportBadges,
                onExploreWorld = { viewModel.startFreeExploration() },
                onStartNew = { viewModel.startNewAdventure() },
                onContinue = { viewModel.resumeAdventure() },
                onJumpToRoom = { roomId -> viewModel.travelToRoom(roomId, startAtExterior = false) },
                onOpenPuzzle = { roomId, puzzleType -> viewModel.openPuzzleFromTitle(roomId, puzzleType) },
                onOpenHouseMiniGame = { gameType -> viewModel.openHouseMiniGame(gameType) },
                onQuickPlayExpress = {
                    viewModel.travelToRoom(com.example.model.RoomId.GRAVY_TRAIN, startAtExterior = false)
                    viewModel.openWhistleStopExpress(resetOrder = false)
                },
                onToggleOrientation = toggleOrientation
            )

            ScreenMode.WORLD_MAP -> FaradayWorldScreen(
                state = uiState,
                onUpdatePlayerPosition = viewModel::updateWorldPlayerPosition,
                onUpdateWorldZoom = viewModel::updateWorldZoomScale,
                onEnterRoomFromWorld = viewModel::enterRoomFromWorld,
                onDiscoverWorldSpot = viewModel::discoverWorldSpot,
                onDismissDiscovery = viewModel::dismissWorldDiscovery,
                onOpenJournal = viewModel::openJournal,
                onOpenPassport = viewModel::openPassportModal,
                onOpenHouseMiniGame = viewModel::openHouseMiniGame,
                onQuickPlayExpress = {
                    viewModel.travelToRoom(com.example.model.RoomId.GRAVY_TRAIN, startAtExterior = false)
                    viewModel.openWhistleStopExpress(resetOrder = false)
                },
                onReopenDialogue = viewModel::reopenDialogueFromHistory,
                onDismissOverlay = viewModel::dismissOverlay,
                onToggleOrientation = toggleOrientation,
                onReturnToTitle = viewModel::returnToTitle
            )

            ScreenMode.PLAYING -> EscapeRoomScreen(
                state = uiState,
                onHotspotTapped = viewModel::onHotspotTapped,
                onItemTapped = viewModel::selectOrInspectInventoryItem,
                onSelectMudroomItem = viewModel::selectMudroomTrayItem,
                onDropMudroomItem = viewModel::dropMudroomItemOnZone,
                onDropInventoryItem = viewModel::dropInventoryItemOnHotspot,
                onQuickUseItem = viewModel::quickUseItemOnHotspot,
                onSelectChoice = viewModel::makeStoryChoice,
                onCheckFluff = viewModel::checkFluffForHint,
                onOpenWorld = viewModel::openPlayableWorld,
                onEnterBuildingInterior = viewModel::enterBuildingInterior,
                onExitBuilding = viewModel::exitBuildingToExterior,
                onSelectSmartHouseView = viewModel::selectSmartHouseView,
                onSelectKidsWingSubRoom = viewModel::selectKidsWingSubRoom,
                onNavigateSterlingRoom = viewModel::navigateToSterlingRoom,
                onOpenContraptionInspection = viewModel::openContraptionInspection,
                onSetQuarkCharged = viewModel::setQuarkEnergyPreview,
                onSetGateOpen = viewModel::setGateOpenPreview,
                onSelectGroceryAisle = viewModel::selectGroceryAisle,
                onMudroomFloodSequenceComplete = viewModel::completeMudroomFloodSequence,
                onOpenWhistleStopExpress = { viewModel.openWhistleStopExpress(resetOrder = false) },
                onStartNewExpressOrder = { viewModel.openWhistleStopExpress(resetOrder = true) },
                onResetExpressRun = viewModel::resetWhistleStopRun,
                onCloseWhistleStopExpress = viewModel::closeWhistleStopExpress,
                onToggleExpressSpeed = viewModel::toggleWhistleStopSpeed,
                onToggleExpressPlate = viewModel::toggleExpressPlateSelection,
                onTapExpressCar = viewModel::tapExpressTrainCar,
                onDropExpressPlate = viewModel::loadEmptyPlateOntoFlatcar,
                onOpenMap = viewModel::openMap,
                onOpenJournal = viewModel::openJournal,
                onToggleDebugHotspots = viewModel::toggleDebugHotspots,
                onToggleOrientation = toggleOrientation,
                onTravelToRoom = { roomId -> viewModel.travelToRoom(roomId, startAtExterior = true) },
                onAdvanceNextRoom = viewModel::advanceToNextRoomOrFinale,
                onDismissOverlay = viewModel::dismissOverlay,
                onReturnToTitle = viewModel::returnToTitle,
                onTapSmartHouseControl = viewModel::tapSmartHouseControl,
                onResetSmartHouse = viewModel::resetSmartHousePanel,
                onCycleOvenDial = viewModel::cycleOvenDial,
                onSubmitOvenDial = viewModel::submitOvenDialCode,
                onTapTrainBell = viewModel::tapTrainBell,
                onResetTrainChimes = viewModel::resetTrainChimes,
                onSelectGravyTrainKidsDish = viewModel::selectGravyTrainKidsDish,
                onSelectGravyTrainFinnDish = viewModel::selectGravyTrainFinnDish,
                onOpenGravyTrainKidsModal = viewModel::openGravyTrainKidsModal,
                onOpenGravyTrainFinnModal = viewModel::openGravyTrainFinnModal,
                onFlipBedrockSwitch = viewModel::flipBedrockSwitch,
                onResetBedrock = viewModel::resetBedrockSwitchboard,
                onRotateRing = viewModel::rotateResonantRing,
                onResetRings = viewModel::resetResonantRings,
                onAdvanceDialogueBeat = viewModel::advanceDialogueBeat,
                onRunDialogueCta = viewModel::runDialogueCta,
                onToggleDialogueMinimized = viewModel::toggleDialogueMinimized,
                onReopenDialogue = viewModel::reopenDialogueFromHistory,
                onOpenLabNotebook = viewModel::openLabNotebook,
                onSelectLabNotebookPage = viewModel::selectLabNotebookPage,
                onPantryAction = viewModel::handlePantryAction,
                onResumeStory = viewModel::resumeStoryMode,
                onOpenHouseMiniGame = viewModel::openHouseMiniGame,
                onRecordHouseMiniGameScore = viewModel::recordHouseMiniGameScore,
                onOpenPassport = viewModel::openPassportModal,
                onDismissPassportBanner = viewModel::dismissPassportBanner,
                onQuickPlayExpressFromPassport = {
                    viewModel.travelToRoom(com.example.model.RoomId.GRAVY_TRAIN, startAtExterior = false)
                    viewModel.openWhistleStopExpress(resetOrder = false)
                }
            )

            ScreenMode.FINALE -> FinaleScreen(
                state = uiState,
                earnedTitle = viewModel.getStoryTitle(uiState.choicesMade),
                onExploreWorld = { viewModel.openPlayableWorld() },
                onPlayAgain = { viewModel.startNewAdventure() }
            )
        }
    }
}
