package com.example.data

import android.content.Context
import com.example.model.GameUiState
import com.example.model.ItemId
import com.example.model.JournalEntry
import com.example.model.MudroomItemId
import com.example.model.MudroomState
import com.example.model.PuzzleType
import com.example.model.RoomId
import com.example.model.SmartHousePuzzleState
import org.json.JSONArray
import org.json.JSONObject

/**
 * Snapshot of durable player progress automatically saved across sessions:
 * unlocked/visited buildings, Quark's energy level, completed puzzles (including bakery/oven),
 * inventory, Fluff rescue, journal entries, and Whistle-Stop Express high score.
 */
data class SavedGameProgress(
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
    val journal: List<JournalEntry>
) {
    fun toJson(): String {
        val root = JSONObject()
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
                pantryOpen = pantryOpen,
                fireplaceLit = fireplaceLit
            ),
            kidsWingBubblesActive = bubblesActive,
            apothecarySalveMixed = apothecarySalveMixed,
            whistleStopExpress = base.whistleStopExpress.copy(
                highScore = maxOf(base.whistleStopExpress.highScore, expressHighScore),
                rewardClaimed = expressRewardClaimed
            ),
            journal = journal,
            storyBannerText = banner,
            hasSavedProgress = true
        )
    }

    companion object {
        fun fromState(state: GameUiState): SavedGameProgress = SavedGameProgress(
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
            journal = state.journal.take(40)
        )

        fun fromJson(raw: String): SavedGameProgress? = runCatching {
            val obj = JSONObject(raw)
            val currentRoom = enumValueOrNull<RoomId>(obj.optString("currentRoomId")) ?: RoomId.EXTERIOR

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

            SavedGameProgress(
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
                journal = journalEntries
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
