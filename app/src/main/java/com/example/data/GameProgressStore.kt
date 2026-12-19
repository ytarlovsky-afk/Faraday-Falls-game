package com.example.data

import android.content.Context
import com.example.model.ChapterOneStage
import com.example.model.ChapterOneState
import com.example.model.DialogueBeat
import com.example.model.DialogueLogEntry
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.HouseMiniGameType
import com.example.model.ItemId
import com.example.model.JournalEntry
import com.example.model.ManualEntryCategory
import com.example.model.MudroomItemId
import com.example.model.MudroomState
import com.example.model.OrganizedManualEntry
import com.example.model.PassportBadgeId
import com.example.model.PassportStampId
import com.example.model.PuzzleType
import com.example.model.RoomId
import com.example.model.SmartHousePuzzleState
import com.example.model.SmartHouseView
import org.json.JSONArray
import org.json.JSONObject

/**
 * Snapshot of durable player progress automatically saved across sessions:
 * Story Mode Chapter 1 state, organized manual, unlocked/visited buildings, Quark's energy level,
 * completed puzzles, inventory, Fluff rescue, journal entries, and Whistle-Stop Express high score.
 */
data class SavedGameProgress(
    val gameMode: GameMode = GameMode.STORY,
    val chapterOneState: ChapterOneState = ChapterOneState(),
    val smartHouseView: SmartHouseView = SmartHouseView.LIVING_HEARTH,
    val currentRoomId: RoomId,
    val unlockedRooms: Set<RoomId>,
    val visitedRooms: Set<RoomId>,
    val viewingBuildingExterior: Boolean,
    val fluffRescued: Boolean,
    val inventory: List<ItemId>,
    val usedItems: Set<ItemId>,
    val placedItemsByHotspot: Map<String, Set<ItemId>>,
    val solvedPuzzles: Set<PuzzleType>,
    val quarkEnergy: Int,
    val dessertWorldClueUnlocked: Boolean,
    val mudroomCollected: Set<MudroomItemId>,
    val mudroomPlaced: Set<MudroomItemId>,
    val mudroomActivated: Boolean,
    val fireplaceLit: Boolean,
    val pantryOpen: Boolean,
    val bubblesActive: Boolean,
    val apothecarySalveMixed: Boolean,
    val expressHighScore: Int,
    val expressRewardClaimed: Boolean,
    val houseMiniGameBestScores: Map<HouseMiniGameType, Int> = emptyMap(),
    val unlockedPassportStamps: Set<PassportStampId> = emptySet(),
    val unlockedPassportBadges: Set<PassportBadgeId> = emptySet(),
    val journal: List<JournalEntry>,
    val dialogueHistory: List<DialogueLogEntry> = emptyList()
) {
    fun toJson(): String {
        val root = JSONObject()
        root.put("gameMode", gameMode.name)
        root.put("smartHouseView", smartHouseView.name)
        root.put("currentRoomId", currentRoomId.name)
        root.put("unlockedRooms", JSONArray(unlockedRooms.map { it.name }))
        root.put("visitedRooms", JSONArray(visitedRooms.map { it.name }))
        root.put("viewingBuildingExterior", viewingBuildingExterior)
        root.put("fluffRescued", fluffRescued)
        root.put("inventory", JSONArray(inventory.map { it.name }))
        root.put("usedItems", JSONArray(usedItems.map { it.name }))

        val placedObj = JSONObject()
        placedItemsByHotspot.forEach { (hotspotId, items) ->
            placedObj.put(hotspotId, JSONArray(items.map { it.name }))
        }
        root.put("placedItemsByHotspot", placedObj)

        root.put("solvedPuzzles", JSONArray(solvedPuzzles.map { it.name }))
        root.put("quarkEnergy", quarkEnergy)
        root.put("dessertWorldClueUnlocked", dessertWorldClueUnlocked)
        root.put("mudroomCollected", JSONArray(mudroomCollected.map { it.name }))
        root.put("mudroomPlaced", JSONArray(mudroomPlaced.map { it.name }))
        root.put("mudroomActivated", mudroomActivated)
        root.put("fireplaceLit", fireplaceLit)
        root.put("pantryOpen", pantryOpen)
        root.put("bubblesActive", bubblesActive)
        root.put("apothecarySalveMixed", apothecarySalveMixed)
        root.put("expressHighScore", expressHighScore)
        root.put("expressRewardClaimed", expressRewardClaimed)
        val houseScoresObj = JSONObject()
        houseMiniGameBestScores.forEach { (gameType, score) ->
            houseScoresObj.put(gameType.name, score)
        }
        root.put("houseMiniGameBestScores", houseScoresObj)
        root.put("unlockedPassportStamps", JSONArray(unlockedPassportStamps.map { it.name }))
        root.put("unlockedPassportBadges", JSONArray(unlockedPassportBadges.map { it.name }))

        val ch1Obj = JSONObject().apply {
            val c = chapterOneState
            put("stage", c.stage.name)
            put("admiredHouse", c.admiredHouse)
            put("metRealtor", c.metRealtor)
            put("mudroomWarned", c.mudroomWarned)
            put("mudroomCleaned", c.mudroomCleaned)
            put("livingAdmired", c.livingAdmired)
            put("notebookFound", c.notebookFound)
            put("fireplaceLit", c.fireplaceLit)
            put("overheadLightsOn", c.overheadLightsOn)
            put("flickerWitnessed", c.flickerWitnessed)
            put("couchInvestigated", c.couchInvestigated)
            put("stealthTvDown", c.stealthTvDown)
            put("telescopeUsed", c.telescopeUsed)
            put("bookshelfAlphabetized", c.bookshelfAlphabetized)
            put("armchairReclined", c.armchairReclined)
            put("kitchenFaucetTested", c.kitchenFaucetTested)
            put("kitchenCabinetsInspected", c.kitchenCabinetsInspected)
            put("kitchenSwitchesTested", c.kitchenSwitchesTested)
            put("pantryDiscovered", c.pantryDiscovered)
            put("pantryRotated", c.pantryRotated)
            put("pantryShelfIndex", c.pantryShelfIndex)
            put("pantrySpicesSpun", c.pantrySpicesSpun)
            put("pantryJarsExplored", c.pantryJarsExplored)
            put("diningButtonPressed", c.diningButtonPressed)
            put("tableVanished", c.tableVanished)
            put("tableInvestigated", c.tableInvestigated)
            put("dishesRetrieved", c.dishesRetrieved)
            put("upstairsVisited", c.upstairsVisited)
            put("upstairsSwitchATested", c.upstairsSwitchATested)
            put("upstairsSwitchBTested", c.upstairsSwitchBTested)
            put("ladderAccidentTriggered", c.ladderAccidentTriggered)
            put("tissuesFound", c.tissuesFound)
            put("tissuesApplied", c.tissuesApplied)
            put("clinicUnlocked", c.clinicUnlocked)
            put("chapterCompleted", c.chapterCompleted)
            put("notebookPage", c.notebookPage)
            val manualArr = JSONArray()
            c.organizedManual.forEach { m ->
                manualArr.put(
                    JSONObject().apply {
                        put("id", m.id)
                        put("room", m.room)
                        put("controlName", m.controlName)
                        put("instruction", m.instruction)
                        put("category", m.category.name)
                    }
                )
            }
            put("organizedManual", manualArr)
        }
        root.put("chapterOneState", ch1Obj)

        val journalArr = JSONArray()
        journal.take(40).forEach { entry ->
            journalArr.put(
                JSONObject().apply {
                    put("title", entry.title)
                    put("body", entry.body)
                    put("roomTitle", entry.roomTitle)
                    put("isChoice", entry.isChoice)
                }
            )
        }
        root.put("journal", journalArr)

        val dlgArr = JSONArray()
        dialogueHistory.take(30).forEach { log ->
            val beatsArr = JSONArray()
            log.beats.forEach { b ->
                beatsArr.put(
                    JSONObject().apply {
                        put("speaker", b.speaker)
                        put("text", b.text)
                        if (b.badge != null) put("badge", b.badge)
                    }
                )
            }
            dlgArr.put(
                JSONObject().apply {
                    put("id", log.id)
                    put("roomTitle", log.roomTitle)
                    put("title", log.title)
                    put("beats", beatsArr)
                }
            )
        }
        root.put("dialogueHistory", dlgArr)
        return root.toString()
    }

    fun applyToState(base: GameUiState): GameUiState {
        val room = FaradayStoryData.roomFor(currentRoomId)
        val banner = if (viewingBuildingExterior && room.exteriorView != null) {
            room.exteriorView.introStory
        } else {
            room.introStory
        }
        return base.copy(
            gameMode = gameMode,
            chapterOneState = chapterOneState,
            currentRoomId = currentRoomId,
            unlockedRooms = if (unlockedRooms.isEmpty()) RoomId.entries.toSet() else unlockedRooms,
            visitedRooms = visitedRooms.ifEmpty { setOf(currentRoomId) },
            viewingBuildingExterior = viewingBuildingExterior && room.exteriorView != null,
            fluffRescued = fluffRescued,
            inventory = inventory,
            usedItems = usedItems,
            placedItemsByHotspot = placedItemsByHotspot,
            solvedPuzzles = solvedPuzzles,
            quarkEnergy = quarkEnergy.coerceIn(0, 100),
            dessertWorldClueUnlocked = dessertWorldClueUnlocked,
            mudroomState = MudroomState(
                collectedItems = mudroomCollected,
                placedItems = mudroomPlaced,
                systemActivated = mudroomActivated
            ),
            smartHouseState = SmartHousePuzzleState(
                activeView = smartHouseView,
                pantryOpen = pantryOpen,
                fireplaceLit = fireplaceLit
            ),
            kidsWingBubblesActive = bubblesActive,
            apothecarySalveMixed = apothecarySalveMixed,
            whistleStopExpress = base.whistleStopExpress.copy(
                highScore = maxOf(base.whistleStopExpress.highScore, expressHighScore),
                rewardClaimed = expressRewardClaimed
            ),
            houseMiniGameBestScores = buildMap {
                putAll(base.houseMiniGameBestScores)
                houseMiniGameBestScores.forEach { (k, v) ->
                    put(k, maxOf(this[k] ?: 0, v))
                }
            },
            unlockedPassportStamps = buildSet {
                addAll(base.unlockedPassportStamps)
                addAll(unlockedPassportStamps)
                houseMiniGameBestScores.forEach { (k, v) ->
                    if (v > 0) add(PassportStampId.forMiniGame(k))
                }
                if (maxOf(base.whistleStopExpress.highScore, expressHighScore) > 0) {
                    add(PassportStampId.WHISTLE_STOP_EXPRESS)
                }
            },
            unlockedPassportBadges = buildSet {
                addAll(base.unlockedPassportBadges)
                addAll(unlockedPassportBadges)
            },
            journal = journal,
            dialogueHistory = dialogueHistory,
            storyBannerText = banner,
            hasSavedProgress = true
        )
    }

    companion object {
        fun fromState(state: GameUiState): SavedGameProgress = SavedGameProgress(
            gameMode = state.gameMode,
            chapterOneState = state.chapterOneState,
            smartHouseView = state.smartHouseState.activeView,
            currentRoomId = state.currentRoomId,
            unlockedRooms = state.unlockedRooms,
            visitedRooms = state.visitedRooms,
            viewingBuildingExterior = state.viewingBuildingExterior,
            fluffRescued = state.fluffRescued,
            inventory = state.inventory,
            usedItems = state.usedItems,
            placedItemsByHotspot = state.placedItemsByHotspot,
            solvedPuzzles = state.solvedPuzzles,
            quarkEnergy = state.quarkEnergy,
            dessertWorldClueUnlocked = state.dessertWorldClueUnlocked,
            mudroomCollected = state.mudroomState.collectedItems,
            mudroomPlaced = state.mudroomState.placedItems,
            mudroomActivated = state.mudroomState.systemActivated,
            fireplaceLit = state.smartHouseState.fireplaceLit,
            pantryOpen = state.smartHouseState.pantryOpen,
            bubblesActive = state.kidsWingBubblesActive,
            apothecarySalveMixed = state.apothecarySalveMixed,
            expressHighScore = state.whistleStopExpress.highScore,
            expressRewardClaimed = state.whistleStopExpress.rewardClaimed,
            houseMiniGameBestScores = state.houseMiniGameBestScores,
            unlockedPassportStamps = state.unlockedPassportStamps,
            unlockedPassportBadges = state.unlockedPassportBadges,
            journal = state.journal.take(40),
            dialogueHistory = state.dialogueHistory.take(30)
        )

        fun fromJson(raw: String): SavedGameProgress? = runCatching {
            val obj = JSONObject(raw)
            val currentRoom = enumValueOrNull<RoomId>(obj.optString("currentRoomId")) ?: RoomId.EXTERIOR
            val mode = enumValueOrNull<GameMode>(obj.optString("gameMode")) ?: GameMode.STORY
            val smartView = enumValueOrNull<SmartHouseView>(obj.optString("smartHouseView"))
                ?: SmartHouseView.LIVING_HEARTH

            fun <T : Enum<T>> readEnumList(key: String, parser: (String) -> T?): List<T> {
                val arr = obj.optJSONArray(key) ?: return emptyList()
                return buildList {
                    for (i in 0 until arr.length()) {
                        parser(arr.optString(i))?.let { add(it) }
                    }
                }
            }

            val placedMap = buildMap<String, Set<ItemId>> {
                val placedObj = obj.optJSONObject("placedItemsByHotspot") ?: return@buildMap
                val keys = placedObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val arr = placedObj.optJSONArray(key) ?: continue
                    val items = buildSet {
                        for (i in 0 until arr.length()) {
                            enumValueOrNull<ItemId>(arr.optString(i))?.let { add(it) }
                        }
                    }
                    put(key, items)
                }
            }

            val journalEntries = buildList {
                val arr = obj.optJSONArray("journal") ?: return@buildList
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    add(
                        JournalEntry(
                            title = item.optString("title"),
                            body = item.optString("body"),
                            roomTitle = item.optString("roomTitle"),
                            isChoice = item.optBoolean("isChoice", false)
                        )
                    )
                }
            }

            val dialogueEntries = buildList {
                val arr = obj.optJSONArray("dialogueHistory") ?: return@buildList
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val beatsArr = item.optJSONArray("beats") ?: continue
                    val beats = buildList {
                        for (j in 0 until beatsArr.length()) {
                            val b = beatsArr.optJSONObject(j) ?: continue
                            add(
                                DialogueBeat(
                                    speaker = b.optString("speaker"),
                                    text = b.optString("text"),
                                    badge = b.optString("badge").takeIf { it.isNotBlank() }
                                )
                            )
                        }
                    }
                    if (beats.isNotEmpty()) {
                        add(
                            DialogueLogEntry(
                                id = item.optString("id"),
                                roomTitle = item.optString("roomTitle"),
                                title = item.optString("title"),
                                beats = beats
                            )
                        )
                    }
                }
            }

            val ch1Obj = obj.optJSONObject("chapterOneState")
            val ch1State = if (ch1Obj != null) {
                val manualEntries = buildList {
                    val arr = ch1Obj.optJSONArray("organizedManual") ?: return@buildList
                    for (i in 0 until arr.length()) {
                        val m = arr.optJSONObject(i) ?: continue
                        add(
                            OrganizedManualEntry(
                                id = m.optString("id"),
                                room = m.optString("room"),
                                controlName = m.optString("controlName"),
                                instruction = m.optString("instruction"),
                                category = enumValueOrNull<ManualEntryCategory>(m.optString("category"))
                                    ?: ManualEntryCategory.PRACTICAL
                            )
                        )
                    }
                }
                ChapterOneState(
                    stage = enumValueOrNull<ChapterOneStage>(ch1Obj.optString("stage")) ?: ChapterOneStage.ARRIVAL,
                    admiredHouse = ch1Obj.optBoolean("admiredHouse", false),
                    metRealtor = ch1Obj.optBoolean("metRealtor", false),
                    mudroomWarned = ch1Obj.optBoolean("mudroomWarned", false),
                    mudroomCleaned = ch1Obj.optBoolean("mudroomCleaned", false),
                    livingAdmired = ch1Obj.optBoolean("livingAdmired", false),
                    notebookFound = ch1Obj.optBoolean("notebookFound", false),
                    fireplaceLit = ch1Obj.optBoolean("fireplaceLit", false),
                    overheadLightsOn = ch1Obj.optBoolean("overheadLightsOn", false),
                    flickerWitnessed = ch1Obj.optBoolean("flickerWitnessed", false),
                    couchInvestigated = ch1Obj.optBoolean("couchInvestigated", false),
                    stealthTvDown = ch1Obj.optBoolean("stealthTvDown", false),
                    telescopeUsed = ch1Obj.optBoolean("telescopeUsed", false),
                    bookshelfAlphabetized = ch1Obj.optBoolean("bookshelfAlphabetized", false),
                    armchairReclined = ch1Obj.optBoolean("armchairReclined", false),
                    kitchenFaucetTested = ch1Obj.optBoolean("kitchenFaucetTested", false),
                    kitchenCabinetsInspected = ch1Obj.optBoolean("kitchenCabinetsInspected", false),
                    kitchenSwitchesTested = ch1Obj.optBoolean("kitchenSwitchesTested", false),
                    pantryDiscovered = ch1Obj.optBoolean("pantryDiscovered", false),
                    pantryRotated = ch1Obj.optBoolean("pantryRotated", false),
                    pantryShelfIndex = ch1Obj.optInt("pantryShelfIndex", 0).coerceIn(0, 3),
                    pantrySpicesSpun = ch1Obj.optBoolean("pantrySpicesSpun", false),
                    pantryJarsExplored = ch1Obj.optBoolean("pantryJarsExplored", false),
                    diningButtonPressed = ch1Obj.optBoolean("diningButtonPressed", false),
                    tableVanished = ch1Obj.optBoolean("tableVanished", false),
                    tableInvestigated = ch1Obj.optBoolean("tableInvestigated", false),
                    dishesRetrieved = ch1Obj.optBoolean("dishesRetrieved", false),
                    upstairsVisited = ch1Obj.optBoolean("upstairsVisited", false),
                    upstairsSwitchATested = ch1Obj.optBoolean("upstairsSwitchATested", false),
                    upstairsSwitchBTested = ch1Obj.optBoolean("upstairsSwitchBTested", false),
                    ladderAccidentTriggered = ch1Obj.optBoolean("ladderAccidentTriggered", false),
                    tissuesFound = ch1Obj.optBoolean("tissuesFound", false),
                    tissuesApplied = ch1Obj.optBoolean("tissuesApplied", false),
                    clinicUnlocked = ch1Obj.optBoolean("clinicUnlocked", false),
                    chapterCompleted = ch1Obj.optBoolean("chapterCompleted", false),
                    notebookPage = ch1Obj.optInt("notebookPage", 0).coerceIn(0, 3),
                    organizedManual = manualEntries
                )
            } else {
                ChapterOneState()
            }

            SavedGameProgress(
                gameMode = mode,
                chapterOneState = ch1State,
                smartHouseView = smartView,
                currentRoomId = currentRoom,
                unlockedRooms = readEnumList("unlockedRooms") { enumValueOrNull<RoomId>(it) }.toSet()
                    .ifEmpty { RoomId.entries.toSet() },
                visitedRooms = readEnumList("visitedRooms") { enumValueOrNull<RoomId>(it) }.toSet()
                    .ifEmpty { setOf(currentRoom) },
                viewingBuildingExterior = obj.optBoolean("viewingBuildingExterior", false),
                fluffRescued = obj.optBoolean("fluffRescued", false),
                inventory = readEnumList("inventory") { enumValueOrNull<ItemId>(it) },
                usedItems = readEnumList("usedItems") { enumValueOrNull<ItemId>(it) }.toSet(),
                placedItemsByHotspot = placedMap,
                solvedPuzzles = readEnumList("solvedPuzzles") { enumValueOrNull<PuzzleType>(it) }.toSet(),
                quarkEnergy = obj.optInt("quarkEnergy", 60).coerceIn(0, 100),
                dessertWorldClueUnlocked = obj.optBoolean("dessertWorldClueUnlocked", false),
                mudroomCollected = readEnumList("mudroomCollected") { enumValueOrNull<MudroomItemId>(it) }.toSet(),
                mudroomPlaced = readEnumList("mudroomPlaced") { enumValueOrNull<MudroomItemId>(it) }.toSet(),
                mudroomActivated = obj.optBoolean("mudroomActivated", false),
                fireplaceLit = obj.optBoolean("fireplaceLit", false),
                pantryOpen = obj.optBoolean("pantryOpen", false),
                bubblesActive = obj.optBoolean("bubblesActive", false),
                apothecarySalveMixed = obj.optBoolean("apothecarySalveMixed", false),
                expressHighScore = obj.optInt("expressHighScore", 0).coerceAtLeast(0),
                expressRewardClaimed = obj.optBoolean("expressRewardClaimed", false),
                houseMiniGameBestScores = buildMap {
                    val hsObj = obj.optJSONObject("houseMiniGameBestScores") ?: return@buildMap
                    val keys = hsObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        enumValueOrNull<HouseMiniGameType>(key)?.let { type ->
                            put(type, hsObj.optInt(key, 0).coerceAtLeast(0))
                        }
                    }
                },
                unlockedPassportStamps = readEnumList("unlockedPassportStamps") { enumValueOrNull<PassportStampId>(it) }.toSet(),
                unlockedPassportBadges = readEnumList("unlockedPassportBadges") { enumValueOrNull<PassportBadgeId>(it) }.toSet(),
                journal = journalEntries,
                dialogueHistory = dialogueEntries
            )
        }.getOrNull()

        private inline fun <reified T : Enum<T>> enumValueOrNull(name: String): T? =
            enumValues<T>().firstOrNull { it.name == name }
    }
}

interface GameProgressStore {
    fun loadProgress(): SavedGameProgress?
    fun saveProgress(progress: SavedGameProgress)
    fun clearProgress()
}

class SharedPrefsGameProgressStore(context: Context) : GameProgressStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadProgress(): SavedGameProgress? {
        val raw = prefs.getString(KEY_SAVE_JSON, null) ?: return null
        return SavedGameProgress.fromJson(raw)
    }

    override fun saveProgress(progress: SavedGameProgress) {
        prefs.edit().putString(KEY_SAVE_JSON, progress.toJson()).apply()
    }

    override fun clearProgress() {
        prefs.edit().remove(KEY_SAVE_JSON).apply()
    }

    companion object {
        const val PREFS_NAME = "faraday_falls_game_progress_prefs"
        const val KEY_SAVE_JSON = "faraday_falls_progress_json_v1"
    }
}

class InMemoryGameProgressStore(
    private var saved: SavedGameProgress? = null
) : GameProgressStore {
    override fun loadProgress(): SavedGameProgress? = saved

    override fun saveProgress(progress: SavedGameProgress) {
        saved = progress
    }

    override fun clearProgress() {
        saved = null
    }
}
