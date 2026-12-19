package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.ExpressHighScoreStore
import com.example.data.FaradayStoryData
import com.example.data.FaradayWorldData
import com.example.data.GameProgressStore
import com.example.data.InMemoryExpressHighScoreStore
import com.example.data.InMemoryGameProgressStore
import com.example.data.SavedGameProgress
import com.example.model.ActiveOverlay
import com.example.model.ApothecaryActionType
import com.example.model.BedrockCircuitPuzzleState
import com.example.model.ChapterOneActionType
import com.example.model.ChapterOneStage
import com.example.model.ChapterOneState
import com.example.model.ChoiceId
import com.example.model.DialogueBeat
import com.example.model.DialogueLogEntry
import com.example.model.ExpressDish
import com.example.model.ExpressFlyingDish
import com.example.model.ExpressRegion
import com.example.model.ExpressSpeed
import com.example.model.ExpressSteamPuff
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.GeneralGroceryAisle
import com.example.model.GravyTrainActionType
import com.example.model.WhistleStopExpressState
import com.example.model.GravyTrainDishId
import com.example.model.GravyTrainFoodSource
import com.example.model.Hotspot
import com.example.model.HotspotKind
import com.example.model.HouseMiniGameType
import com.example.model.ManualEntryCategory
import com.example.model.OrganizedManualEntry
import com.example.model.ItemId
import com.example.model.JournalEntry
import com.example.model.KidsWingActionType
import com.example.model.KidsWingSubRoom
import com.example.model.MercantileActionType
import com.example.model.MudroomActionType
import com.example.model.MudroomDropZone
import com.example.model.MudroomItemId
import com.example.model.MudroomState
import com.example.model.OvenDialPuzzleState
import com.example.model.PassportBadgeId
import com.example.model.PassportStampId
import com.example.model.PuzzleType
import com.example.model.ResonantRingsPuzzleState
import com.example.model.RoomId
import com.example.model.ScreenMode
import com.example.model.SmartHouseActionType
import com.example.model.SmartHousePuzzleState
import com.example.model.SmartHouseView
import com.example.model.SoundEffectType
import com.example.model.SoundEvent
import com.example.model.StoryChoiceOption
import com.example.model.TrainChimePuzzleState
import com.example.model.WorldDiscoverySpot
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FaradayGameViewModel : ViewModel() {

    private var nextSoundId = 1L
    private var nextExpressFxId = 1L
    private var expressOrderCycle = 0
    private var highScoreStore: ExpressHighScoreStore = InMemoryExpressHighScoreStore()
    private var progressStore: GameProgressStore = InMemoryGameProgressStore()

    private val _uiState = MutableStateFlow(
        GameUiState(
            storyBannerText = FaradayStoryData.roomFor(RoomId.EXTERIOR).introStory
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun attachProgressStore(store: GameProgressStore) {
        progressStore = store
        val saved = store.loadProgress() ?: return
        _uiState.update { state ->
            val persistedHigh = maxOf(
                state.whistleStopExpress.highScore,
                highScoreStore.getHighScore(),
                saved.expressHighScore
            )
            if (persistedHigh > highScoreStore.getHighScore()) {
                highScoreStore.saveHighScore(persistedHigh)
            }
            if (state.screenMode == ScreenMode.TITLE && state.journal.isEmpty() && !state.hasSavedProgress) {
                val restored = saved.applyToState(state)
                restored.copy(
                    whistleStopExpress = restored.whistleStopExpress.copy(highScore = persistedHigh)
                )
            } else {
                state.copy(
                    hasSavedProgress = true,
                    whistleStopExpress = state.whistleStopExpress.copy(highScore = persistedHigh)
                )
            }
        }
    }

    private fun persistProgress() {
        val current = _uiState.value
        val mergedHigh = maxOf(current.whistleStopExpress.highScore, highScoreStore.getHighScore())
        if (mergedHigh > highScoreStore.getHighScore()) {
            highScoreStore.saveHighScore(mergedHigh)
        }
        val toSave = if (!current.hasSavedProgress || mergedHigh != current.whistleStopExpress.highScore) {
            current.copy(
                hasSavedProgress = true,
                whistleStopExpress = current.whistleStopExpress.copy(highScore = mergedHigh)
            ).also { updated -> _uiState.value = updated }
        } else {
            current
        }
        progressStore.saveProgress(SavedGameProgress.fromState(toSave))
    }

    fun attachHighScoreStore(store: ExpressHighScoreStore) {
        highScoreStore = store
        val persisted = store.getHighScore()
        _uiState.update { state ->
            val currentHigh = state.whistleStopExpress.highScore
            val mergedHigh = maxOf(currentHigh, persisted)
            if (mergedHigh > persisted) {
                store.saveHighScore(mergedHigh)
            }
            if (mergedHigh == currentHigh) state else {
                state.copy(
                    whistleStopExpress = state.whistleStopExpress.copy(highScore = mergedHigh)
                )
            }
        }
    }

    private fun nextSound(type: SoundEffectType): SoundEvent = SoundEvent(id = nextSoundId++, type = type)

    fun startNewAdventure() {
        val firstRoom = FaradayStoryData.roomFor(RoomId.EXTERIOR)
        val prev = _uiState.value
        val savedHigh = maxOf(prev.whistleStopExpress.highScore, highScoreStore.getHighScore())
        val preservedHouseScores = prev.houseMiniGameBestScores
        val preservedStamps = prev.unlockedPassportStamps
        val preservedBadges = prev.unlockedPassportBadges
        progressStore.clearProgress()
        _uiState.value = GameUiState(
            screenMode = ScreenMode.PLAYING,
            gameMode = GameMode.STORY,
            chapterOneState = ChapterOneState(),
            currentRoomId = RoomId.EXTERIOR,
            unlockedRooms = RoomId.entries.toSet(),
            visitedRooms = setOf(RoomId.EXTERIOR),
            viewingBuildingExterior = false,
            fluffRescued = false,
            hasSavedProgress = true,
            smartHouseState = SmartHousePuzzleState(activeView = SmartHouseView.LIVING_HEARTH),
            storyBannerText = "Chapter 1: The House That Ate Dinner — Admire the heated driveway and greet the Realtor!",
            debugHotspots = prev.debugHotspots,
            whistleStopExpress = WhistleStopExpressState(highScore = savedHigh),
            houseMiniGameBestScores = preservedHouseScores,
            unlockedPassportStamps = preservedStamps,
            unlockedPassportBadges = preservedBadges,
            lastSoundEvent = nextSound(SoundEffectType.CHIME),
            journal = listOf(
                JournalEntry(
                    title = "Chapter 1: The House That Ate Dinner",
                    body = "Your car rolls onto the steaming heated driveway of the Sterling family's quirky new Faraday Falls house. Admire the property and greet the Realtor!",
                    roomTitle = firstRoom.title
                )
            )
        )
        persistProgress()
    }

    fun startFreeExploration() {
        _uiState.update { it.copy(gameMode = GameMode.FREE_EXPLORE) }
        openPlayableWorld()
    }

    fun resumeStoryMode() {
        _uiState.update { state ->
            val ch1 = state.chapterOneState
            val (targetRoom, targetView) = when (ch1.stage) {
                ChapterOneStage.ARRIVAL -> RoomId.EXTERIOR to SmartHouseView.LIVING_HEARTH
                ChapterOneStage.MUDROOM -> RoomId.MUDROOM to SmartHouseView.LIVING_HEARTH
                ChapterOneStage.LIVING_ROOM -> RoomId.SMART_HOUSE to SmartHouseView.LIVING_HEARTH
                ChapterOneStage.KITCHEN, ChapterOneStage.PANTRY -> RoomId.SMART_HOUSE to SmartHouseView.KITCHEN_PANTRY
                ChapterOneStage.DINING_ROOM -> RoomId.SMART_HOUSE to SmartHouseView.GREAT_ROOM
                ChapterOneStage.UPSTAIRS_HALLWAY, ChapterOneStage.COMPLETE -> RoomId.SMART_HOUSE to SmartHouseView.UPSTAIRS_HALLWAY
            }
            state.copy(
                screenMode = ScreenMode.PLAYING,
                gameMode = GameMode.STORY,
                currentRoomId = targetRoom,
                viewingBuildingExterior = false,
                smartHouseState = state.smartHouseState.copy(activeView = targetView),
                activeOverlay = ActiveOverlay.None,
                hintTargetHotspotId = null,
                storyBannerText = com.example.data.ChapterOneData.objectiveFor(ch1).text,
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
        persistProgress()
    }

    fun openLabNotebook() {
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.LabNotebookModal,
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
    }

    fun selectLabNotebookPage(pageIndex: Int) {
        val clamped = pageIndex.coerceIn(0, com.example.data.ChapterOneData.labNotebookPages.lastIndex)
        _uiState.update {
            it.copy(chapterOneState = it.chapterOneState.copy(notebookPage = clamped))
        }
        persistProgress()
    }

    private fun archiveOverlayDialogue(
        history: List<DialogueLogEntry>,
        overlay: ActiveOverlay,
        roomTitle: String
    ): List<DialogueLogEntry> {
        val candidate: DialogueLogEntry? = when (overlay) {
            is ActiveOverlay.DialogueSequenceModal -> {
                val first = overlay.beats.firstOrNull() ?: return history
                val title = first.badge?.takeIf { it.isNotBlank() }?.let { "$it — ${first.speaker}" } ?: first.speaker
                DialogueLogEntry(
                    id = "dlg_${title.hashCode()}_${first.text.hashCode()}",
                    roomTitle = roomTitle,
                    title = title,
                    beats = overlay.beats
                )
            }
            is ActiveOverlay.MessageCard -> {
                DialogueLogEntry(
                    id = "msg_${overlay.title.hashCode()}_${overlay.body.hashCode()}",
                    roomTitle = roomTitle,
                    title = overlay.title,
                    beats = listOf(
                        DialogueBeat(
                            speaker = overlay.title,
                            text = overlay.body,
                            badge = overlay.badge
                        )
                    )
                )
            }
            else -> null
        }
        val entry = candidate ?: return history
        val deduped = history.filterNot { it.id == entry.id }
        return (deduped + entry).takeLast(60)
    }

    fun toggleDialogueMinimized() {
        _uiState.update { state ->
            state.copy(dialogueMinimized = !state.dialogueMinimized)
        }
    }

    fun setDialogueMinimized(minimized: Boolean) {
        _uiState.update { state ->
            if (state.dialogueMinimized == minimized) state else state.copy(dialogueMinimized = minimized)
        }
    }

    fun reopenDialogueFromHistory(entryId: String) {
        _uiState.update { state ->
            val entry = state.dialogueHistory.firstOrNull { it.id == entryId } ?: return@update state
            if (entry.beats.isEmpty()) return@update state
            state.copy(
                activeOverlay = ActiveOverlay.DialogueSequenceModal(
                    beats = entry.beats,
                    currentIndex = 0
                ),
                dialogueMinimized = false,
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
    }

    fun advanceDialogueBeat() {
        _uiState.update { state ->
            val overlay = state.activeOverlay as? ActiveOverlay.DialogueSequenceModal ?: return@update state
            if (overlay.currentIndex + 1 < overlay.beats.size) {
                state.copy(
                    activeOverlay = overlay.copy(currentIndex = overlay.currentIndex + 1),
                    dialogueMinimized = false
                )
            } else {
                val updatedHistory = archiveOverlayDialogue(
                    history = state.dialogueHistory,
                    overlay = overlay,
                    roomTitle = state.currentRoom.title
                )
                state.copy(
                    dialogueHistory = updatedHistory,
                    dialogueMinimized = false,
                    activeOverlay = ActiveOverlay.None,
                    mudroomState = state.mudroomState.copy(isFlooding = false)
                )
            }
        }
        persistProgress()
    }

    fun runDialogueCta(action: String) {
        when (action) {
            "GOTO_PORCH" -> {
                _uiState.update {
                    ChapterOneEngine.handleAction(it, ChapterOneActionType.GOTO_PORCH, ::nextSound)
                }
            }
            "ENTER_MUDROOM" -> {
                _uiState.update {
                    ChapterOneEngine.handleAction(it, ChapterOneActionType.ENTER_MUDROOM, ::nextSound)
                }
            }
            "ENTER_LIVING_ROOM" -> {
                _uiState.update { state ->
                    state.copy(
                        currentRoomId = RoomId.SMART_HOUSE,
                        visitedRooms = state.visitedRooms + RoomId.SMART_HOUSE,
                        viewingBuildingExterior = false,
                        smartHouseState = state.smartHouseState.copy(activeView = SmartHouseView.LIVING_HEARTH),
                        mudroomState = state.mudroomState.copy(isFlooding = false),
                        activeOverlay = ActiveOverlay.None,
                        hintTargetHotspotId = null,
                        storyBannerText = "You step into the Living Room! Admire the tall windows, find the Lab Notebook on the coffee table, and test the fireplace & couch!",
                        lastSoundEvent = nextSound(SoundEffectType.CHIME)
                    )
                }
            }
            "OPEN_NOTEBOOK" -> openLabNotebook()
            "PRESS_STEALTH_TV" -> {
                _uiState.update {
                    ChapterOneEngine.handleAction(it, ChapterOneActionType.TOGGLE_STEALTH_TV, ::nextSound)
                }
            }
            "GOTO_KITCHEN" -> {
                _uiState.update { state ->
                    state.copy(
                        smartHouseState = state.smartHouseState.copy(activeView = SmartHouseView.KITCHEN_PANTRY),
                        activeOverlay = ActiveOverlay.None,
                        hintTargetHotspotId = null,
                        storyBannerText = "Welcome to the Kitchen! Inspect the upper cabinets, test the faucet or switches, and discover the narrow wooden pantry door.",
                        lastSoundEvent = nextSound(SoundEffectType.CHIME)
                    )
                }
            }
            "OPEN_PANTRY" -> {
                _uiState.update {
                    ChapterOneEngine.handleAction(it, ChapterOneActionType.OPEN_ENDLESS_PANTRY, ::nextSound)
                }
            }
            "GOTO_DINING" -> {
                _uiState.update {
                    ChapterOneEngine.handleAction(it, ChapterOneActionType.ENTER_DINING_ROOM, ::nextSound)
                }
            }
            "GOTO_UPSTAIRS" -> {
                _uiState.update {
                    ChapterOneEngine.handleAction(it, ChapterOneActionType.CLIMB_STAIRS, ::nextSound)
                }
            }
            "FINISH_CHAPTER_1" -> {
                _uiState.update { state ->
                    state.copy(
                        activeOverlay = ActiveOverlay.ChapterOneCompleteModal,
                        lastSoundEvent = nextSound(SoundEffectType.VICTORY)
                    )
                }
            }
            else -> dismissOverlay()
        }
        persistProgress()
    }

    fun handlePantryAction(action: String) {
        _uiState.update { state ->
            ChapterOneEngine.handlePantryAction(state, action, ::nextSound)
        }
        persistProgress()
    }

    fun toggleDebugHotspots() {
        _uiState.update { it.copy(debugHotspots = !it.debugHotspots) }
    }

    fun consumeSoundEvent(eventId: Long) {
        _uiState.update { state ->
            if (state.lastSoundEvent?.id == eventId) state.copy(lastSoundEvent = null) else state
        }
    }

    fun returnToTitle() {
        _uiState.update { it.copy(screenMode = ScreenMode.TITLE, activeOverlay = ActiveOverlay.None) }
    }

    fun resumeAdventure() {
        _uiState.update { it.copy(screenMode = ScreenMode.PLAYING, activeOverlay = ActiveOverlay.None) }
    }

    fun openPlayableWorld() {
        _uiState.update { state ->
            val anchorPin = if (state.screenMode == ScreenMode.PLAYING && !state.worldMapState.hasVisitedWorld) {
                FaradayWorldData.pinForRoom(state.currentRoomId)
            } else {
                null
            }
            val updatedJournal = if (state.journal.isEmpty()) {
                listOf(
                    JournalEntry(
                        title = "Stepping Out into Faraday Falls!",
                        body = "Lyra and Fluff step into the snowy winter valley of Faraday Falls—from the twin-turret Sterling Smart House down Main Street to Tilly's Rising Spoon, Tom's Pebble & Pestle, The Clockwork Mercantile, and The Whistle-Stop World Kitchen!",
                        roomTitle = "Faraday Falls Valley"
                    )
                )
            } else {
                state.journal
            }
            state.copy(
                screenMode = ScreenMode.WORLD_MAP,
                unlockedRooms = RoomId.entries.toSet(),
                activeOverlay = ActiveOverlay.None,
                whistleStopExpress = state.whistleStopExpress.copy(isActive = false, selectedPlateFromTray = false),
                journal = updatedJournal,
                lastSoundEvent = nextSound(SoundEffectType.CHIME),
                worldMapState = state.worldMapState.copy(
                    playerX = anchorPin?.normX ?: state.worldMapState.playerX,
                    playerY = (anchorPin?.normY?.plus(0.05f)?.coerceAtMost(0.90f)) ?: state.worldMapState.playerY,
                    hasVisitedWorld = true,
                    activeDiscovery = null
                )
            )
        }
        persistProgress()
    }

    fun updateWorldPlayerPosition(x: Float, y: Float, facingRight: Boolean) {
        _uiState.update { state ->
            state.copy(
                worldMapState = state.worldMapState.copy(
                    playerX = x.coerceIn(0.05f, 0.95f),
                    playerY = y.coerceIn(0.10f, 0.92f),
                    facingRight = facingRight,
                    hasVisitedWorld = true
                )
            )
        }
    }

    fun updateWorldZoomScale(zoomScale: Float) {
        _uiState.update { state ->
            state.copy(
                worldMapState = state.worldMapState.copy(
                    zoomScale = zoomScale,
                    hasVisitedWorld = true
                )
            )
        }
    }

    fun enterRoomFromWorld(roomId: RoomId) {
        val destination = FaradayStoryData.roomFor(roomId)
        val hasExterior = destination.exteriorView != null
        _uiState.update { state ->
            val updatedJournal = if (state.journal.isEmpty()) {
                listOf(
                    JournalEntry(
                        title = "Exploring ${destination.title}",
                        body = destination.introStory,
                        roomTitle = destination.title
                    )
                )
            } else {
                state.journal
            }
            state.copy(
                screenMode = ScreenMode.PLAYING,
                gameMode = GameMode.FREE_EXPLORE,
                currentRoomId = roomId,
                unlockedRooms = RoomId.entries.toSet(),
                visitedRooms = state.visitedRooms + roomId,
                viewingBuildingExterior = hasExterior,
                selectedItemId = null,
                hintTargetHotspotId = null,
                gateOpenPreviewOverride = null,
                whistleStopExpress = state.whistleStopExpress.copy(isActive = false, selectedPlateFromTray = false),
                storyBannerText = if (hasExterior) destination.exteriorView!!.introStory else destination.introStory,
                activeOverlay = ActiveOverlay.None,
                journal = updatedJournal,
                lastSoundEvent = nextSound(SoundEffectType.CHIME),
                worldMapState = state.worldMapState.copy(
                    hasVisitedWorld = true,
                    activeDiscovery = null
                )
            )
        }
        persistProgress()
    }

    fun enterBuildingInterior() {
        _uiState.update { state ->
            if (!state.isShowingBuildingExterior) return@update state
            state.copy(
                viewingBuildingExterior = false,
                selectedItemId = null,
                hintTargetHotspotId = null,
                storyBannerText = state.currentRoom.introStory,
                activeOverlay = ActiveOverlay.None,
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
        persistProgress()
    }

    fun exitBuildingToExterior() {
        _uiState.update { state ->
            val exterior = state.currentRoom.exteriorView
            when {
                !state.isShowingBuildingExterior && exterior != null -> state.copy(
                    viewingBuildingExterior = true,
                    selectedItemId = null,
                    hintTargetHotspotId = null,
                    whistleStopExpress = state.whistleStopExpress.copy(isActive = false, selectedPlateFromTray = false),
                    storyBannerText = exterior.introStory,
                    activeOverlay = ActiveOverlay.None,
                    lastSoundEvent = nextSound(SoundEffectType.CHIME)
                )

                state.currentRoomId in setOf(
                    RoomId.PORCH,
                    RoomId.MUDROOM,
                    RoomId.SMART_HOUSE,
                    RoomId.MASTER_SUITE,
                    RoomId.KIDS_WING,
                    RoomId.SECRET_LAB
                ) -> {
                    val houseExterior = FaradayStoryData.roomFor(RoomId.EXTERIOR)
                    state.copy(
                        currentRoomId = RoomId.EXTERIOR,
                        viewingBuildingExterior = false,
                        selectedItemId = null,
                        hintTargetHotspotId = null,
                        storyBannerText = houseExterior.introStory,
                        activeOverlay = ActiveOverlay.None,
                        lastSoundEvent = nextSound(SoundEffectType.CHIME)
                    )
                }

                else -> state
            }
        }
    }

    fun discoverWorldSpot(spot: WorldDiscoverySpot) {
        _uiState.update { state ->
            val isFirstTime = spot.id !in state.worldMapState.discoveredSpots
            state.copy(
                lastSoundEvent = nextSound(SoundEffectType.CHIME),
                journal = if (isFirstTime) {
                    state.journal + JournalEntry(
                        title = "${spot.chapterBadge}: ${spot.title}",
                        body = spot.description,
                        roomTitle = "Faraday Falls Valley"
                    )
                } else {
                    state.journal
                },
                worldMapState = state.worldMapState.copy(
                    discoveredSpots = state.worldMapState.discoveredSpots + spot.id,
                    activeDiscovery = spot
                )
            )
        }
    }

    fun dismissWorldDiscovery() {
        _uiState.update { state ->
            state.copy(worldMapState = state.worldMapState.copy(activeDiscovery = null))
        }
    }

    fun selectSmartHouseView(view: SmartHouseView) {
        _uiState.update { state ->
            if (state.gameMode == GameMode.STORY) {
                val ch1 = state.chapterOneState
                val blockedReason = when (view) {
                    SmartHouseView.KITCHEN_PANTRY -> if (!ch1.isStageUnlocked(ChapterOneStage.KITCHEN)) {
                        "Investigate the Living Room first (including the couch armrest button!) to unlock the Kitchen."
                    } else null
                    SmartHouseView.GREAT_ROOM -> if (!ch1.isStageUnlocked(ChapterOneStage.DINING_ROOM)) {
                        "Discover the narrow Pantry Door in the Kitchen and rotate the Endless Pantry shelves to unlock the Dining Room."
                    } else null
                    SmartHouseView.UPSTAIRS_HALLWAY -> if (!ch1.isStageUnlocked(ChapterOneStage.UPSTAIRS_HALLWAY)) {
                        "Solve the Dining Room table mishap and retrieve the plates first to unlock the Upstairs Hallway!"
                    } else null
                    SmartHouseView.LIVING_HEARTH -> null
                }
                if (blockedReason != null) {
                    return@update state.copy(
                        storyBannerText = blockedReason,
                        activeOverlay = ActiveOverlay.MessageCard(
                            title = "Not Yet Unlocked in Chapter 1",
                            body = blockedReason,
                            badge = "Story Progression"
                        )
                    )
                }
            }
            state.copy(
                smartHouseState = state.smartHouseState.copy(activeView = view),
                hintTargetHotspotId = null,
                storyBannerText = when (view) {
                    SmartHouseView.GREAT_ROOM -> if (state.gameMode == GameMode.STORY) {
                        "Dining Room — watch out for that Large Red Button beside the table!"
                    } else {
                        "You're in the Sterling Great Room—kitchen island on the left, bay-window dining nook in the center, and leather sectional on the right."
                    }
                    SmartHouseView.KITCHEN_PANTRY -> "You're in the Sterling Kitchen—warm lantern light spills near the narrow wooden pantry door!"
                    SmartHouseView.LIVING_HEARTH -> "You're in the Double-Height Living Room—snowy mountain pines rise outside beside the stone hearth and loft!"
                    SmartHouseView.UPSTAIRS_HALLWAY -> "You're in the Upstairs Hallway—three mysterious wall switches sit beside the dark ceiling hatch."
                }
            )
        }
        persistProgress()
    }

    fun selectKidsWingSubRoom(subRoom: KidsWingSubRoom) {
        _uiState.update { state ->
            state.copy(
                kidsWingSubRoom = subRoom,
                storyBannerText = when (subRoom) {
                    KidsWingSubRoom.AURORA_LAB -> "Inside the Aurora & Marine Science Room—glowing flasks, dual monitors, northern lights overhead, and the secret crawl tunnel on the right!"
                    KidsWingSubRoom.STARRY_NEST -> "Through the 25-foot crawl tunnel lies the Starry Constellation Nest—padded walls, giant round star-pillow nest, and glowing constellations overhead!"
                    KidsWingSubRoom.OCEAN_BATHROOM -> "Inside the Bioluminescent Ocean Jack-and-Jill Bathroom—glowing jellyfish chandeliers, coral tub, and neon octopus rug connecting both bedrooms!"
                }
            )
        }
    }

    fun dismissOverlay() {
        _uiState.update { state ->
            val updatedHistory = archiveOverlayDialogue(
                history = state.dialogueHistory,
                overlay = state.activeOverlay,
                roomTitle = state.currentRoom.title
            )
            state.copy(
                dialogueHistory = updatedHistory,
                dialogueMinimized = false,
                activeOverlay = ActiveOverlay.None,
                mudroomState = state.mudroomState.copy(isFlooding = false)
            )
        }
        persistProgress()
    }

    fun openJournal() {
        _uiState.update { it.copy(activeOverlay = ActiveOverlay.JournalModal) }
    }

    fun openMap() {
        _uiState.update { it.copy(activeOverlay = ActiveOverlay.MapModal) }
    }

    fun openContraptionInspection() {
        _uiState.update { it.copy(activeOverlay = ActiveOverlay.ContraptionInspectionModal) }
    }

    fun setQuarkEnergyPreview(charged: Boolean) {
        _uiState.update { it.copy(quarkEnergyPreviewOverride = charged) }
    }

    fun setGateOpenPreview(open: Boolean) {
        _uiState.update { it.copy(gateOpenPreviewOverride = open) }
    }

    fun selectGroceryAisle(aisle: GeneralGroceryAisle) {
        _uiState.update { state ->
            state.copy(
                mercantileCarouselSpun = true,
                mercantileSelectedAisle = aisle,
                mercantileSpinNonce = state.mercantileSpinNonce + 1,
                storyBannerText = "CLACK-WHIRRR! Aisle Control engaged [${aisle.label}]: ${aisle.summary}",
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
    }

    fun completeMudroomFloodSequence() {
        _uiState.update { state ->
            if (state.mudroomState.isFlooding) {
                state.copy(mudroomState = state.mudroomState.copy(isFlooding = false))
            } else {
                state
            }
        }
    }

    // --- Whistle-Stop Express Dining Mini-Game ---
    fun openWhistleStopExpress(resetOrder: Boolean = false) {
        _uiState.update { state ->
            val cur = state.whistleStopExpress
            val savedHigh = maxOf(cur.highScore, highScoreStore.getHighScore())
            val needsFresh = resetOrder || cur.isOrderComplete
            val nextExpress = if (needsFresh) {
                val nextOrderNum = if (cur.orderCounted || cur.isOrderComplete) {
                    cur.ordersCompleted + 1
                } else {
                    cur.currentOrderNumber
                }
                val cycle = expressOrderCycle++
                val targets = WhistleStopExpressState.generateOrderDishes(
                    orderNumber = nextOrderNum,
                    seed = cycle
                )
                val multText = String.format(
                    Locale.US,
                    "%.2fx",
                    WhistleStopExpressState.speedMultiplierFor(cur.ordersCompleted)
                )
                WhistleStopExpressState(
                    isActive = true,
                    speed = cur.speed,
                    currentOrderNumber = nextOrderNum,
                    ordersCompleted = cur.ordersCompleted,
                    highScore = savedHigh,
                    isNewHighScore = false,
                    orderCounted = false,
                    targetDishes = targets,
                    collectedDishes = emptySet(),
                    emptyPlatesRemaining = 3,
                    emptyPlatesReturned = 0,
                    selectedPlateFromTray = false,
                    cars = WhistleStopExpressState.carsForOrder(targets, cycle),
                    rewardClaimed = cur.rewardClaimed,
                    lastFeedback = "Order #$nextOrderNum (${targets.size} dishes • $multText speed)! Tap matching golden cloches & return 3 empty plates!"
                )
            } else {
                cur.copy(isActive = true, highScore = savedHigh)
            }
            state.copy(
                whistleStopExpress = nextExpress,
                activeOverlay = ActiveOverlay.None,
                storyBannerText = nextExpress.lastFeedback,
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
    }

    fun resetWhistleStopRun() {
        _uiState.update { state ->
            val cur = state.whistleStopExpress
            val savedHigh = maxOf(cur.highScore, highScoreStore.getHighScore())
            val cycle = expressOrderCycle++
            val targets = WhistleStopExpressState.generateOrderDishes(
                orderNumber = 1,
                seed = cycle
            )
            val feedback = "New Run! Order #1 (${targets.size} dishes • 1.00x speed) — Best record: $savedHigh."
            state.copy(
                whistleStopExpress = WhistleStopExpressState(
                    isActive = true,
                    speed = cur.speed,
                    currentOrderNumber = 1,
                    ordersCompleted = 0,
                    highScore = savedHigh,
                    isNewHighScore = false,
                    orderCounted = false,
                    targetDishes = targets,
                    collectedDishes = emptySet(),
                    emptyPlatesRemaining = 3,
                    emptyPlatesReturned = 0,
                    selectedPlateFromTray = false,
                    cars = WhistleStopExpressState.carsForOrder(targets, cycle),
                    rewardClaimed = cur.rewardClaimed,
                    lastFeedback = feedback
                ),
                storyBannerText = feedback,
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
    }

    fun closeWhistleStopExpress() {
        _uiState.update { state ->
            state.copy(
                whistleStopExpress = state.whistleStopExpress.copy(
                    isActive = false,
                    selectedPlateFromTray = false
                )
            )
        }
    }

    fun toggleWhistleStopSpeed() {
        _uiState.update { state ->
            val cur = state.whistleStopExpress
            val nextSpeed = if (cur.speed == ExpressSpeed.LOCAL_EXPRESS) {
                ExpressSpeed.BULLET_TRAIN
            } else {
                ExpressSpeed.LOCAL_EXPRESS
            }
            state.copy(
                whistleStopExpress = cur.copy(
                    speed = nextSpeed,
                    lastFeedback = "Track speed switched to ${nextSpeed.label}!"
                ),
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
    }

    fun toggleExpressPlateSelection() {
        _uiState.update { state ->
            val cur = state.whistleStopExpress
            if (cur.emptyPlatesRemaining <= 0) return@update state
            val armed = !cur.selectedPlateFromTray
            state.copy(
                whistleStopExpress = cur.copy(
                    selectedPlateFromTray = armed,
                    lastFeedback = if (armed) {
                        "Holding an empty plate—tap or drag onto any outbound Return flatcar heading back to the kitchen!"
                    } else {
                        "Empty plate set back on the tray."
                    }
                )
            )
        }
    }

    fun tapExpressTrainCar(carId: String, normX: Float, normY: Float) {
        val state = _uiState.value
        val cur = state.whistleStopExpress
        val car = cur.cars.firstOrNull { it.id == carId } ?: return

        if (car.isOutboundFlatcar) {
            loadEmptyPlateOntoFlatcar(carId)
            return
        }

        val dish = car.dish ?: return
        val isNeeded = dish in cur.targetDishes && dish !in cur.collectedDishes
        if (isNeeded) {
            val updatedCollected = cur.collectedDishes + dish
            val updatedCars = cur.cars.map { if (it.id == carId) it.copy(clocheLifted = true) else it }
            val flying = ExpressFlyingDish(
                id = nextExpressFxId++,
                dish = dish,
                startNormX = normX,
                startNormY = normY
            )
            val prelim = cur.copy(
                collectedDishes = updatedCollected,
                cars = updatedCars,
                flyingDish = flying,
                lastFeedback = "Ding! ${dish.label} (${dish.region.label}) glides right onto your table tray!"
            )
            applyExpressCompletionCheck(prelim)
        } else {
            val puff = ExpressSteamPuff(
                id = nextExpressFxId++,
                normX = normX,
                normY = normY
            )
            val msg = if (dish in cur.collectedDishes) {
                "Pffft! You already collected ${dish.label}—the train puffs steam and rolls on!"
            } else {
                "Pffft! ${dish.label} isn't on this Order Ticket—soft steam puffs as the car rolls on!"
            }
            _uiState.update {
                it.copy(
                    whistleStopExpress = cur.copy(
                        steamPuff = puff,
                        lastFeedback = msg
                    ),
                    storyBannerText = msg
                )
            }
        }
    }

    fun loadEmptyPlateOntoFlatcar(carId: String) {
        val state = _uiState.value
        val cur = state.whistleStopExpress
        val car = cur.cars.firstOrNull { it.id == carId && it.isOutboundFlatcar } ?: return

        if (cur.emptyPlatesRemaining <= 0) {
            _uiState.update {
                it.copy(
                    whistleStopExpress = cur.copy(
                        selectedPlateFromTray = false,
                        lastFeedback = "All 3 empty plates are already riding back to the kitchen!"
                    )
                )
            }
            return
        }

        if (car.plateLoaded) {
            _uiState.update {
                it.copy(
                    whistleStopExpress = cur.copy(
                        lastFeedback = "That return flatcar already carries a dish—pick another open Return flatcar!"
                    )
                )
            }
            return
        }

        val nextReturned = (cur.emptyPlatesReturned + 1).coerceAtMost(3)
        val nextRemaining = (cur.emptyPlatesRemaining - 1).coerceAtLeast(0)
        val updatedCars = cur.cars.map { if (it.id == carId) it.copy(plateLoaded = true) else it }
        val prelim = cur.copy(
            emptyPlatesRemaining = nextRemaining,
            emptyPlatesReturned = nextReturned,
            selectedPlateFromTray = false,
            cars = updatedCars,
            lastFeedback = "Clink! Empty plate loaded onto the ${car.region.label} return flatcar ($nextReturned/3 returned)!"
        )
        applyExpressCompletionCheck(prelim)
    }

    private fun applyExpressCompletionCheck(updatedExpress: WhistleStopExpressState) {
        _uiState.update { state ->
            val justCompletedOrder = updatedExpress.isOrderComplete && !updatedExpress.orderCounted
            if (justCompletedOrder) {
                val nextCompleted = updatedExpress.ordersCompleted + 1
                val previousHigh = maxOf(updatedExpress.highScore, highScoreStore.getHighScore())
                val beatRecord = nextCompleted > previousHigh
                val nextHighScore = maxOf(previousHigh, nextCompleted)
                if (beatRecord) {
                    highScoreStore.saveHighScore(nextHighScore)
                }

                val grantFirstBonus = !updatedExpress.rewardClaimed
                val boostedEnergy = if (grantFirstBonus) {
                    (state.quarkEnergy + 20).coerceAtMost(100)
                } else {
                    state.quarkEnergy
                }
                val nextMultText = String.format(
                    Locale.US,
                    "%.2fx",
                    WhistleStopExpressState.speedMultiplierFor(nextCompleted)
                )
                val recordBanner = if (beatRecord) " NEW HIGH SCORE: $nextHighScore!" else ""
                val rewardMsg = if (grantFirstBonus) {
                    "Order #${updatedExpress.currentOrderNumber} Complete! +20 Quark Energy ($boostedEnergy%) & Dessert World Clue Token unlocked!$recordBanner"
                } else {
                    "Order #${updatedExpress.currentOrderNumber} Complete! Trains accelerating to $nextMultText!$recordBanner"
                }

                val finalExpress = updatedExpress.copy(
                    ordersCompleted = nextCompleted,
                    highScore = nextHighScore,
                    isNewHighScore = beatRecord,
                    orderCounted = true,
                    rewardClaimed = true,
                    lastFeedback = rewardMsg
                )
                val journalBonus = if (!state.dessertWorldClueUnlocked) {
                    state.journal + JournalEntry(
                        title = "Whistle-Stop Express: Dessert World Clue Token!",
                        body = "International dishes collected and 3 empty plates returned on Walt & Sylvie's trains! Quark's energy surged +20 and Sylvie slipped you a golden Dessert World Clue Token from beside the chocolate fountain!",
                        roomTitle = "The Whistle-Stop World Kitchen"
                    )
                } else {
                    state.journal
                }
                val updatedStamps = state.unlockedPassportStamps + PassportStampId.WHISTLE_STOP_EXPRESS
                val updatedBadges = evaluatePassportBadges(updatedStamps, state.unlockedPassportBadges)
                val newStamp = PassportStampId.WHISTLE_STOP_EXPRESS !in state.unlockedPassportStamps
                val newBadge = (updatedBadges - state.unlockedPassportBadges).firstOrNull()
                val unlockToast = when {
                    newBadge != null -> "Passport Badge Unlocked: ${newBadge.iconEmoji} ${newBadge.title}!"
                    newStamp -> "Passport Stamp Earned: ${PassportStampId.WHISTLE_STOP_EXPRESS.iconEmoji} ${PassportStampId.WHISTLE_STOP_EXPRESS.title}!"
                    else -> state.passportUnlockBanner
                }
                state.copy(
                    quarkEnergy = boostedEnergy,
                    dessertWorldClueUnlocked = true,
                    whistleStopExpress = finalExpress,
                    unlockedPassportStamps = updatedStamps,
                    unlockedPassportBadges = updatedBadges,
                    passportUnlockBanner = unlockToast,
                    storyBannerText = rewardMsg,
                    journal = journalBonus,
                    lastSoundEvent = nextSound(SoundEffectType.VICTORY)
                )
            } else {
                state.copy(
                    whistleStopExpress = updatedExpress,
                    storyBannerText = updatedExpress.lastFeedback,
                    lastSoundEvent = nextSound(SoundEffectType.CHIME)
                )
            }
        }
        persistProgress()
    }

    fun navigateToSterlingRoom(
        roomId: RoomId,
        smartHouseView: SmartHouseView? = null,
        kidsWingSubRoom: KidsWingSubRoom? = null
    ) {
        val destination = FaradayStoryData.roomFor(roomId)
        _uiState.update { state ->
            val updatedSmartHouse = if (smartHouseView != null) {
                state.smartHouseState.copy(activeView = smartHouseView)
            } else {
                state.smartHouseState
            }
            val updatedKidsSub = kidsWingSubRoom ?: state.kidsWingSubRoom
            val banner = when {
                roomId == RoomId.SMART_HOUSE && smartHouseView == SmartHouseView.LIVING_HEARTH ->
                    "You're in the Sterling Living Room—snowy mountain pines rise outside beside the river-stone hearth and upstairs loft!"
                roomId == RoomId.SMART_HOUSE && smartHouseView == SmartHouseView.KITCHEN_PANTRY ->
                    "You're in the Sterling Kitchen—warm lantern light spills from the glowing rotating wooden pantry!"
                roomId == RoomId.SMART_HOUSE && smartHouseView == SmartHouseView.GREAT_ROOM ->
                    "You're in the Sterling Great Room—kitchen island, bay-window dining nook, and leather sectional."
                roomId == RoomId.KIDS_WING && kidsWingSubRoom == KidsWingSubRoom.OCEAN_BATHROOM ->
                    "Inside the Sterling Bathroom—bioluminescent ocean tilework, glowing jellyfish chandeliers, and bubble vanity!"
                roomId == RoomId.KIDS_WING && kidsWingSubRoom == KidsWingSubRoom.STARRY_NEST ->
                    "Inside the Starry Constellation Nest—giant star pillows and glowing constellations overhead!"
                roomId == RoomId.KIDS_WING && kidsWingSubRoom == KidsWingSubRoom.AURORA_LAB ->
                    "Inside the Aurora & Marine Science Room—glowing flasks, dual monitors, and northern lights overhead!"
                else -> destination.introStory
            }
            state.copy(
                screenMode = ScreenMode.PLAYING,
                currentRoomId = roomId,
                unlockedRooms = RoomId.entries.toSet(),
                visitedRooms = state.visitedRooms + roomId,
                viewingBuildingExterior = false,
                selectedItemId = null,
                hintTargetHotspotId = null,
                gateOpenPreviewOverride = null,
                smartHouseState = updatedSmartHouse,
                kidsWingSubRoom = updatedKidsSub,
                storyBannerText = banner,
                activeOverlay = ActiveOverlay.None,
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
        persistProgress()
    }

    fun checkFluffForHint() {
        val state = _uiState.value
        val isChapterOneSpoilerFree = state.gameMode == GameMode.STORY && !state.fluffRescued
        val (hint, targetHotspotId) = if (isChapterOneSpoilerFree) {
            ChapterOneEngine.storyHintAndTarget(state)
        } else {
            buildContextualHint(state) to resolveHintTargetHotspotId(state)
        }
        _uiState.update {
            it.copy(
                hintsUsed = it.hintsUsed + 1,
                hintTargetHotspotId = targetHotspotId,
                activeOverlay = ActiveOverlay.FluffHintModal(
                    hint = hint,
                    fluffMood = if (isChapterOneSpoilerFree) "Chapter 1 Tip" else state.fluffMood,
                    fluffRescued = state.fluffRescued
                )
            )
        }
    }

    fun selectOrInspectInventoryItem(itemId: ItemId) {
        val state = _uiState.value
        val item = FaradayStoryData.items[itemId] ?: return
        if (itemId == ItemId.SMART_HOUSE_MANUAL && (state.gameMode == GameMode.STORY || state.chapterOneState.notebookFound)) {
            _uiState.update {
                it.copy(
                    selectedItemId = null,
                    activeOverlay = ActiveOverlay.LabNotebookModal,
                    lastSoundEvent = nextSound(SoundEffectType.CHIME)
                )
            }
            return
        }
        if (item.clueText != null) {
            _uiState.update {
                it.copy(
                    selectedItemId = null,
                    activeOverlay = ActiveOverlay.ItemInspectModal(item)
                )
            }
        } else {
            val newSelected = if (state.selectedItemId == itemId) null else itemId
            _uiState.update {
                it.copy(
                    selectedItemId = newSelected,
                    storyBannerText = if (newSelected != null) {
                        "Holding ${item.name}! Tap the matching spot in the room to use it."
                    } else {
                        it.currentRoom.introStory
                    }
                )
            }
        }
    }

    fun onHotspotTapped(hotspot: Hotspot) {
        try {
        _uiState.update { current ->
            val archived = archiveOverlayDialogue(
                history = current.dialogueHistory,
                overlay = current.activeOverlay,
                roomTitle = current.currentRoom.title
            )
            current.copy(
                dialogueHistory = archived,
                dialogueMinimized = false,
                hintTargetHotspotId = if (current.hintTargetHotspotId == hotspot.id) null else current.hintTargetHotspotId
            )
        }
        val state = _uiState.value
        val room = state.currentRoom

        when (val kind = hotspot.kind) {
            is HotspotKind.SceneTransition -> {
                val dest = FaradayStoryData.roomFor(kind.targetRoomId)
                _uiState.update {
                    it.copy(
                        currentRoomId = kind.targetRoomId,
                        unlockedRooms = RoomId.entries.toSet(),
                        visitedRooms = it.visitedRooms + kind.targetRoomId,
                        viewingBuildingExterior = false,
                        selectedItemId = null,
                        hintTargetHotspotId = null,
                        storyBannerText = dest.introStory,
                        activeOverlay = ActiveOverlay.None,
                        lastSoundEvent = nextSound(SoundEffectType.CHIME)
                    )
                }
            }

            is HotspotKind.EnterBuildingInterior -> {
                enterBuildingInterior()
            }

            is HotspotKind.MudroomPickup -> {
                collectMudroomItem(kind.itemId)
            }

            is HotspotKind.MudroomDropTarget -> {
                val selected = state.mudroomState.selectedItem
                if (selected != null) {
                    dropMudroomItemOnZone(selected, kind.zone)
                } else if (state.mudroomState.trayItems.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            storyBannerText = "Drag an item from your bottom tray up onto the ${kind.zone.label}—or tap an item in your tray first!"
                        )
                    }
                } else if (!state.mudroomState.allTasksComplete) {
                    _uiState.update {
                        it.copy(
                            storyBannerText = "Look around the mudroom to pick up scattered winter gear first, then drag each piece onto the ${kind.zone.label}!"
                        )
                    }
                }
            }

            is HotspotKind.MudroomAction -> {
                handleMudroomAction(kind.actionType)
            }

            is HotspotKind.SmartHouseAction -> {
                handleSmartHouseAction(hotspot, kind.actionType)
            }

            is HotspotKind.GravyTrainAction -> {
                handleGravyTrainAction(kind.actionType)
            }

            is HotspotKind.KidsWingAction -> {
                handleKidsWingAction(hotspot, kind.actionType)
            }

            is HotspotKind.ApothecaryAction -> {
                handleApothecaryAction(hotspot, kind.actionType)
            }

            is HotspotKind.MercantileAction -> {
                handleMercantileAction(hotspot, kind.actionType)
            }

            is HotspotKind.ChapterOneAction -> {
                _uiState.update { cur ->
                    ChapterOneEngine.handleAction(cur, kind.actionType, ::nextSound)
                }
            }

            is HotspotKind.InspectLore -> {
                val houseGame = when (hotspot.id) {
                    "sledding_runner_sled" -> HouseMiniGameType.SLEDDING_RUN
                    "kids_starry_dome" -> HouseMiniGameType.CONSTELLATION_CONNECT
                    "apothecary_herb_shelves" -> HouseMiniGameType.APOTHECARY_BREW
                    "academy_moon_lab", "academy_main_hall", "academy_water_tower" -> HouseMiniGameType.MOON_LAB_CONTRAPTIONS
                    else -> null
                }
                val badgeText = when {
                    houseGame == null -> "Faraday Falls Field Note"
                    houseGame.isTownGame -> "Town Mini-Game"
                    else -> "Cozy House Mini-Game"
                }
                _uiState.update {
                    it.copy(
                        inspectedHotspots = it.inspectedHotspots + hotspot.id,
                        storyBannerText = kind.story,
                        activeOverlay = ActiveOverlay.MessageCard(
                            title = kind.title,
                            body = kind.story,
                            badge = badgeText,
                            launchMiniGame = houseGame,
                            launchMiniGameLabel = houseGame?.shortCta
                        )
                    )
                }
            }

            is HotspotKind.RescueFluff -> {
                if (state.fluffRescued) {
                    _uiState.update {
                        it.copy(
                            storyBannerText = kind.afterFoundMessage,
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = "Fluff in Your Coat Pocket",
                                body = kind.afterFoundMessage,
                                badge = state.fluffMood
                            )
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            fluffRescued = true,
                            inspectedHotspots = it.inspectedHotspots + hotspot.id,
                            storyBannerText = kind.discoveryStory,
                            journal = it.journal + JournalEntry(
                                title = kind.discoveryTitle,
                                body = kind.discoveryStory,
                                roomTitle = room.title
                            ),
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = kind.discoveryTitle,
                                body = kind.discoveryStory,
                                badge = "Pocket Contraband Acquired!"
                            )
                        )
                    }
                }
            }

            is HotspotKind.FindItem -> {
                val alreadyFound = kind.itemId in state.inventory || kind.itemId in state.usedItems
                if (alreadyFound) {
                    val item = FaradayStoryData.items[kind.itemId]
                    _uiState.update {
                        it.copy(
                            storyBannerText = kind.afterFoundMessage,
                            activeOverlay = if (item?.clueText != null) {
                                ActiveOverlay.ItemInspectModal(item)
                            } else {
                                ActiveOverlay.MessageCard(
                                    title = hotspot.label,
                                    body = kind.afterFoundMessage
                                )
                            }
                        )
                    }
                } else {
                    val item = FaradayStoryData.items[kind.itemId]!!
                    _uiState.update {
                        it.copy(
                            inventory = it.inventory + kind.itemId,
                            inspectedHotspots = it.inspectedHotspots + hotspot.id,
                            storyBannerText = kind.discoveryStory,
                            journal = it.journal + JournalEntry(
                                title = kind.discoveryTitle,
                                body = item.clueText ?: kind.discoveryStory,
                                roomTitle = room.title
                            ),
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = kind.discoveryTitle,
                                body = kind.discoveryStory,
                                badge = "Added to Coat Pocket",
                                itemUnlocked = item
                            )
                        )
                    }
                }
            }

            is HotspotKind.StoryCharacter -> {
                if (kind.choiceId in state.choicesMade) {
                    val chosen = state.choicesMade[kind.choiceId]!!
                    _uiState.update {
                        it.copy(
                            storyBannerText = kind.afterChoiceMessage,
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = hotspot.label,
                                body = "${kind.afterChoiceMessage}\n\nYour choice: ${chosen.label} (${chosen.cheerTag})",
                                badge = chosen.cheerTag
                            )
                        )
                    }
                } else {
                    val event = FaradayStoryData.choices[kind.choiceId] ?: return
                    _uiState.update {
                        it.copy(
                            inspectedHotspots = it.inspectedHotspots + hotspot.id,
                            activeOverlay = ActiveOverlay.StoryChoiceModal(event)
                        )
                    }
                }
            }

            is HotspotKind.UseItemOrPuzzle -> {
                if (kind.puzzleType in state.solvedPuzzles) {
                    _uiState.update {
                        it.copy(
                            storyBannerText = kind.solvedMessage,
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = "${hotspot.label} Calibrated!",
                                body = kind.solvedMessage,
                                badge = "Solved"
                            )
                        )
                    }
                    return
                }

                if (kind.requiresFluff && !state.fluffRescued) {
                    _uiState.update {
                        it.copy(
                            storyBannerText = kind.missingFluffPrompt,
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = hotspot.label,
                                body = kind.missingFluffPrompt,
                                badge = "Look Outside First!"
                            )
                        )
                    }
                    return
                }

                if (kind.puzzleType == PuzzleType.TRAIN_CHIMES && !state.gravyTrainMealState.allMealsServed) {
                    val meal = state.gravyTrainMealState
                    val prompt = when {
                        !meal.kidsMealComplete && !meal.finnMealComplete ->
                            "Wait—everybody's starving first! Tap the passing Tuscan Pasta Train in front to pick dishes for Ayla & Zoey, then visit the General Pickup Track Ends in the upper-left for Finn's global platter!"
                        !meal.kidsMealComplete ->
                            "Finn's global platter is loaded, but the girls are still hungry! Tap the passing Tuscan Pasta Train to lift warming domes for Ayla's Classic Spaghetti and Zoey's 3-pasta flight!"
                        else ->
                            "Ayla and Zoey are happily slurping pasta, but Finn's plate is still empty! Stroll up to the General Pickup Track Ends in the upper-left to pick Street Tacos, Sushi, and Shepherd's Pie for Finn!"
                    }
                    _uiState.update {
                        it.copy(
                            storyBannerText = prompt,
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = "Serve Dinner First!",
                                body = prompt,
                                badge = "Gravy Train Service"
                            )
                        )
                    }
                    return
                }

                val placedSoFar = state.placedItemsByHotspot[hotspot.id].orEmpty()
                val remainingRequired = kind.requiredItems.filterNot { it in placedSoFar }

                if (remainingRequired.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            selectedItemId = null,
                            activeOverlay = ActiveOverlay.PuzzleModal(kind.puzzleType)
                        )
                    }
                    return
                }

                val equipped = state.selectedItemId
                if (equipped != null && equipped in remainingRequired) {
                    placeItemOnHotspot(hotspot, kind, equipped)
                } else {
                    val ownedNeeded = remainingRequired.firstOrNull { it in state.inventory }
                    if (ownedNeeded != null) {
                        val itemName = FaradayStoryData.items[ownedNeeded]?.name ?: "item"
                        val body = if (equipped != null) {
                            val wrongName = FaradayStoryData.items[equipped]?.name ?: "that item"
                            "$wrongName doesn't quite fit here—but your $itemName looks like a perfect match!"
                        } else {
                            "${kind.missingItemPrompt}\n\nYou already have the $itemName ready in your pocket!"
                        }
                        _uiState.update {
                            it.copy(
                                storyBannerText = body,
                                activeOverlay = ActiveOverlay.MessageCard(
                                    title = hotspot.label,
                                    body = body,
                                    badge = "Ready to Use",
                                    quickUseItemId = ownedNeeded,
                                    quickUseHotspotId = hotspot.id
                                )
                            )
                        }
                    } else {
                        val body = if (equipped != null) {
                            val wrongName = FaradayStoryData.items[equipped]?.name ?: "That item"
                            "$wrongName doesn't belong here. ${kind.missingItemPrompt}"
                        } else {
                            kind.missingItemPrompt
                        }
                        _uiState.update {
                            it.copy(
                                storyBannerText = body,
                                activeOverlay = ActiveOverlay.MessageCard(
                                    title = hotspot.label,
                                    body = body,
                                    badge = "Needs Item"
                                )
                            )
                        }
                    }
                }
            }
        }
        } finally {
            if (_uiState.value.screenMode != ScreenMode.TITLE) {
                persistProgress()
            }
        }
    }

    fun selectMudroomTrayItem(itemId: MudroomItemId) {
        val mud = _uiState.value.mudroomState
        if (itemId !in mud.collectedItems || itemId in mud.placedItems) return
        val nextSelected = if (mud.selectedItem == itemId) null else itemId
        _uiState.update {
            it.copy(
                mudroomState = mud.copy(selectedItem = nextSelected),
                storyBannerText = if (nextSelected != null) {
                    "Holding ${nextSelected.displayName}! Drag it onto the ${nextSelected.targetZone.label} (or tap the zone)."
                } else {
                    "Search the mudroom for scattered gear and drag each item from your tray to its proper spot!"
                }
            )
        }
    }

    private fun collectMudroomItem(itemId: MudroomItemId) {
        val mud = _uiState.value.mudroomState
        if (itemId in mud.collectedItems || itemId in mud.placedItems) return
        val updated = mud.copy(
            collectedItems = mud.collectedItems + itemId,
            selectedItem = itemId,
            isFlooding = false
        )
        _uiState.update {
            it.copy(
                mudroomState = updated,
                lastSoundEvent = nextSound(SoundEffectType.CHIME),
                storyBannerText = "Found ${itemId.displayName}! Drag it from your tray onto the ${itemId.targetZone.label}—or keep searching for more gear!"
            )
        }
    }

    fun dropMudroomItemOnZone(itemId: MudroomItemId, zone: MudroomDropZone) {
        val mud = _uiState.value.mudroomState
        if (itemId !in mud.collectedItems || itemId in mud.placedItems) return

        if (itemId.targetZone != zone) {
            val tip = when (itemId.targetZone) {
                MudroomDropZone.COAT_HOOKS -> "Oops! ${itemId.displayName} belongs hanging up on the Brass Coat Hooks—not the ${zone.label}!"
                MudroomDropZone.CUBBY_BASKETS -> "Oops! ${itemId.displayName} belongs tucked into the Upper Cubby Baskets—not the ${zone.label}!"
                MudroomDropZone.FLOOR_TILES -> "Oops! ${itemId.displayName} must be lined up on the Tiled Floor Sensors—not the ${zone.label}!"
            }
            _uiState.update {
                it.copy(
                    mudroomState = mud.copy(selectedItem = itemId),
                    storyBannerText = tip
                )
            }
            return
        }

        val updatedPlaced = mud.placedItems + itemId
        val remainingInTray = MudroomItemId.entries.firstOrNull { it in mud.collectedItems && it !in updatedPlaced }
        val updated = mud.copy(
            placedItems = updatedPlaced,
            selectedItem = remainingInTray,
            isFlooding = false
        )
        val count = updatedPlaced.size
        val total = MudroomItemId.entries.size
        val banner = if (updated.allTasksComplete) {
            "Sparkling clean! All $total items organized—coats hung, mittens & scarf boxed, and boots lined up on the floor sensors. Press HOUSE LIGHTS / SYSTEM START!"
        } else {
            val verb = when (zone) {
                MudroomDropZone.COAT_HOOKS -> "Hung ${itemId.displayName} neatly on the Brass Coat Hooks"
                MudroomDropZone.CUBBY_BASKETS -> "Tucked ${itemId.displayName} into the Upper Cubby Baskets"
                MudroomDropZone.FLOOR_TILES -> "Lined up ${itemId.displayName} cleanly on the Tiled Floor"
            }
            "$verb! ($count/$total organized)"
        }
        _uiState.update {
            it.copy(
                mudroomState = updated,
                hintTargetHotspotId = null,
                lastSoundEvent = nextSound(if (updated.allTasksComplete) SoundEffectType.VICTORY else SoundEffectType.CHIME),
                storyBannerText = banner
            )
        }
        persistProgress()
    }

    fun dropInventoryItemOnHotspot(itemId: ItemId, hotspotId: String) {
        val state = _uiState.value
        if (itemId !in state.inventory) return
        val hotspot = state.currentRoom.hotspots.firstOrNull { it.id == hotspotId } ?: return
        _uiState.update { it.copy(selectedItemId = itemId) }
        onHotspotTapped(hotspot)
    }

    private fun handleMudroomAction(actionType: MudroomActionType) {
        val state = _uiState.value
        val mud = state.mudroomState

        when (actionType) {
            MudroomActionType.ACTIVATE_SYSTEM_BUTTON -> {
                if (mud.systemActivated) {
                    _uiState.update {
                        it.copy(
                            storyBannerText = "The house lights are glowing and the mudroom is spotless—tap the interior doorway to enter the Double-Height Living Room!",
                            lastSoundEvent = nextSound(SoundEffectType.CHIME)
                        )
                    }
                    return
                }

                if (!mud.allTasksComplete) {
                    if (state.gameMode == GameMode.STORY) {
                        // Non-punitive curiosity in Story Mode: playful splash rinse without erasing already-stowed items!
                        _uiState.update {
                            it.copy(
                                mudroomState = mud.copy(
                                    isFlooding = true,
                                    floodSequenceNonce = mud.floodSequenceNonce + 1
                                ),
                                lastSoundEvent = nextSound(SoundEffectType.WATER_SPLASH),
                                storyBannerText = "SPLASH! Water jets rinse the tiles and drain right out — stow the remaining winter gear before pressing again!",
                                activeOverlay = ActiveOverlay.DialogueSequenceModal(
                                    beats = listOf(
                                        DialogueBeat(
                                            speaker = "Realtor · Mudroom Splash!",
                                            badge = "Curiosity Rewarded",
                                            text = "Whoa — good reflexes! A quick splash of water rinsed across the tiles and swirled into the floor grates. Everything you've already stowed stayed safe and dry, so finish putting away the remaining shoes, coats, and gloves and press the switch again!"
                                        )
                                    )
                                )
                            )
                        }
                    } else {
                        // Free Explore / Legacy Flood Gag: Interactive 2.5s Mudroom Flood & Drain Sequence!
                        _uiState.update {
                            it.copy(
                                mudroomState = MudroomState(
                                    collectedItems = emptySet(),
                                    placedItems = emptySet(),
                                    selectedItem = null,
                                    isFlooding = true,
                                    floodSequenceNonce = mud.floodSequenceNonce + 1,
                                    systemActivated = false
                                ),
                                lastSoundEvent = nextSound(SoundEffectType.WATER_SPLASH),
                                storyBannerText = "Flood Warning: Clear Floor Items! Cyan floor jets rise across the tile, then swirl down into the left and right grates!",
                                activeOverlay = ActiveOverlay.MessageCard(
                                    title = "Flood Warning: Clear Floor Items!",
                                    body = "Oops! Now everything is wet. Pick up first!\n\n(The raised entry threshold kept the water contained while it swirled down the left and right floor grates—clear all coats, accessories, and boots off the floor before tapping the wall tablet!)",
                                    badge = "Flood & Drain Sequence"
                                )
                            )
                        }
                    }
                } else if (state.gameMode == GameMode.STORY) {
                    // Story Mode Win: Trigger wash-and-drain animation + canonical 3-beat manuscript dialogue + unlock Living Room!
                    _uiState.update { cur ->
                        val nextManual = if (cur.chapterOneState.organizedManual.any { it.id == "m_mudroom" }) {
                            cur.chapterOneState.organizedManual
                        } else {
                            cur.chapterOneState.organizedManual + OrganizedManualEntry(
                                id = "m_mudroom",
                                room = "Mudroom",
                                controlName = "Self-Cleaning Floor Switch",
                                instruction = "Hang coats, stow gloves/scarf, and line up boots first — then press the switch to wash snowmelt cleanly down the floor drains.",
                                category = ManualEntryCategory.PRACTICAL
                            )
                        }
                        val nextCh1 = cur.chapterOneState.copy(
                            mudroomCleaned = true,
                            stage = if (cur.chapterOneState.stage.ordinal < ChapterOneStage.LIVING_ROOM.ordinal) {
                                ChapterOneStage.LIVING_ROOM
                            } else cur.chapterOneState.stage,
                            organizedManual = nextManual
                        )
                        cur.copy(
                            chapterOneState = nextCh1,
                            mudroomState = mud.copy(
                                systemActivated = true,
                                isFlooding = true,
                                floodSequenceNonce = mud.floodSequenceNonce + 1
                            ),
                            solvedPuzzles = cur.solvedPuzzles + PuzzleType.MUDROOM_SYSTEM,
                            unlockedRooms = cur.unlockedRooms + RoomId.SMART_HOUSE,
                            lastSoundEvent = nextSound(SoundEffectType.VICTORY),
                            storyBannerText = "Realtor: \"Oh. I guess that's what they meant by 'mudless mudroom.'\" — Living Room unlocked!",
                            journal = cur.journal + JournalEntry(
                                title = "The Mudless Mudroom",
                                body = "With shoes, coats, and gloves tucked away, water washed neatly across the mudroom tiles and drained cleanly away!",
                                roomTitle = state.currentRoom.title
                            ),
                            activeOverlay = ActiveOverlay.DialogueSequenceModal(
                                beats = listOf(
                                    DialogueBeat(
                                        speaker = "Realtor",
                                        badge = "Chapter 1 · Mudless Mudroom",
                                        text = "\"Oh. I guess that's what they meant by 'mudless mudroom.'\""
                                    ),
                                    DialogueBeat(
                                        speaker = "Zoey",
                                        badge = "Mudroom Cleared!",
                                        text = "\"Can I keep investigating? For science?\""
                                    ),
                                    DialogueBeat(
                                        speaker = "Lyra",
                                        badge = "Living Room Unlocked!",
                                        text = "\"For science.\"",
                                        ctaLabel = "Step Into Living Room →",
                                        ctaAction = "ENTER_LIVING_ROOM"
                                    )
                                )
                            )
                        )
                    }
                } else {
                    // Free Explore Win state: Clean mudroom, safe wash & lights ON!
                    _uiState.update {
                        it.copy(
                            mudroomState = mud.copy(systemActivated = true, isFlooding = false),
                            solvedPuzzles = it.solvedPuzzles + PuzzleType.MUDROOM_SYSTEM,
                            unlockedRooms = it.unlockedRooms + RoomId.SMART_HOUSE,
                            lastSoundEvent = nextSound(SoundEffectType.VICTORY),
                            storyBannerText = "SHHHH—DING! A gentle wave washes the soles of your neatly lined-up boots, the main house lights blaze on, and the interior doorway unlocks!",
                            journal = it.journal + JournalEntry(
                                title = "Survived the Mudless Mudroom!",
                                body = "With coats hung, hats boxed, and boots aligned on the floor sensors, the mudroom safely washed our soles and illuminated the Double-Height Living Room!",
                                roomTitle = state.currentRoom.title
                            ),
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = "House Lights & Auto-Clean Ready!",
                                body = "SHHHH—DING! A sleek wave glides over your neatly lined-up boots and drains silently into the floor grates while the warm main house lights switch on! Tap the interior doorway to step into the Double-Height Living Room!",
                                badge = "Mudless Mudroom Cleared!"
                            )
                        )
                    }
                }
            }

            MudroomActionType.ENTER_LIVING_ROOM -> {
                if (mud.systemActivated) {
                    if (state.gameMode == GameMode.STORY) {
                        _uiState.update { cur ->
                            cur.copy(
                                currentRoomId = RoomId.SMART_HOUSE,
                                visitedRooms = cur.visitedRooms + RoomId.SMART_HOUSE,
                                viewingBuildingExterior = false,
                                smartHouseState = cur.smartHouseState.copy(activeView = SmartHouseView.LIVING_HEARTH),
                                mudroomState = cur.mudroomState.copy(isFlooding = false),
                                activeOverlay = ActiveOverlay.None,
                                hintTargetHotspotId = null,
                                storyBannerText = "Welcome to the Living Room! Admire the tall windows, find the Lab Notebook, and test the fireplace & couch!",
                                lastSoundEvent = nextSound(SoundEffectType.CHIME)
                            )
                        }
                    } else {
                        travelToRoom(RoomId.SMART_HOUSE)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            storyBannerText = "The interior door is still dark behind the raised water-containment bump! Organize the mudroom and press HOUSE LIGHTS / SYSTEM START first.",
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = "Interior Door Locked",
                                body = "The Benevolent Overlord insists on a tidy mudroom before turning on the main house lights! Finish organizing the coats, mittens & hats, and boots, then press HOUSE LIGHTS / SYSTEM START.",
                                badge = "Complete Mudroom First"
                            )
                        )
                    }
                }
            }
        }
    }

    private fun handleSmartHouseAction(hotspot: Hotspot, actionType: SmartHouseActionType) {
        val state = _uiState.value
        val smart = state.smartHouseState
        val room = state.currentRoom

        when (actionType) {
            SmartHouseActionType.PUSH_FIREPLACE_BUTTON -> {
                if (!smart.fireplaceLit) {
                    val litStory = "CLICK—WHOOSH! No matches, no kindling—pushing the brass FIREPLACE button ignites a roaring Christmas blaze in half a second flat! For one strange heartbeat, every bulb dims and flickers as if the whole house is holding its breath, before blazing right back to life."
                    _uiState.update {
                        it.copy(
                            inspectedHotspots = it.inspectedHotspots + hotspot.id + "house_stone_fireplace",
                            smartHouseState = it.smartHouseState.copy(
                                activeView = SmartHouseView.LIVING_HEARTH,
                                fireplaceLit = true,
                                fireplaceFlickerNonce = it.smartHouseState.fireplaceFlickerNonce + 1
                            ),
                            storyBannerText = "WHOOSH! The brass Fireplace Button ignited the stone hearth—did every light in the house just flicker?!",
                            journal = if ("house_fireplace_button" !in it.inspectedHotspots) {
                                it.journal + JournalEntry(
                                    title = "Push-Button Theatrical Hearth",
                                    body = litStory,
                                    roomTitle = room.title
                                )
                            } else it.journal,
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = "Instant Fireplace Ignited!",
                                body = litStory,
                                badge = "Push-Button Hearth"
                            ),
                            lastSoundEvent = nextSound(SoundEffectType.CHIME)
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            smartHouseState = it.smartHouseState.copy(fireplaceLit = false),
                            storyBannerText = "CLICK—pffft! You pushed the brass Fireplace Button to bank the hearth back down—push it anytime to ignite the blaze again!",
                            lastSoundEvent = nextSound(SoundEffectType.CHIME)
                        )
                    }
                }
            }

            SmartHouseActionType.INSPECT_FIREPLACE -> {
                if (!smart.fireplaceLit) {
                    _uiState.update {
                        it.copy(
                            storyBannerText = "The stone hearth is dark and unlit—push the brass FIREPLACE button mounted on the stone pillar just to the left!",
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = "Unlit Stone Fireplace",
                                body = "Dry firewood logs sit neatly stacked inside the cold stone hearth. There are no matches anywhere—look for the glowing brushed-brass FIREPLACE push-button mounted right on the stone pillar to the left!",
                                badge = "Smart-House Control"
                            )
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            inspectedHotspots = it.inspectedHotspots + hotspot.id,
                            storyBannerText = "The stone fireplace crackles warmly—push the brass wall button to toggle it anytime.",
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = "Roaring Instant Hearth",
                                body = "Golden flames dance merrily over the logs now that you pushed the brass Fireplace Button—though you still can't shake the memory of every bulb flickering for half a second when it lit!",
                                badge = "Faraday Falls Field Note"
                            )
                        )
                    }
                }
            }

            SmartHouseActionType.INTERACT_PANTRY -> {
                val keyAlreadyFound = ItemId.BRASS_OVERRIDE_KEY in state.inventory ||
                    ItemId.BRASS_OVERRIDE_KEY in state.usedItems

                if (!smart.pantryOpen) {
                    _uiState.update {
                        it.copy(
                            smartHouseState = it.smartHouseState.copy(
                                activeView = SmartHouseView.KITCHEN_PANTRY,
                                pantryOpen = true
                            ),
                            storyBannerText = if (keyAlreadyFound) {
                                "CLICK—WHIRRR! The wooden pantry swings open, revealing the glowing rotating spice shelves!"
                            } else {
                                "CLICK—WHIRRR! The shut pantry swings open to reveal an endless rotating spice carousel—and something brass is glinting inside! Tap the open pantry to grab it!"
                            },
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = "Pantry Door Opened!",
                                body = "CLICK—WHIRRR! The tall wooden pantry door swings wide open, revealing an impossibly deep rotating spice-jar carousel humming like a dry-cleaner's rack! Tap inside the glowing open shelves to search them.",
                                badge = "Endless Rotating Pantry"
                            ),
                            lastSoundEvent = nextSound(SoundEffectType.CHIME)
                        )
                    }
                } else if (!keyAlreadyFound) {
                    val keyItem = FaradayStoryData.items[ItemId.BRASS_OVERRIDE_KEY]!!
                    val discoveryStory = "Riding right beside rows of glowing spice jars and holiday treats on the rotating shelves is the Brass Override Key for the dining table!"
                    _uiState.update {
                        it.copy(
                            inventory = it.inventory + ItemId.BRASS_OVERRIDE_KEY,
                            inspectedHotspots = it.inspectedHotspots + hotspot.id,
                            storyBannerText = discoveryStory,
                            journal = it.journal + JournalEntry(
                                title = "Found: Brass Override Key!",
                                body = discoveryStory,
                                roomTitle = room.title
                            ),
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = "Found: Brass Override Key!",
                                body = discoveryStory,
                                badge = "Added to Inventory",
                                itemUnlocked = keyItem
                            ),
                            lastSoundEvent = nextSound(SoundEffectType.CHIME)
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            storyBannerText = "Either the previous owner mastered spatial folding, or he borrowed half the neighbor's garage for these rotating shelves!",
                            activeOverlay = ActiveOverlay.MessageCard(
                                title = "Endless Rotating Pantry",
                                body = "The glowing rotating spice carousel hums merrily behind rows of holiday treats. You already grabbed the Brass Override Key—want to play Rotating Pantry Ingredient Dash?",
                                badge = "Cozy House Mini-Game",
                                launchMiniGame = HouseMiniGameType.PANTRY_DASH,
                                launchMiniGameLabel = HouseMiniGameType.PANTRY_DASH.shortCta
                            )
                        )
                    }
                }
            }
        }
    }

    private fun handleGravyTrainAction(actionType: GravyTrainActionType) {
        when (actionType) {
            GravyTrainActionType.SELECT_KIDS_TRAIN_FOOD -> openGravyTrainKidsModal()
            GravyTrainActionType.SELECT_FINN_END_FOOD -> openGravyTrainFinnModal()
            GravyTrainActionType.LAUNCH_EXPRESS -> openWhistleStopExpress()
        }
    }

    private fun handleKidsWingAction(hotspot: Hotspot, actionType: KidsWingActionType) {
        val state = _uiState.value
        val room = state.currentRoom
        when (actionType) {
            KidsWingActionType.TOGGLE_AURORA_BED -> {
                val nextAurora = !state.kidsWingAuroraOn
                val story = if (nextAurora) {
                    "CLICK! Emerald, teal, and violet ribbons of Aurora Borealis ripple across the ceiling above Zoey's rope-suspended bed! 'Like sleeping in a treehouse—except with science!' Zoey grins while giving the taut ropes a gentle bounce."
                } else {
                    "CLICK! The Aurora Borealis projector dims to a soft midnight twinkle over Zoey's swaying rope-suspended bed. Tap again anytime to paint the ceiling in Northern Lights!"
                }
                _uiState.update {
                    it.copy(
                        kidsWingSubRoom = KidsWingSubRoom.AURORA_LAB,
                        kidsWingAuroraOn = nextAurora,
                        inspectedHotspots = it.inspectedHotspots + hotspot.id,
                        storyBannerText = story,
                        lastSoundEvent = nextSound(SoundEffectType.CHIME),
                        activeOverlay = if (hotspot.id !in it.inspectedHotspots) {
                            ActiveOverlay.MessageCard(
                                title = "Zoey's Suspended Bed & Aurora Dome",
                                body = story,
                                badge = "Chapter 3 • Kids' Wing"
                            )
                        } else ActiveOverlay.None
                    )
                }
            }

            KidsWingActionType.CRAWL_SECRET_TUNNEL -> {
                val tunnelStory = "You duck through the padded wooden archway and crawl all twenty-five feet along the softly lit tunnel connecting Zoey's lab to Ayla's room! Halfway through, Lyra's knee brushes a faint shimmer of snowy white fluff beside a warm floor light—and at the far end, Ayla sits beneath a swirling galaxy of golden stars, pointing up and whispering, 'Tars...'"
                val firstVisit = hotspot.id !in state.inspectedHotspots
                val nextSubRoom = if (state.kidsWingSubRoom == KidsWingSubRoom.STARRY_NEST) {
                    KidsWingSubRoom.AURORA_LAB
                } else {
                    KidsWingSubRoom.STARRY_NEST
                }
                _uiState.update {
                    it.copy(
                        kidsWingSubRoom = nextSubRoom,
                        inspectedHotspots = it.inspectedHotspots + hotspot.id,
                        storyBannerText = tunnelStory,
                        lastSoundEvent = nextSound(SoundEffectType.CHIME),
                        journal = if (firstVisit) {
                            it.journal + JournalEntry(
                                title = "The 25-Foot Secret Tunnel & Ayla's Stars",
                                body = tunnelStory,
                                roomTitle = room.title
                            )
                        } else it.journal,
                        activeOverlay = ActiveOverlay.MessageCard(
                            title = "Secret Tunnel to Ayla's Observatory",
                            body = tunnelStory,
                            badge = "Chapter 3 • Book Secret"
                        )
                    )
                }
            }

            KidsWingActionType.TRIGGER_BUBBLE_BATHROOM -> {
                val nextBubbles = !state.kidsWingBubblesActive
                val bubbleStory = if (nextBubbles) {
                    "POP-SHIMMER! You flip the switch labeled 'BUBBLES' in the bioluminescent ocean bathroom—and hundreds of iridescent, vanilla-scented bubbles drift lazily beneath the jellyfish chandeliers! Best of all, when they land on your sleeve they vanish completely dry to the touch!"
                } else {
                    "The Bubble Bathroom generator hums to a gentle pause as the last vanilla-scented rainbow bubbles pop without leaving a single wet drop!"
                }
                val firstVisit = hotspot.id !in state.inspectedHotspots
                _uiState.update {
                    it.copy(
                        kidsWingSubRoom = KidsWingSubRoom.OCEAN_BATHROOM,
                        kidsWingBubblesActive = nextBubbles,
                        inspectedHotspots = it.inspectedHotspots + hotspot.id,
                        storyBannerText = bubbleStory,
                        lastSoundEvent = nextSound(if (nextBubbles) SoundEffectType.VICTORY else SoundEffectType.CHIME),
                        journal = if (firstVisit) {
                            it.journal + JournalEntry(
                                title = "The Girls' Bubble Bathroom!",
                                body = bubbleStory,
                                roomTitle = room.title
                            )
                        } else it.journal,
                        activeOverlay = ActiveOverlay.MessageCard(
                            title = if (nextBubbles) "Dry-Touch Rainbow Bubbles!" else "Bubbles Paused",
                            body = bubbleStory,
                            badge = "Chapter 4 • Bubble Switch",
                            launchMiniGame = HouseMiniGameType.BUBBLE_POP,
                            launchMiniGameLabel = HouseMiniGameType.BUBBLE_POP.shortCta
                        )
                    )
                }
            }
        }
    }

    private fun handleApothecaryAction(hotspot: Hotspot, actionType: ApothecaryActionType) {
        val state = _uiState.value
        val room = state.currentRoom
        when (actionType) {
            ApothecaryActionType.INSPECT_GLOWING_CELLAR -> {
                val cellarStory = "Down Tom's timber cellar stairs sits a cozy geology museum of crystalline jars and river stones. The instant Fluff peeks from Lyra's pocket and hops onto the shelf, a pale translucent rock Tom collected on the upper mountain ridge rings like a soft glass chime and pulses luminous sapphire blue—echoing Fluff's own eyes!"
                val firstVisit = hotspot.id !in state.inspectedHotspots
                _uiState.update {
                    it.copy(
                        inspectedHotspots = it.inspectedHotspots + hotspot.id,
                        storyBannerText = cellarStory,
                        lastSoundEvent = nextSound(SoundEffectType.CHIME),
                        journal = if (firstVisit) {
                            it.journal + JournalEntry(
                                title = "Tom's Glowing Upper Ridge Stone",
                                body = cellarStory,
                                roomTitle = room.title
                            )
                        } else it.journal,
                        activeOverlay = ActiveOverlay.MessageCard(
                            title = "The Mineral Cellar & Upper Ridge Stone",
                            body = cellarStory,
                            badge = "Chapter 11 • Resonant Clue",
                            launchMiniGame = HouseMiniGameType.APOTHECARY_BREW,
                            launchMiniGameLabel = HouseMiniGameType.APOTHECARY_BREW.shortCta
                        )
                    )
                }
            }

            ApothecaryActionType.MIX_TWO_ROCK_SALVE -> {
                val alreadyMixed = state.apothecarySalveMixed
                val charmAlreadyOwned = ItemId.MINERAL_CHARM in state.inventory || ItemId.MINERAL_CHARM in state.usedItems
                val salveStory = if (!alreadyMixed) {
                    "Grinding pine needle oil, wintergreen, and fine powdered minerals from Tom's 'two rocks' in his heavy stone mortar creates a cooling sage-green salve! A dab immediately soothes Lyra's twisted icy-sidewalk ankle—and Tom slips his lucky Two-Rock Mineral Charm into your coat pocket as well!"
                } else {
                    "The stone mortar still smells crisp of pine, wintergreen, and crushed mountain minerals. Lyra's ankle feels strong enough to hike all the way back up to the Sterling house!"
                }
                val charmItem = if (!charmAlreadyOwned) FaradayStoryData.items[ItemId.MINERAL_CHARM] else null
                _uiState.update {
                    it.copy(
                        apothecarySalveMixed = true,
                        inspectedHotspots = it.inspectedHotspots + hotspot.id,
                        inventory = if (!charmAlreadyOwned) it.inventory + ItemId.MINERAL_CHARM else it.inventory,
                        storyBannerText = salveStory,
                        lastSoundEvent = nextSound(if (!alreadyMixed) SoundEffectType.VICTORY else SoundEffectType.CHIME),
                        journal = if (!alreadyMixed) {
                            it.journal + JournalEntry(
                                title = "Mixed Tom's Two-Rock Mineral Salve!",
                                body = salveStory,
                                roomTitle = room.title
                            )
                        } else it.journal,
                        activeOverlay = ActiveOverlay.MessageCard(
                            title = if (!alreadyMixed) "Two-Rock Salve Mixed!" else "Apothecary Salve Bench",
                            body = salveStory,
                            badge = if (!alreadyMixed) "Chapter 11 • Remedy Ready" else "Apothecary Field Note",
                            itemUnlocked = charmItem,
                            launchMiniGame = HouseMiniGameType.APOTHECARY_BREW,
                            launchMiniGameLabel = HouseMiniGameType.APOTHECARY_BREW.shortCta
                        )
                    )
                }
            }
        }
    }

    private fun handleMercantileAction(hotspot: Hotspot, actionType: MercantileActionType) {
        val state = _uiState.value
        val room = state.currentRoom
        when (actionType) {
            MercantileActionType.SPIN_CAROUSEL -> {
                val firstSpin = !state.mercantileCarouselSpun
                val story = if (firstSpin) {
                    "CLACK-WHIRRR! Pressing the gleaming brass button on Jasper's control console sets the huge interlocking wall gears humming! Entire vertical bays of mason jars, maple syrup tins, and cartoon-mascot cereal boxes rotate smoothly into reach as Mabel laughs behind the counter!"
                } else {
                    "WHIRRR-DING! Another press of Jasper's brass dial spins a fresh carousel bay of hot cocoa tins, peppermint sticks, and spiced winter crackers right to eye level!"
                }
                val nextAisle = GeneralGroceryAisle.entries[
                    (state.mercantileSelectedAisle.ordinal + 1) % GeneralGroceryAisle.entries.size
                ]
                _uiState.update {
                    it.copy(
                        mercantileCarouselSpun = true,
                        mercantileSelectedAisle = nextAisle,
                        mercantileSpinNonce = it.mercantileSpinNonce + 1,
                        inspectedHotspots = it.inspectedHotspots + hotspot.id,
                        storyBannerText = story,
                        lastSoundEvent = nextSound(if (firstSpin) SoundEffectType.VICTORY else SoundEffectType.CHIME),
                        journal = if (firstSpin) {
                            it.journal + JournalEntry(
                                title = "Spun Jasper's Clockwork Shelf Carousel!",
                                body = story,
                                roomTitle = room.title
                            )
                        } else it.journal,
                        activeOverlay = ActiveOverlay.MessageCard(
                            title = "Jasper's Brass Carousel Shelving",
                            body = story,
                            badge = "Chapter 10 • Clockwork Mercantile"
                        )
                    )
                }
            }
        }
    }

    fun openGravyTrainKidsModal() {
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.GravyTrainKidsModal,
                storyBannerText = it.gravyTrainMealState.kidsFeedback
            )
        }
    }

    fun openGravyTrainFinnModal() {
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.GravyTrainFinnModal,
                storyBannerText = it.gravyTrainMealState.finnFeedback
            )
        }
    }

    fun selectGravyTrainKidsDish(dish: GravyTrainDishId) {
        if (dish.source != GravyTrainFoodSource.TUSCAN_TRAIN) return
        val state = _uiState.value
        val meal = state.gravyTrainMealState

        if (dish.targetDiner == null) {
            val feedback = "Mmm, ${dish.displayName} is Lyra's comfort-food favorite! For the kids, lift Classic Spaghetti for Ayla plus Buttered Penne, Marinara Rigatoni, and Meat Sauce Fusilli for Zoey!"
            _uiState.update {
                it.copy(
                    gravyTrainMealState = meal.copy(kidsFeedback = feedback),
                    storyBannerText = feedback
                )
            }
            return
        }

        if (dish in meal.kidsSelectedDishes) return

        val wasComplete = meal.kidsMealComplete
        val updatedSelected = meal.kidsSelectedDishes + dish
        val updatedMealDraft = meal.copy(kidsSelectedDishes = updatedSelected)
        val nowComplete = updatedMealDraft.kidsMealComplete

        val feedback = when {
            nowComplete ->
                "Bravo! Ayla cheers 'Pa-ta!' over her Classic Spaghetti while Zoey lines up all 3 pasta-and-sauce trials like a real scientist! Now stroll to the General Pickup Track Ends for Finn!"
            dish == GravyTrainDishId.AYLA_SPAGHETTI ->
                "Pa-ta!! Ayla claps and happily slurps strands of Classic Spaghetti! Now help Zoey collect her 3 pasta shapes (${updatedMealDraft.zoeyPastaCount}/3)."
            else ->
                "Served ${dish.displayName} for Zoey's pasta experiment! (${updatedMealDraft.zoeyPastaCount}/3 for Zoey${if (!updatedMealDraft.aylaServed) " — Ayla still wants Classic Spaghetti!" else ""})"
        }

        val updatedMeal = updatedMealDraft.copy(kidsFeedback = feedback)
        _uiState.update { current ->
            current.copy(
                gravyTrainMealState = updatedMeal,
                inspectedHotspots = if (nowComplete) current.inspectedHotspots + "train_pasta_cars" else current.inspectedHotspots,
                storyBannerText = feedback,
                lastSoundEvent = nextSound(if (nowComplete) SoundEffectType.VICTORY else SoundEffectType.CHIME),
                journal = if (nowComplete && !wasComplete) {
                    current.journal + JournalEntry(
                        title = "Served Kids from the Tuscan Train!",
                        body = "Ayla happily devoured Classic Spaghetti ('Pa-ta!') while Zoey ran a 3-pasta tasting flight of Buttered Penne, Marinara Rigatoni, and Meat Sauce Fusilli straight off the passing train cars!",
                        roomTitle = current.currentRoom.title
                    )
                } else current.journal
            )
        }
    }

    fun selectGravyTrainFinnDish(dish: GravyTrainDishId) {
        if (dish.source != GravyTrainFoodSource.GENERAL_PICKUP_ENDS) return
        val state = _uiState.value
        val meal = state.gravyTrainMealState

        if (dish.targetDiner == null) {
            val feedback = "Ooh, ${dish.displayName} smells incredible, but Finn is on a mission for his signature international sampler from the track ends: Street Tacos (Mexican End), Sushi Roll (Asian End), and Shepherd's Pie (Ireland Counter)!"
            _uiState.update {
                it.copy(
                    gravyTrainMealState = meal.copy(finnFeedback = feedback),
                    storyBannerText = feedback
                )
            }
            return
        }

        if (dish in meal.finnSelectedDishes) return

        val wasComplete = meal.finnMealComplete
        val updatedSelected = meal.finnSelectedDishes + dish
        val updatedMealDraft = meal.copy(finnSelectedDishes = updatedSelected)
        val nowComplete = updatedMealDraft.finnMealComplete

        val feedback = if (nowComplete) {
            "Finn returns grinning with Street Tacos, Sushi, and Shepherd's Pie from the track ends! Zoey gives him pure eleven-year-old judgment: 'Hey, you're the ones missing out!'"
        } else {
            "Snagged ${dish.displayName} from the ${dish.stationLabel}! (${updatedMealDraft.finnDishCount}/3 loop ends on Finn's international platter)"
        }

        val updatedMeal = updatedMealDraft.copy(finnFeedback = feedback)
        _uiState.update { current ->
            current.copy(
                gravyTrainMealState = updatedMeal,
                inspectedHotspots = if (nowComplete) current.inspectedHotspots + "train_pickup_ends" else current.inspectedHotspots,
                storyBannerText = feedback,
                lastSoundEvent = nextSound(if (nowComplete) SoundEffectType.VICTORY else SoundEffectType.CHIME),
                journal = if (nowComplete && !wasComplete) {
                    current.journal + JournalEntry(
                        title = "Finn's Track-End Global Platter!",
                        body = "Finn strolled to the exposed General Pickup turnaround ends across the dining room and returned balancing Street Tacos, a Sushi Roll, and a miniature crock of Shepherd's Pie!",
                        roomTitle = current.currentRoom.title
                    )
                } else current.journal
            )
        }
    }

    fun quickUseItemOnHotspot(itemId: ItemId, hotspotId: String) {
        val state = _uiState.value
        val hotspot = state.currentRoom.hotspots.firstOrNull { it.id == hotspotId } ?: return
        val kind = hotspot.kind as? HotspotKind.UseItemOrPuzzle ?: return
        if (itemId in state.inventory) {
            placeItemOnHotspot(hotspot, kind, itemId)
        }
    }

    private fun placeItemOnHotspot(
        hotspot: Hotspot,
        kind: HotspotKind.UseItemOrPuzzle,
        itemId: ItemId
    ) {
        _uiState.update { state ->
            val updatedPlaced = state.placedItemsByHotspot.toMutableMap()
            val currentSet = updatedPlaced[hotspot.id].orEmpty() + itemId
            updatedPlaced[hotspot.id] = currentSet

            val allPlaced = kind.requiredItems.all { it in currentSet }
            val itemName = FaradayStoryData.items[itemId]?.name ?: "Item"

            val nextOverlay = if (allPlaced) {
                ActiveOverlay.PuzzleModal(kind.puzzleType)
            } else {
                val stillNeeded = kind.requiredItems.first { it !in currentSet }
                val stillNeededName = FaradayStoryData.items[stillNeeded]?.name ?: "another item"
                val stillOwned = stillNeeded in state.inventory
                ActiveOverlay.MessageCard(
                    title = "Placed $itemName!",
                    body = "Wonderful! Now you just need the $stillNeededName to complete ${hotspot.label}.",
                    badge = "1 of ${kind.requiredItems.size} Placed",
                    quickUseItemId = if (stillOwned) stillNeeded else null,
                    quickUseHotspotId = if (stillOwned) hotspot.id else null
                )
            }

            state.copy(
                inventory = state.inventory - itemId,
                usedItems = state.usedItems + itemId,
                selectedItemId = null,
                placedItemsByHotspot = updatedPlaced,
                storyBannerText = if (allPlaced) kind.onItemPlacedMessage else "Placed $itemName on ${hotspot.label}!",
                activeOverlay = nextOverlay
            )
        }
        persistProgress()
    }

    fun makeStoryChoice(choiceId: ChoiceId, option: StoryChoiceOption) {
        val event = FaradayStoryData.choices[choiceId] ?: return
        val roomTitle = _uiState.value.currentRoom.title
        _uiState.update { state ->
            state.copy(
                choicesMade = state.choicesMade + (choiceId to option),
                storyBannerText = "${event.speakerName}: ${option.reactionText}",
                journal = state.journal + JournalEntry(
                    title = "Choice: ${option.label}",
                    body = "${event.speakerName} cheered! (${option.cheerTag}) — ${option.reactionText}",
                    roomTitle = roomTitle,
                    isChoice = true
                ),
                activeOverlay = ActiveOverlay.MessageCard(
                    title = "${event.speakerName} Beams!",
                    body = option.reactionText,
                    badge = option.cheerTag
                )
            )
        }
        persistProgress()
    }

    // --- Puzzle 0 (Chapter 1): The Benevolent Overlord's Smart House Panel ---
    fun tapSmartHouseControl(controlIndex: Int) {
        val state = _uiState.value
        if (controlIndex == 4) {
            _uiState.update {
                it.copy(
                    smartHouseState = it.smartHouseState.copy(
                        enteredSequence = emptyList(),
                        ladderTriggered = true,
                        feedbackMessage = "CLATTER! That unlabeled brass lever buzzed ominously! Resetting safely—follow the 4-step Lab Notebook order!"
                    )
                )
            }
            return
        }

        val currentSeq = state.smartHouseState.enteredSequence
        val updatedSeq = (currentSeq + controlIndex).takeLast(4)
        val controlName = FaradayStoryData.smartHouseControls[controlIndex].first

        if (updatedSeq.size == 4) {
            if (updatedSeq == FaradayStoryData.smartHouseSolution) {
                if (state.gameMode == GameMode.STORY) {
                    _uiState.update { cur ->
                        val nextManual = if (cur.chapterOneState.organizedManual.any { it.id == "m_dining_retrieve" }) {
                            cur.chapterOneState.organizedManual
                        } else {
                            cur.chapterOneState.organizedManual + OrganizedManualEntry(
                                id = "m_dining_retrieve",
                                room = "Dining Room",
                                controlName = "Table Pedestal Retrieval Panel",
                                instruction = "Insert Brass Override Key from Pantry Bay #3 and enter: Mudroom Wash → Instant Hearth → Stealth TV → Rotating Pantry (skip the unlabeled lever).",
                                category = ManualEntryCategory.PRACTICAL
                            )
                        }
                        val nextCh1 = cur.chapterOneState.copy(
                            dishesRetrieved = true,
                            stage = if (cur.chapterOneState.stage.ordinal < ChapterOneStage.UPSTAIRS_HALLWAY.ordinal) {
                                ChapterOneStage.UPSTAIRS_HALLWAY
                            } else cur.chapterOneState.stage,
                            organizedManual = nextManual
                        )
                        cur.copy(
                            chapterOneState = nextCh1,
                            solvedPuzzles = cur.solvedPuzzles + PuzzleType.SMART_HOUSE_PANEL,
                            smartHouseState = cur.smartHouseState.copy(
                                enteredSequence = updatedSeq,
                                ladderTriggered = false,
                                feedbackMessage = "WHIR-DING! Every plate, glass, and fork rises cleanly back onto the dining table!"
                            ),
                            storyBannerText = "Dinner saved! Every plate and glass returned cleanly — climb the stairs to explore the Upstairs Hallway!",
                            journal = cur.journal + JournalEntry(
                                title = "Dinner Retrieved From the Table Vault!",
                                body = "Using the Brass Override Key from Pantry Bay #3 and the Lab Notebook sequence, the seamless tabletop slid open and returned all the dishes.",
                                roomTitle = "Dining Room"
                            ),
                            lastSoundEvent = nextSound(SoundEffectType.VICTORY),
                            activeOverlay = ActiveOverlay.DialogueSequenceModal(
                                beats = listOf(
                                    DialogueBeat(
                                        speaker = "Narrator · Dinner Retrieved!",
                                        badge = "Upstairs Hallway Unlocked!",
                                        text = "WHIRRR-DING! The seamless tabletop glides open and lifts every single plate, glass, and fork right back into place — still warm! Now the family can check out the Upstairs Hallway.",
                                        ctaLabel = "Climb to Upstairs Hallway →",
                                        ctaAction = "GOTO_UPSTAIRS"
                                    )
                                )
                            )
                        )
                    }
                    persistProgress()
                } else {
                    completePuzzle(
                        puzzleType = PuzzleType.SMART_HOUSE_PANEL,
                        unlockRoom = RoomId.RISING_SPOON,
                        rewardItem = null,
                        title = "The Benevolent Overlord Calmed!",
                        body = "WHIR-DING! The dining tabletop glides open, the fireplace glows steady, and the family piles back in the car! Dr. Arthur says to head three blocks down Main Street to Tilly's Rising Spoon—just don't argue with her oven!"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        smartHouseState = it.smartHouseState.copy(
                            enteredSequence = emptyList(),
                            ladderTriggered = false,
                            feedbackMessage = "BZZT! The dining table hummed and stayed closed—check the Lab Notebook order (Mudroom → Hearth → Stealth TV → Pantry) and try again!"
                        )
                    )
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    smartHouseState = it.smartHouseState.copy(
                        enteredSequence = updatedSeq,
                        ladderTriggered = false,
                        feedbackMessage = "Activated $controlName! (${updatedSeq.size} of 4 safe house controls)"
                    )
                )
            }
        }
    }

    fun resetSmartHousePanel() {
        _uiState.update {
            it.copy(
                smartHouseState = it.smartHouseState.copy(
                    enteredSequence = emptyList(),
                    ladderTriggered = false,
                    feedbackMessage = "Panel cleared! Tap the 4 safe controls in the Lab Notebook order."
                )
            )
        }
    }

    // --- Puzzle 1 (Chapter 2): Tilly's Opinionated Oven Dials ---
    fun cycleOvenDial(index: Int, delta: Int) {
        val symbolCount = FaradayStoryData.ovenDialSymbols.size
        _uiState.update { state ->
            val updated = state.ovenDialState.dials.toMutableList()
            updated[index] = (updated[index] + delta + symbolCount) % symbolCount
            state.copy(ovenDialState = state.ovenDialState.copy(dials = updated))
        }
    }

    fun submitOvenDialCode() {
        val state = _uiState.value
        if (state.ovenDialState.dials == FaradayStoryData.ovenDialSolution) {
            completePuzzle(
                puzzleType = PuzzleType.OVEN_DIAL_LOCK,
                unlockRoom = RoomId.GRAVY_TRAIN,
                rewardItem = null,
                title = "Opinionated Oven Calibrated!",
                body = "DING! Warm cinnamon-cherry steam curls out as Fluff purrs happily in your pocket and the bakery lights steady! Ready to ride The Gravy Train with Tilly?"
            )
        } else {
            _uiState.update {
                it.copy(
                    ovenDialState = it.ovenDialState.copy(
                        errorShakeCount = it.ovenDialState.errorShakeCount + 1
                    )
                )
            }
        }
    }

    // --- Puzzle 2: The Gravy Train Track Chimes ---
    fun tapTrainBell(bellIndex: Int) {
        val state = _uiState.value
        val currentSeq = state.trainChimeState.enteredSequence
        val updatedSeq = (currentSeq + bellIndex).takeLast(4)
        val bellName = FaradayStoryData.trainBellNames[bellIndex]

        if (updatedSeq.size == 4) {
            if (updatedSeq == FaradayStoryData.trainChimeSolution) {
                completePuzzle(
                    puzzleType = PuzzleType.TRAIN_CHIMES,
                    unlockRoom = RoomId.SECRET_LAB,
                    rewardItem = ItemId.COPPER_LEAD,
                    title = "Bellwether Express Synchronized!",
                    body = "DING-DING! Every global locomotive glides smoothly without a single switch snag! Walt gifts you a Copper Coupling Lead for Finn—just in time to explore the secret basement lab!"
                )
            } else {
                _uiState.update {
                    it.copy(
                        trainChimeState = TrainChimePuzzleState(
                            enteredSequence = emptyList(),
                            lastTappedBell = bellIndex,
                            feedbackMessage = "Toot-toot! Almost—those tracks crossed signals! Check Sylvie's Route Schedule and try again from the 1st bell."
                        )
                    )
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    trainChimeState = TrainChimePuzzleState(
                        enteredSequence = updatedSeq,
                        lastTappedBell = bellIndex,
                        feedbackMessage = "Chimed $bellName Line! (${updatedSeq.size} of 4 stops)"
                    )
                )
            }
        }
    }

    fun resetTrainChimes() {
        _uiState.update {
            it.copy(
                trainChimeState = TrainChimePuzzleState(
                    feedbackMessage = "Cleared! Tap the 4 regional bells in Sylvie's route order."
                )
            )
        }
    }

    // --- Puzzle 3: Bedrock Resonance Switchboard ---
    fun flipBedrockSwitch(switchIndex: Int) {
        val targets = FaradayStoryData.bedrockSwitches.getOrNull(switchIndex)?.second ?: return
        val state = _uiState.value
        val nextBulbs = state.bedrockCircuitState.bulbsOn.toMutableList()
        for (bulbIdx in targets) {
            nextBulbs[bulbIdx] = !nextBulbs[bulbIdx]
        }
        val moves = state.bedrockCircuitState.movesCount + 1

        if (nextBulbs.all { it }) {
            _uiState.update {
                it.copy(bedrockCircuitState = BedrockCircuitPuzzleState(bulbsOn = nextBulbs, movesCount = moves))
            }
            completePuzzle(
                puzzleType = PuzzleType.BEDROCK_SWITCHBOARD,
                unlockRoom = RoomId.MAIN_STREET,
                rewardItem = null,
                title = "Battery Bedrock Stabilized!",
                body = "WHOOSH! All six bulbs blaze steadily without a flicker! Finn cheers as the whole smart house hums in harmony—time to celebrate on Main Street!"
            )
        } else {
            _uiState.update {
                it.copy(bedrockCircuitState = BedrockCircuitPuzzleState(bulbsOn = nextBulbs, movesCount = moves))
            }
        }
    }

    fun resetBedrockSwitchboard() {
        _uiState.update { it.copy(bedrockCircuitState = BedrockCircuitPuzzleState()) }
    }

    // --- Puzzle 4: Grand Tree Resonant Rings ---
    fun rotateResonantRing(ringIndex: Int) {
        val state = _uiState.value
        val cur = state.resonantRingsState
        val next = when (ringIndex) {
            0 -> cur.copy(outerStep = (cur.outerStep + 1) % 6)
            1 -> cur.copy(
                middleStep = (cur.middleStep + 1) % 6,
                innerStep = (cur.innerStep + 1) % 6
            )
            else -> cur.copy(innerStep = (cur.innerStep + 1) % 6)
        }

        if (next.outerStep == 0 && next.middleStep == 0 && next.innerStep == 0) {
            _uiState.update { it.copy(resonantRingsState = next) }
            completePuzzle(
                puzzleType = PuzzleType.RESONANT_RINGS,
                unlockRoom = null,
                rewardItem = null,
                title = "Faraday Falls Shines Bright!",
                body = "Fluff lets out a radiant, happy purr as all three resonant rings lock onto the North Star—filling all of Faraday Falls with warm, steady Christmas glow!"
            )
        } else {
            _uiState.update { it.copy(resonantRingsState = next) }
        }
    }

    fun resetResonantRings() {
        _uiState.update { it.copy(resonantRingsState = ResonantRingsPuzzleState()) }
    }

    private fun completePuzzle(
        puzzleType: PuzzleType,
        unlockRoom: RoomId?,
        rewardItem: ItemId?,
        title: String,
        body: String
    ) {
        _uiState.update { state ->
            val updatedInventory = if (rewardItem != null && rewardItem !in state.inventory && rewardItem !in state.usedItems) {
                state.inventory + rewardItem
            } else {
                state.inventory
            }
            val updatedRooms = if (unlockRoom != null) state.unlockedRooms + unlockRoom else state.unlockedRooms
            val unlockedItemObj = rewardItem?.let { FaradayStoryData.items[it] }

            state.copy(
                solvedPuzzles = state.solvedPuzzles + puzzleType,
                unlockedRooms = updatedRooms,
                inventory = updatedInventory,
                storyBannerText = body,
                lastSoundEvent = nextSound(SoundEffectType.VICTORY),
                journal = state.journal + JournalEntry(
                    title = title,
                    body = body,
                    roomTitle = state.currentRoom.title
                ),
                activeOverlay = ActiveOverlay.MessageCard(
                    title = title,
                    body = body,
                    badge = "Chapter Unlocked!",
                    itemUnlocked = unlockedItemObj
                )
            )
        }
        persistProgress()
    }

    fun travelToRoom(roomId: RoomId, startAtExterior: Boolean = true) {
        val destination = FaradayStoryData.roomFor(roomId)
        val showExterior = startAtExterior && destination.exteriorView != null
        _uiState.update {
            it.copy(
                screenMode = ScreenMode.PLAYING,
                currentRoomId = roomId,
                unlockedRooms = RoomId.entries.toSet(),
                visitedRooms = it.visitedRooms + roomId,
                viewingBuildingExterior = showExterior,
                selectedItemId = null,
                hintTargetHotspotId = null,
                gateOpenPreviewOverride = null,
                whistleStopExpress = it.whistleStopExpress.copy(isActive = false, selectedPlateFromTray = false),
                storyBannerText = if (showExterior) destination.exteriorView!!.introStory else destination.introStory,
                activeOverlay = ActiveOverlay.None,
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
        persistProgress()
    }

    fun openPuzzleFromTitle(roomId: RoomId, puzzleType: PuzzleType?) {
        travelToRoom(roomId, startAtExterior = false)
        if (puzzleType != null && puzzleType != PuzzleType.MUDROOM_SYSTEM) {
            _uiState.update {
                it.copy(
                    activeOverlay = ActiveOverlay.PuzzleModal(puzzleType),
                    lastSoundEvent = nextSound(SoundEffectType.CHIME)
                )
            }
        }
    }

    fun openHouseMiniGame(gameType: HouseMiniGameType) {
        val destination = FaradayStoryData.roomFor(gameType.roomId)
        _uiState.update { cur ->
            val updatedSmart = if (gameType.smartHouseView != null) {
                cur.smartHouseState.copy(activeView = gameType.smartHouseView)
            } else cur.smartHouseState
            val updatedKids = gameType.kidsWingSubRoom ?: cur.kidsWingSubRoom
            cur.copy(
                screenMode = ScreenMode.PLAYING,
                gameMode = if (cur.screenMode == ScreenMode.TITLE) GameMode.FREE_EXPLORE else cur.gameMode,
                currentRoomId = gameType.roomId,
                visitedRooms = cur.visitedRooms + gameType.roomId,
                viewingBuildingExterior = false,
                smartHouseState = updatedSmart,
                kidsWingSubRoom = updatedKids,
                storyBannerText = destination.introStory,
                dialogueMinimized = false,
                activeOverlay = ActiveOverlay.HouseMiniGameModal(gameType),
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
        persistProgress()
    }

    private fun evaluatePassportBadges(
        stamps: Set<PassportStampId>,
        existing: Set<PassportBadgeId>
    ): Set<PassportBadgeId> = buildSet {
        addAll(existing)
        val houseStamps = setOf(
            PassportStampId.PANTRY_DASH,
            PassportStampId.SLEDDING_RUN,
            PassportStampId.BUBBLE_POP,
            PassportStampId.CONSTELLATION_CONNECT
        )
        if (houseStamps.all { it in stamps }) add(PassportBadgeId.SMART_HOUSE_EXPLORER)
        if (PassportStampId.APOTHECARY_BREW in stamps) add(PassportBadgeId.MASTER_APOTHECARY)
        if (PassportStampId.QUANTUM_BAKERY in stamps) add(PassportBadgeId.QUANTUM_PASTRY_CHEF)
        if (PassportStampId.MOON_LAB_CONTRAPTIONS in stamps) add(PassportBadgeId.MOON_LAB_SCHOLAR)
        if (PassportStampId.WHISTLE_STOP_EXPRESS in stamps) add(PassportBadgeId.EXPRESS_CONDUCTOR)
        if (PassportStampId.entries.all { it in stamps }) add(PassportBadgeId.GRAND_FARADAY_COLLECTOR)
    }

    fun openPassportModal() {
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.PassportModal,
                passportUnlockBanner = null,
                lastSoundEvent = nextSound(SoundEffectType.CHIME)
            )
        }
    }

    fun dismissPassportBanner() {
        _uiState.update { it.copy(passportUnlockBanner = null) }
    }

    fun recordHouseMiniGameScore(gameType: HouseMiniGameType, score: Int) {
        if (score <= 0) return
        val stamp = PassportStampId.forMiniGame(gameType)
        val curState = _uiState.value
        val currentBest = curState.houseMiniGameBestScores[gameType] ?: 0
        val isNewBest = score > currentBest
        val isNewStamp = stamp !in curState.unlockedPassportStamps
        val nextStamps = curState.unlockedPassportStamps + stamp
        val nextBadges = evaluatePassportBadges(nextStamps, curState.unlockedPassportBadges)
        val newlyUnlockedBadge = (nextBadges - curState.unlockedPassportBadges).firstOrNull()
        if (!isNewBest && !isNewStamp && newlyUnlockedBadge == null) return

        val bannerText = when {
            newlyUnlockedBadge != null -> "Passport Badge Unlocked: ${newlyUnlockedBadge.iconEmoji} ${newlyUnlockedBadge.title}!"
            isNewStamp -> "Passport Stamp Earned: ${stamp.iconEmoji} ${stamp.title}!"
            else -> curState.passportUnlockBanner
        }
        _uiState.update { cur ->
            val updatedScores = if (isNewBest) {
                cur.houseMiniGameBestScores + (gameType to score)
            } else {
                cur.houseMiniGameBestScores
            }
            cur.copy(
                houseMiniGameBestScores = updatedScores,
                unlockedPassportStamps = nextStamps,
                unlockedPassportBadges = nextBadges,
                passportUnlockBanner = bannerText,
                lastSoundEvent = nextSound(SoundEffectType.VICTORY)
            )
        }
        persistProgress()
    }

    fun advanceToNextRoomOrFinale() {
        val state = _uiState.value
        val next = state.nextRoomId
        if (next != null) {
            travelToRoom(next, startAtExterior = false)
        } else if (state.currentRoomId == RoomId.MAIN_STREET && PuzzleType.RESONANT_RINGS in state.solvedPuzzles) {
            _uiState.update {
                it.copy(
                    screenMode = ScreenMode.FINALE,
                    activeOverlay = ActiveOverlay.None
                )
            }
        }
    }

    private fun buildContextualHint(state: GameUiState): String {
        if (state.isShowingBuildingExterior) {
            return "Tap the glowing front door of ${state.currentRoom.title} to step right inside—or inspect the snowy storefront windows first!"
        }
        return when (state.currentRoomId) {
            RoomId.EXTERIOR ->
                "Tap the glowing front porch and stained-glass front door in the center of the house to step inside out of the snow!"

            RoomId.PORCH ->
                "Tap the open doorway leading into the warm, brightly lit mudroom!"

            RoomId.MUDROOM -> {
                val mud = state.mudroomState
                val held = mud.trayItems.firstOrNull()
                val nextHidden = MudroomItemId.entries.firstOrNull { it !in mud.collectedItems && it !in mud.placedItems }
                when {
                    held != null ->
                        "Drag ${held.displayName} from your bottom tray up onto the ${held.targetZone.label} (or tap the item and then tap the glowing target zone)!"
                    nextHidden != null ->
                        "Look closely—pan or zoom around the mudroom to spot the ${nextHidden.displayName} ${nextHidden.spotHint}!"
                    !mud.systemActivated ->
                        "All 6 items are cleanly organized! Now press the glowing HOUSE LIGHTS / SYSTEM START wall button on the right!"
                    else ->
                        "The house lights are glowing! Tap the interior doorway on the far right (or the button below) to step into the Double-Height Living Room!"
                }
            }

            RoomId.SMART_HOUSE -> when {
                ItemId.SMART_HOUSE_MANUAL !in state.inventory ->
                    "Check inside the tidy mudroom doorway on the far left—tucked beside the coats sits the realtor's Tattered Lab Notebook!"
                !state.smartHouseState.fireplaceLit ->
                    "Push the gleaming brushed-brass FIREPLACE button on the stone pillar beside the unlit hearth to ignite the instant fire!"
                !state.smartHouseState.pantryOpen ->
                    "Tap the shut wooden pantry door on the far right to swing it open and reveal the rotating spice shelves!"
                ItemId.BRASS_OVERRIDE_KEY !in state.inventory && ItemId.BRASS_OVERRIDE_KEY !in state.usedItems ->
                    "Tap inside the glowing open Rotating Pantry on the far right to grab the Brass Override Key!"
                ChoiceId.SMART_HOUSE_SCIENCE !in state.choicesMade ->
                    "Tap the plush cream sectional couch in the center to see Zoey test the Stealth TV and decide how the Sterlings will investigate the house!"
                PuzzleType.SMART_HOUSE_PANEL !in state.solvedPuzzles ->
                    "Tap or drag your Brass Override Key onto the round wooden Dining Table! Activate: Mudroom Wash → Instant Hearth → Stealth TV → Rotating Pantry (skip the unlabeled brass lever!)."
                else ->
                    "The Benevolent Overlord is calm and everyone's hungry! Tap 'Drive to The Rising Spoon' to visit Tilly's cafe!"
            }

            RoomId.KIDS_WING -> when {
                "kids_secret_tunnel" !in state.inspectedHotspots ->
                    "Peek into the glowing arched 25-foot crawl tunnel along the lower right wall to crawl into the Starry Constellation Nest!"
                !state.kidsWingBubblesActive && "kids_bubble_bathroom" !in state.inspectedHotspots ->
                    "Tap the ocean doorway or switch to Ocean Bath below to unleash vanilla-scented dry-touch rainbow bubbles!"
                ChoiceId.KIDS_WING_EXPLORE !in state.choicesMade ->
                    "Tap the Marine Science Bench on the right to choose which upstairs wonder to explore first!"
                else ->
                    "Use the room pills below to glide between Aurora Lab, Starry Nest, and Ocean Bath anytime!"
            }

            RoomId.MASTER_SUITE ->
                "Explore the carved forest-canopy bed, arched sunset window with cardinals, glowing amethyst fireplace, and copper soaking tub—or head back to the map anytime!"

            RoomId.APOTHECARY -> when {
                "apothecary_glowing_cellar" !in state.inspectedHotspots ->
                    "Tap the glowing crystal & geode specimen shelf on the lower-left by the snowy window to watch Tom's Upper Ridge Stone pulse sapphire beside Fluff!"
                !state.apothecarySalveMixed ->
                    "Tap the mortar-and-pestle chemistry bench in the center to mix Tom's cooling two-rock mineral salve!"
                ChoiceId.APOTHECARY_REMEDY !in state.choicesMade ->
                    "Chat with Tom beside his crackling woodstove to ask how he first discovered the glowing ridge minerals!"
                else ->
                    "Lyra's ankle is feeling great and you've uncovered Tom's Upper Ridge Stone clue! Step back out to the Playable Town World or Main Street anytime!"
            }

            RoomId.CLOCKWORK_MERCANTILE -> when {
                !state.mercantileCarouselSpun ->
                    "Tap Jasper's towering brass gears and button console along the right wall to spin the automated rotating carousel shelves!"
                "mercantile_produce_island" !in state.inspectedHotspots ->
                    "Inspect Mabel's central timber produce island heaped with winter squash, potatoes, and crisp carrots!"
                else ->
                    "Feel free to spin Jasper's brass carousel again or step back out to explore Downtown Faraday Falls!"
            }

            RoomId.LITTLE_SPROUTS_DEPOT ->
                "Explore the Sensory Garden waterfall, Mountain Train Table, Rainbow Music Wall, Storybook Cottages, and Starry Nap Loft!"

            RoomId.FARADAY_ACADEMY ->
                "Explore Faraday Academy's timber Main Hall, the Moon Lab planetarium dome, rooftop radio dish, water tower, and wildflower courtyard!"

            RoomId.SLEDDING_HILL ->
                "Inspect the vintage wooden runner sled, wave to the knitted-hat snowman, or gaze out over the sled tracks and frozen alpine lake!"

            RoomId.RISING_SPOON -> when {
                !state.fluffRescued ->
                    "Chirp... brrr! Look out the frosted storefront window on the left! A tiny, glowing white puffball is shivering in the snowbank beside the steaming iron exhaust grate!"
                ItemId.CRYSTALLIZED_HONEY !in state.inventory && ItemId.CRYSTALLIZED_HONEY !in state.usedItems ->
                    "Fluff wiggles eagerly in your pocket and sniffs toward the glass croissant pastry case & honey jar on the lower-left—a spoonful of Crystallized Honey will perk him right up!"
                ItemId.LAB_NOTEBOOK !in state.inventory ->
                    "Fluff blinks toward Tilly's giant black Quantum Chalkboard Menu behind the counter—it lists the 4 dial symbols for Frank's steampunk oven!"
                ChoiceId.RISING_SPOON_BAKE !in state.choicesMade ->
                    "Chat with Tilly behind the counter to decide what treat to bake for Fluff and the girls!"
                PuzzleType.OVEN_DIAL_LOCK !in state.solvedPuzzles ->
                    "Tap Frank's Steampunk Opinionated Oven on the far right! Feed Fluff the Crystallized Honey, then dial: Snowflake, Candy Cane, Cinnamon, Golden Star."
                else ->
                    "Fluff is warm and purring! Tap 'Board The Gravy Train' to visit Walt and Sylvie's toy-train restaurant!"
            }

            RoomId.GRAVY_TRAIN -> when {
                !state.gravyTrainMealState.kidsMealComplete ->
                    "Swivel around to the passing crimson Tuscan Pasta Train in the foreground! Lift warming domes for Ayla's Classic Spaghetti and Zoey's 3-pasta flight (Penne, Rigatoni, Fusilli)!"
                !state.gravyTrainMealState.finnMealComplete ->
                    "Now tap the exposed General Pickup Track Ends in the upper-right! Grab Street Tacos (Mexican End), Sushi Roll (Asian End), and Shepherd's Pie (Ireland Counter) for Finn!"
                ItemId.CONDUCTOR_KEY !in state.inventory && ItemId.CONDUCTOR_KEY !in state.usedItems ->
                    "Fluff peeks out of your coat pocket and chirps toward the steaming México Express brass locomotive on the left—Walt's Brass Conductor Key is tucked right inside!"
                ItemId.TRAIN_SCHEDULE !in state.inventory ->
                    "Fluff nudges your thumb toward the miniature Ireland castle and cottage diorama on Counter 3—Sylvie's 4-bell Route Schedule is tucked right beside it!"
                ChoiceId.GRAVY_TRAIN_TEST !in state.choicesMade ->
                    "Talk to Conductor Walt Bellwether on the right to choose how to test Fluff's calm resonance at The Gravy Train!"
                PuzzleType.TRAIN_CHIMES !in state.solvedPuzzles ->
                    "Unlock the brass Track Chime Switchboard on the lower-left with Walt's Conductor Key, then ring: Tuscan, Dessert, Irish, Frost!"
                else ->
                    "You have the Copper Coupling Lead! Tap 'Follow Crumbs to Secret Lab' to check behind the Sterling bookcase!"
            }

            RoomId.SECRET_LAB -> when {
                ItemId.RIDGE_CRYSTAL !in state.inventory && ItemId.RIDGE_CRYSTAL !in state.usedItems ->
                    "Fluff's sapphire eyes shine toward the Glowing Bedrock Vein on the left! Let Fluff touch it to gather a Battery Bedrock Crystal!"
                ChoiceId.THINK_TANK_SECRET !in state.choicesMade ->
                    "Chat with Finn at the lab bench on the right to decide your plan for the Think Tank!"
                PuzzleType.BEDROCK_SWITCHBOARD !in state.solvedPuzzles ->
                    "Connect your Copper Coupling Lead to the Bedrock Coupling Panel on the right! From the starting board, flipping Mudroom, Bedrock, and Aurora lights all 6 bulbs!"
                else ->
                    "The whole smart house is humming smoothly! Tap 'Step Out to Main Street' to join Faraday Falls' holiday celebration!"
            }

            RoomId.MAIN_STREET -> when {
                ItemId.RIDGE_CRYSTAL !in state.inventory && ItemId.RIDGE_CRYSTAL !in state.usedItems ->
                    "Fluff squeaks softly! Open the Town Map and hop back to The Secret Basement Lab to grab the Battery Bedrock Crystal from the glowing vein on the left!"
                ItemId.MINERAL_CHARM !in state.inventory && ItemId.MINERAL_CHARM !in state.usedItems ->
                    "Visit Tom & Mabel's Booth on the left to pick up hot cocoa and Tom's Two-Rock Charm!"
                ChoiceId.MAIN_STREET_TOAST !in state.choicesMade ->
                    "Join your Faraday Falls Friends on the right to choose Lyra's official holiday toast!"
                PuzzleType.RESONANT_RINGS !in state.solvedPuzzles ->
                    "Tap the Grand Holiday Tree in the center to place the Battery Bedrock Crystal and Two-Rock Charm, then align all 3 golden jewels to the North Star at top!"
                else ->
                    "Fluff is radiantly purring and the whole town is aglow! Tap 'Read Your Faraday Falls Finale!' to celebrate!"
            }
        }
    }

    private fun resolveHintTargetHotspotId(state: GameUiState): String? {
        if (state.isShowingBuildingExterior) {
            return state.currentRoom.exteriorView?.doorHotspotId
        }
        return when (state.currentRoomId) {
            RoomId.EXTERIOR -> "exterior_front_porch"
            RoomId.PORCH -> "porch_open_doorway"
            RoomId.MUDROOM -> {
                val mud = state.mudroomState
                val held = mud.trayItems.firstOrNull()
                val nextHidden = MudroomItemId.entries.firstOrNull { it !in mud.collectedItems && it !in mud.placedItems }
                when {
                    held != null -> when (held.targetZone) {
                        MudroomDropZone.COAT_HOOKS -> "mudroom_zone_hooks"
                        MudroomDropZone.CUBBY_BASKETS -> "mudroom_zone_cubbies"
                        MudroomDropZone.FLOOR_TILES -> "mudroom_zone_floor"
                    }
                    nextHidden != null -> "mudroom_item_${nextHidden.name.lowercase()}"
                    !mud.systemActivated -> "mudroom_system_button"
                    else -> "mudroom_interior_door"
                }
            }

            RoomId.SMART_HOUSE -> when (state.smartHouseState.activeView) {
                SmartHouseView.GREAT_ROOM -> when {
                    ItemId.SMART_HOUSE_MANUAL !in state.inventory -> "house_mudroom_panel"
                    ChoiceId.SMART_HOUSE_SCIENCE !in state.choicesMade -> "house_sectional_couch"
                    PuzzleType.SMART_HOUSE_PANEL !in state.solvedPuzzles -> "house_dining_table"
                    else -> null
                }
                SmartHouseView.KITCHEN_PANTRY -> when {
                    !state.smartHouseState.pantryOpen ||
                        (ItemId.BRASS_OVERRIDE_KEY !in state.inventory && ItemId.BRASS_OVERRIDE_KEY !in state.usedItems) -> "house_rotating_pantry"
                    else -> "house_kitchen_island_panel"
                }
                SmartHouseView.LIVING_HEARTH, SmartHouseView.UPSTAIRS_HALLWAY -> when {
                    !state.smartHouseState.fireplaceLit -> "house_fireplace_button"
                    else -> "house_stone_fireplace"
                }
            }

            RoomId.KIDS_WING -> when (state.kidsWingSubRoom) {
                KidsWingSubRoom.AURORA_LAB -> when {
                    "kids_secret_tunnel" !in state.inspectedHotspots -> "kids_secret_tunnel"
                    ChoiceId.KIDS_WING_EXPLORE !in state.choicesMade -> "kids_lab_bench"
                    else -> "kids_aurora_bed"
                }
                KidsWingSubRoom.STARRY_NEST -> "kids_starry_tunnel_return"
                KidsWingSubRoom.OCEAN_BATHROOM -> "kids_bubble_bathroom"
            }

            RoomId.MASTER_SUITE -> when {
                "master_stone_fireplace" !in state.inspectedHotspots -> "master_stone_fireplace"
                "master_sunset_window" !in state.inspectedHotspots -> "master_sunset_window"
                "master_copper_tub" !in state.inspectedHotspots -> "master_copper_tub"
                else -> "master_canopy_bed"
            }

            RoomId.APOTHECARY -> when {
                "apothecary_glowing_cellar" !in state.inspectedHotspots -> "apothecary_glowing_cellar"
                !state.apothecarySalveMixed -> "apothecary_salve_bench"
                ChoiceId.APOTHECARY_REMEDY !in state.choicesMade -> "apothecary_tom_counter"
                else -> "apothecary_herb_shelves"
            }

            RoomId.CLOCKWORK_MERCANTILE -> when {
                !state.mercantileCarouselSpun -> "mercantile_gear_carousel"
                "mercantile_produce_island" !in state.inspectedHotspots -> "mercantile_produce_island"
                else -> "mercantile_dry_goods"
            }

            RoomId.LITTLE_SPROUTS_DEPOT -> when {
                "sprouts_sensory_garden" !in state.inspectedHotspots -> "sprouts_sensory_garden"
                "sprouts_train_table" !in state.inspectedHotspots -> "sprouts_train_table"
                "sprouts_music_wall" !in state.inspectedHotspots -> "sprouts_music_wall"
                else -> "sprouts_nap_loft"
            }

            RoomId.FARADAY_ACADEMY -> when {
                "academy_main_hall" !in state.inspectedHotspots -> "academy_main_hall"
                "academy_moon_lab" !in state.inspectedHotspots -> "academy_moon_lab"
                "academy_water_tower" !in state.inspectedHotspots -> "academy_water_tower"
                else -> "academy_courtyard_garden"
            }

            RoomId.SLEDDING_HILL -> when {
                "sledding_runner_sled" !in state.inspectedHotspots -> "sledding_runner_sled"
                "sledding_snowman" !in state.inspectedHotspots -> "sledding_snowman"
                else -> "sledding_tracks_valley"
            }

            RoomId.RISING_SPOON -> when {
                !state.fluffRescued -> "bakery_snowbank_window"
                ItemId.CRYSTALLIZED_HONEY !in state.inventory && ItemId.CRYSTALLIZED_HONEY !in state.usedItems -> "bakery_honey_jars"
                ItemId.LAB_NOTEBOOK !in state.inventory -> "bakery_quantum_note"
                ChoiceId.RISING_SPOON_BAKE !in state.choicesMade -> "bakery_tilly"
                PuzzleType.OVEN_DIAL_LOCK !in state.solvedPuzzles -> "bakery_opinionated_oven"
                else -> null
            }

            RoomId.GRAVY_TRAIN -> when {
                !state.gravyTrainMealState.kidsMealComplete -> "train_pasta_cars"
                !state.gravyTrainMealState.finnMealComplete -> "train_pickup_ends"
                ItemId.CONDUCTOR_KEY !in state.inventory && ItemId.CONDUCTOR_KEY !in state.usedItems -> "train_shelves"
                ItemId.TRAIN_SCHEDULE !in state.inventory -> "train_diorama"
                ChoiceId.GRAVY_TRAIN_TEST !in state.choicesMade -> "train_walt_zoey"
                PuzzleType.TRAIN_CHIMES !in state.solvedPuzzles -> "train_chime_box"
                else -> null
            }

            RoomId.SECRET_LAB -> when {
                ItemId.RIDGE_CRYSTAL !in state.inventory && ItemId.RIDGE_CRYSTAL !in state.usedItems -> "lab_crystal_vein"
                ChoiceId.THINK_TANK_SECRET !in state.choicesMade -> "lab_finn_choice"
                PuzzleType.BEDROCK_SWITCHBOARD !in state.solvedPuzzles -> "lab_bedrock_panel"
                else -> null
            }

            RoomId.MAIN_STREET -> when {
                ItemId.RIDGE_CRYSTAL !in state.inventory && ItemId.RIDGE_CRYSTAL !in state.usedItems -> null
                ItemId.MINERAL_CHARM !in state.inventory && ItemId.MINERAL_CHARM !in state.usedItems -> "square_apothecary_store"
                ChoiceId.MAIN_STREET_TOAST !in state.choicesMade -> "square_neighbors"
                PuzzleType.RESONANT_RINGS !in state.solvedPuzzles -> "square_grand_tree"
                else -> null
            }
        }
    }

    fun getStoryTitle(choices: Map<ChoiceId, StoryChoiceOption>): String {
        val tags = choices.values.map { it.cheerTag }.toSet()
        return when {
            "Gentle Biology" in tags && "Found Family" in tags -> "Chief of the Eccentric Misfits"
            "Pudding Physics" in tags && "Curious Hearts" in tags -> "Master of Pudding & Resonance"
            "Purr-Baked Magic" in tags -> "Keeper of the Resonant Puff"
            "Cozy Purr" in tags -> "Head Chef Fluff's Partner"
            else -> "Heart of Faraday Falls"
        }
    }
}
