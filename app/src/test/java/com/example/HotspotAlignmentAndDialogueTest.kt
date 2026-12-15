package com.example

import android.content.Context
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.ChapterOneData
import com.example.data.FaradayStoryData
import com.example.data.FaradayWorldData
import com.example.data.SharedPrefsGameProgressStore
import com.example.model.ActiveOverlay
import com.example.model.ChapterOneStage
import com.example.model.ChapterOneState
import com.example.model.DialogueDockZone
import com.example.model.Hotspot
import com.example.model.HotspotKind
import com.example.model.KidsWingSubRoom
import com.example.model.RoomId
import com.example.model.SceneGeometry
import com.example.model.SmartHouseView
import com.example.viewmodel.FaradayGameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HotspotAlignmentAndDialogueTest {

    private fun decodeBoundsAspect(resId: Int): Float {
        val resources = ApplicationProvider.getApplicationContext<Context>().resources
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(resources, resId, opts)
        assertTrue("Drawable $resId must decode positive width", opts.outWidth > 0)
        assertTrue("Drawable $resId must decode positive height", opts.outHeight > 0)
        return opts.outWidth.toFloat() / opts.outHeight.toFloat()
    }

    @Test
    fun `SceneGeometry natural dimensions match decoded drawable aspect ratios for every room, sub-view, exterior, and world map`() {
        assertEquals(
            decodeBoundsAspect(R.drawable.img_world_faraday_map),
            SceneGeometry.WORLD_MAP_SIZE.aspectRatio,
            0.02f
        )

        FaradayStoryData.rooms.forEach { room ->
            when (room.id) {
                RoomId.SMART_HOUSE -> {
                    val viewDrawables = mapOf(
                        SmartHouseView.LIVING_HEARTH to R.drawable.img_room_smart_house_living_hearth,
                        SmartHouseView.KITCHEN_PANTRY to R.drawable.img_room_smart_house_kitchen_pantry,
                        SmartHouseView.GREAT_ROOM to R.drawable.img_room_smart_house_great_room,
                        SmartHouseView.UPSTAIRS_HALLWAY to R.drawable.img_room_smart_house_living_hearth
                    )
                    viewDrawables.forEach { (view, resId) ->
                        val expected = decodeBoundsAspect(resId)
                        val actual = SceneGeometry.activeAspectRatio(
                            roomId = RoomId.SMART_HOUSE,
                            viewingBuildingExterior = false,
                            smartHouseView = view
                        )
                        assertEquals("Aspect ratio mismatch for SMART_HOUSE:$view", expected, actual, 0.02f)
                    }
                }
                RoomId.KIDS_WING -> {
                    val subDrawables = mapOf(
                        KidsWingSubRoom.AURORA_LAB to R.drawable.img_room_kids_ayla_aurora,
                        KidsWingSubRoom.STARRY_NEST to R.drawable.img_room_kids_zoey_stars,
                        KidsWingSubRoom.OCEAN_BATHROOM to R.drawable.img_room_kids_ocean_bath
                    )
                    subDrawables.forEach { (sub, resId) ->
                        val expected = decodeBoundsAspect(resId)
                        val actual = SceneGeometry.activeAspectRatio(
                            roomId = RoomId.KIDS_WING,
                            viewingBuildingExterior = false,
                            kidsWingSubRoom = sub
                        )
                        assertEquals("Aspect ratio mismatch for KIDS_WING:$sub", expected, actual, 0.02f)
                    }
                }
                else -> {
                    val expected = decodeBoundsAspect(room.imageRes)
                    val actual = SceneGeometry.activeAspectRatio(
                        roomId = room.id,
                        viewingBuildingExterior = false
                    )
                    assertEquals("Aspect ratio mismatch for ${room.id}", expected, actual, 0.02f)
                }
            }

            room.exteriorView?.let { ext ->
                val expectedExt = decodeBoundsAspect(ext.imageRes)
                val actualExt = SceneGeometry.activeAspectRatio(
                    roomId = room.id,
                    viewingBuildingExterior = true
                )
                assertEquals("Exterior aspect ratio mismatch for ${room.id}", expectedExt, actualExt, 0.02f)
            }
        }
    }

    @Test
    fun `every Free Explore room, sub-view, exterior, Chapter 1 state, and World Map passes hotspot alignment audit with zero issues`() {
        val allFailures = mutableListOf<String>()

        // 1. Free Explore rooms, sub-views, and exteriors
        FaradayStoryData.rooms.forEach { room ->
            when (room.id) {
                RoomId.SMART_HOUSE -> {
                    listOf(
                        SmartHouseView.LIVING_HEARTH,
                        SmartHouseView.KITCHEN_PANTRY,
                        SmartHouseView.GREAT_ROOM
                    ).forEach { view ->
                        val scoped = room.hotspots.filter { it.smartHouseView == null || it.smartHouseView == view }
                        assertTrue("Expected hotspots for SMART_HOUSE:$view", scoped.isNotEmpty())
                        SceneGeometry.auditHotspots(scoped).forEach { issue ->
                            allFailures += "FREE:SMART_HOUSE:$view -> ${issue.hotspotId}: ${issue.reason}"
                        }
                    }
                }
                RoomId.KIDS_WING -> {
                    KidsWingSubRoom.entries.forEach { sub ->
                        val scoped = room.hotspots.filter { it.kidsWingSubRoom == null || it.kidsWingSubRoom == sub }
                        assertTrue("Expected hotspots for KIDS_WING:$sub", scoped.isNotEmpty())
                        SceneGeometry.auditHotspots(scoped).forEach { issue ->
                            allFailures += "FREE:KIDS_WING:$sub -> ${issue.hotspotId}: ${issue.reason}"
                        }
                    }
                }
                else -> {
                    SceneGeometry.auditHotspots(room.hotspots).forEach { issue ->
                        allFailures += "FREE:${room.id} -> ${issue.hotspotId}: ${issue.reason}"
                    }
                }
            }

            room.exteriorView?.let { ext ->
                SceneGeometry.auditHotspots(ext.hotspots).forEach { issue ->
                    allFailures += "EXT:${room.id} -> ${issue.hotspotId}: ${issue.reason}"
                }
            }
        }

        // 2. Chapter 1 Story Mode hotspots across initial and progressed states
        val ch1States = listOf(
            ChapterOneState(),
            ChapterOneState(
                stage = ChapterOneStage.UPSTAIRS_HALLWAY,
                admiredHouse = true,
                metRealtor = true,
                mudroomCleaned = true,
                livingAdmired = true,
                notebookFound = true,
                fireplaceLit = true,
                overheadLightsOn = true,
                flickerWitnessed = true,
                couchInvestigated = true,
                stealthTvDown = true,
                kitchenCabinetsInspected = true,
                pantryDiscovered = true,
                pantryRotated = true,
                diningButtonPressed = true,
                tableVanished = true,
                tableInvestigated = true,
                dishesRetrieved = true,
                upstairsVisited = true,
                ladderAccidentTriggered = true,
                tissuesFound = true
            )
        )
        val ch1Scenes = listOf(
            RoomId.EXTERIOR to SmartHouseView.LIVING_HEARTH,
            RoomId.PORCH to SmartHouseView.LIVING_HEARTH,
            RoomId.SMART_HOUSE to SmartHouseView.LIVING_HEARTH,
            RoomId.SMART_HOUSE to SmartHouseView.KITCHEN_PANTRY,
            RoomId.SMART_HOUSE to SmartHouseView.GREAT_ROOM,
            RoomId.SMART_HOUSE to SmartHouseView.UPSTAIRS_HALLWAY
        )
        ch1States.forEachIndexed { idx, ch1 ->
            ch1Scenes.forEach { (roomId, view) ->
                val spots = ChapterOneData.storyModeHotspots(roomId, view, ch1).orEmpty()
                SceneGeometry.auditHotspots(spots).forEach { issue ->
                    allFailures += "CH1[$idx]:$roomId:$view -> ${issue.hotspotId}: ${issue.reason}"
                }
            }
        }

        // 3. World Map pins & discovery spots
        FaradayWorldData.locationPins.forEach { pin ->
            if (pin.normX !in 0.02f..0.98f || pin.normY !in 0.02f..0.98f) {
                allFailures += "MAP_PIN:${pin.roomId} out of bounds (${pin.normX}, ${pin.normY})"
            }
        }
        FaradayWorldData.discoverySpots.forEach { spot ->
            if (spot.normX !in 0.02f..0.98f || spot.normY !in 0.02f..0.98f) {
                allFailures += "MAP_SPOT:${spot.id} out of bounds (${spot.normX}, ${spot.normY})"
            }
        }

        assertTrue(
            "Hotspot alignment audit found issues:\n${allFailures.joinToString("\n")}",
            allFailures.isEmpty()
        )
    }

    @Test
    fun `image-anchored projection stays exact across portrait, landscape, desktop, zoom, and pan`() {
        val sampleSpot = Hotspot(
            id = "sample_door",
            label = "Front Door",
            normX = 0.50f,
            normY = 0.60f,
            normWidth = 0.20f,
            normHeight = 0.30f,
            kind = HotspotKind.InspectLore("Door", "Wooden door")
        )
        val normRect = SceneGeometry.hotspotToNormalizedRect(sampleSpot)
        val aspect = SceneGeometry.STANDARD_WIDE_ROOM_SIZE.aspectRatio

        // Desktop 1920x1080 (fit)
        val (deskW, deskH) = SceneGeometry.computeBaseSceneSize(1920f, 1080f, aspect, fillViewport = false)
        assertEquals(aspect, deskW / deskH, 0.001f)
        val deskProjected = SceneGeometry.projectToViewport(normRect, deskW, deskH, 1920f, 1080f)
        assertEquals(deskW * 0.20f, deskProjected.width, 0.5f)
        assertEquals(deskH * 0.30f, deskProjected.height, 0.5f)

        // Mobile portrait 1080x2400 (fill so horizontal pan works without cropping)
        val (portW, portH) = SceneGeometry.computeBaseSceneSize(1080f, 2400f, aspect, fillViewport = true)
        assertEquals(2400f, portH, 0.5f)
        assertEquals(aspect, portW / portH, 0.001f)
        val portProjected = SceneGeometry.projectToViewport(normRect, portW, portH, 1080f, 2400f)
        assertEquals(portW * 0.20f, portProjected.width, 0.5f)
        assertEquals(portH * 0.30f, portProjected.height, 0.5f)

        // Mobile landscape 2400x1080 (fit) + Zoom 2.0x + Pan (+140, -90)
        val (landW, landH) = SceneGeometry.computeBaseSceneSize(2400f, 1080f, aspect, fillViewport = false)
        val unzoomed = SceneGeometry.projectToViewport(normRect, landW, landH, 2400f, 1080f, scale = 1f)
        val zoomedPanned = SceneGeometry.projectToViewport(
            normRect,
            landW,
            landH,
            2400f,
            1080f,
            scale = 2.0f,
            offsetX = 140f,
            offsetY = -90f
        )
        assertEquals(unzoomed.width * 2.0f, zoomedPanned.width, 0.5f)
        assertEquals(unzoomed.height * 2.0f, zoomedPanned.height, 0.5f)
        val unzoomedCenterX = (unzoomed.left + unzoomed.right) * 0.5f
        val zoomedCenterX = (zoomedPanned.left + zoomedPanned.right) * 0.5f
        // normX = 0.50 is at image center, so zooming doesn't shift center X, only pan (+140) does
        assertEquals(unzoomedCenterX + 140f, zoomedCenterX, 0.5f)
    }

    @Test
    fun `computeDialogueDockZone avoids obstructing bottom, top, and tight landscape targets`() {
        val bottomTarget = Hotspot(
            id = "bottom_obj",
            label = "Coffee Table",
            normX = 0.50f,
            normY = 0.78f,
            normWidth = 0.24f,
            normHeight = 0.16f,
            kind = HotspotKind.InspectLore("Table", "Low coffee table")
        )
        val topTarget = Hotspot(
            id = "top_obj",
            label = "Ceiling Hatch",
            normX = 0.50f,
            normY = 0.20f,
            normWidth = 0.24f,
            normHeight = 0.16f,
            kind = HotspotKind.InspectLore("Hatch", "Upper hatch")
        )

        val zoneForBottomTarget = SceneGeometry.computeDialogueDockZone(
            protectedHotspots = listOf(bottomTarget),
            viewportWidth = 1080f,
            viewportHeight = 1920f,
            baseWidth = 1080f,
            baseHeight = 1920f
        )
        assertEquals(DialogueDockZone.TOP, zoneForBottomTarget)

        val zoneForTopTarget = SceneGeometry.computeDialogueDockZone(
            protectedHotspots = listOf(topTarget),
            viewportWidth = 1080f,
            viewportHeight = 1920f,
            baseWidth = 1080f,
            baseHeight = 1920f
        )
        assertEquals(DialogueDockZone.BOTTOM, zoneForTopTarget)

        // Tight landscape screen where protected targets occupy both upper and lower bands
        val upperBandTarget = Hotspot(
            id = "upper_target",
            label = "Upper Switch",
            normX = 0.50f,
            normY = 0.25f,
            normWidth = 0.22f,
            normHeight = 0.22f,
            kind = HotspotKind.InspectLore("Switch", "Upper switch")
        )
        val lowerBandTarget = Hotspot(
            id = "lower_target",
            label = "Lower Lever",
            normX = 0.50f,
            normY = 0.72f,
            normWidth = 0.22f,
            normHeight = 0.22f,
            kind = HotspotKind.InspectLore("Lever", "Lower lever")
        )
        val zoneForTightLandscape = SceneGeometry.computeDialogueDockZone(
            protectedHotspots = listOf(upperBandTarget, lowerBandTarget),
            viewportWidth = 840f,
            viewportHeight = 400f,
            baseWidth = 710f,
            baseHeight = 400f,
            topHudReservePx = 48f,
            bottomTrayReservePx = 56f
        )
        assertEquals(DialogueDockZone.COLLAPSED_CORNER, zoneForTightLandscape)
    }

    @Test
    fun `ViewModel archives dismissed dialogues, minimizes cleanly, reopens from Journal, persists history, and keeps Debug Mode hidden by default`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences(SharedPrefsGameProgressStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
        val store = SharedPrefsGameProgressStore(context)

        val vm = FaradayGameViewModel()
        vm.attachProgressStore(store)
        vm.startNewAdventure()

        // Developer Debug Mode is hidden by default and toggles cleanly
        assertFalse(vm.uiState.value.debugHotspots)
        vm.toggleDebugHotspots()
        assertTrue(vm.uiState.value.debugHotspots)
        vm.toggleDebugHotspots()
        assertFalse(vm.uiState.value.debugHotspots)

        // Trigger a real Chapter 1 dialogue (admiring the heated driveway)
        val driveway = vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_driveway" }
        vm.onHotspotTapped(driveway)
        assertTrue(
            vm.uiState.value.activeOverlay is ActiveOverlay.MessageCard ||
                vm.uiState.value.activeOverlay is ActiveOverlay.DialogueSequenceModal
        )
        assertFalse(vm.uiState.value.dialogueMinimized)

        // Minimize -> expand -> dismiss archives the dialogue into dialogueHistory
        vm.toggleDialogueMinimized()
        assertTrue(vm.uiState.value.dialogueMinimized)
        vm.toggleDialogueMinimized()
        assertFalse(vm.uiState.value.dialogueMinimized)

        vm.dismissOverlay()
        assertEquals(ActiveOverlay.None, vm.uiState.value.activeOverlay)
        assertTrue("Dismissed dialogue should be archived in history", vm.uiState.value.dialogueHistory.isNotEmpty())
        val archived = vm.uiState.value.dialogueHistory.first()

        // Reopen archived dialogue from Journal
        vm.reopenDialogueFromHistory(archived.id)
        val reopened = vm.uiState.value.activeOverlay as? ActiveOverlay.DialogueSequenceModal
        assertTrue("Reopened dialogue should display as DialogueSequenceModal", reopened != null)
        assertEquals(archived.beats, reopened?.beats)

        // Dialogue history persists across sessions via SharedPrefsGameProgressStore
        val vmRestored = FaradayGameViewModel()
        vmRestored.attachProgressStore(SharedPrefsGameProgressStore(context))
        assertTrue(
            "Archived dialogue should persist across sessions",
            vmRestored.uiState.value.dialogueHistory.any { it.title == archived.title && it.beats == archived.beats }
        )
    }
}
