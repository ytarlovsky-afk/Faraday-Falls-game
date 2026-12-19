package com.example

import android.content.Context
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.FaradayStoryData
import com.example.data.FaradayWorldData
import com.example.data.SharedPrefsExpressHighScoreStore
import com.example.data.SharedPrefsGameProgressStore
import com.example.model.ActiveOverlay
import com.example.model.ChapterOneStage
import com.example.model.ChoiceId
import com.example.model.ExpressDish
import com.example.model.ExpressRegion
import com.example.model.ExpressSpeed
import com.example.model.GameMode
import com.example.model.GeneralGroceryAisle
import com.example.model.GravyTrainDishId
import com.example.model.HouseMiniGameType
import com.example.model.ItemId
import com.example.model.KidsWingSubRoom
import com.example.model.MudroomDropZone
import com.example.model.MudroomItemId
import com.example.model.PassportBadgeId
import com.example.model.PassportStampId
import com.example.model.PuzzleType
import com.example.model.RoomId
import com.example.model.ScreenMode
import com.example.model.SmartHouseView
import com.example.model.WhistleStopExpressState
import com.example.style.StyleConfig
import com.example.ui.components.SceneArchitecturalMasks
import com.example.ui.components.SceneEffectProfile
import com.example.ui.components.TrainConsistOffsets
import com.example.ui.components.sampleWhistleStopTrackPose
import com.example.viewmodel.FaradayGameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Faraday Falls Town`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Faraday Falls Town", appName)
    }

    @Test
    fun `full eight-scene prologue and Fuzz That Changed It All playthrough reaches finale`() {
        val vm = FaradayGameViewModel()
        vm.startFreeExploration()
        vm.travelToRoom(RoomId.EXTERIOR, startAtExterior = false)
        assertEquals(ScreenMode.PLAYING, vm.uiState.value.screenMode)
        assertEquals(GameMode.FREE_EXPLORE, vm.uiState.value.gameMode)
        assertEquals(RoomId.EXTERIOR, vm.uiState.value.currentRoomId)

        // Scene 1: Exterior -> Front Porch
        val exterior = FaradayStoryData.roomFor(RoomId.EXTERIOR)
        vm.onHotspotTapped(exterior.hotspots.first { it.id == "exterior_front_porch" })
        assertEquals(RoomId.PORCH, vm.uiState.value.currentRoomId)

        // Scene 2: Porch -> Mudroom
        val porch = FaradayStoryData.roomFor(RoomId.PORCH)
        vm.onHotspotTapped(porch.hotspots.first { it.id == "porch_open_doorway" })
        assertEquals(RoomId.MUDROOM, vm.uiState.value.currentRoomId)

        // Scene 3: Mudroom — find scattered item, test Flood Gag early activation & reset, then search + drag-drop all 6 items
        val mudroom = FaradayStoryData.roomFor(RoomId.MUDROOM)
        vm.onHotspotTapped(mudroom.hotspots.first { it.id == "mudroom_item_fallen_parka" })
        assertTrue(MudroomItemId.FALLEN_PARKA in vm.uiState.value.mudroomState.collectedItems)
        vm.dropMudroomItemOnZone(MudroomItemId.FALLEN_PARKA, MudroomDropZone.COAT_HOOKS)
        assertTrue(MudroomItemId.FALLEN_PARKA in vm.uiState.value.mudroomState.placedItems)

        // Press system button before all 6 items are organized -> Flood Gag triggers & resets room
        vm.onHotspotTapped(mudroom.hotspots.first { it.id == "mudroom_system_button" })
        assertTrue(vm.uiState.value.mudroomState.isFlooding)
        assertTrue(vm.uiState.value.mudroomState.collectedItems.isEmpty())
        assertTrue(vm.uiState.value.mudroomState.placedItems.isEmpty())
        val floodOverlay = vm.uiState.value.activeOverlay as ActiveOverlay.MessageCard
        assertTrue(floodOverlay.body.contains("Oops! Now everything is wet. Pick up first!"))
        vm.dismissOverlay()
        assertFalse(vm.uiState.value.mudroomState.isFlooding)

        // Search and collect all 6 scattered mudroom items
        val pickupIds = listOf(
            "mudroom_item_fallen_parka",
            "mudroom_item_puffer_coat",
            "mudroom_item_knit_mittens",
            "mudroom_item_plaid_scarf",
            "mudroom_item_snow_boots",
            "mudroom_item_wet_sneakers"
        )
        pickupIds.forEach { id ->
            vm.onHotspotTapped(mudroom.hotspots.first { it.id == id })
        }
        assertEquals(6, vm.uiState.value.mudroomState.collectedItems.size)

        // Dropping an item on the wrong zone keeps it in the tray with helpful feedback
        vm.dropMudroomItemOnZone(MudroomItemId.SNOW_BOOTS, MudroomDropZone.CUBBY_BASKETS)
        assertFalse(MudroomItemId.SNOW_BOOTS in vm.uiState.value.mudroomState.placedItems)

        // Drag-and-drop all 6 items onto their matching zones
        MudroomItemId.entries.forEach { item ->
            vm.dropMudroomItemOnZone(item, item.targetZone)
        }
        assertTrue(vm.uiState.value.mudroomState.allTasksComplete)

        // Safely activate system start -> unlocks Double-Height Living Room
        vm.onHotspotTapped(mudroom.hotspots.first { it.id == "mudroom_system_button" })
        assertTrue(vm.uiState.value.mudroomState.systemActivated)
        assertTrue(PuzzleType.MUDROOM_SYSTEM in vm.uiState.value.solvedPuzzles)
        vm.dismissOverlay()

        vm.onHotspotTapped(mudroom.hotspots.first { it.id == "mudroom_interior_door" })
        assertEquals(RoomId.SMART_HOUSE, vm.uiState.value.currentRoomId)

        // Scene 4: Double-Height Living Room ("The Benevolent Overlord")
        // Verify pantry starts SHUT and fireplace starts UNLIT
        assertFalse(vm.uiState.value.smartHouseState.pantryOpen)
        assertFalse(vm.uiState.value.smartHouseState.fireplaceLit)

        val smartHouse = FaradayStoryData.roomFor(RoomId.SMART_HOUSE)
        vm.onHotspotTapped(smartHouse.hotspots.first { it.id == "house_mudroom_panel" })
        // Push the brass Fireplace Button to ignite the instant hearth
        vm.onHotspotTapped(smartHouse.hotspots.first { it.id == "house_fireplace_button" })
        assertTrue(vm.uiState.value.smartHouseState.fireplaceLit)
        assertTrue(vm.uiState.value.smartHouseState.fireplaceFlickerNonce >= 1)

        // 1st tap on shut pantry opens the door; 2nd tap grabs the Brass Override Key
        vm.onHotspotTapped(smartHouse.hotspots.first { it.id == "house_rotating_pantry" })
        assertTrue(vm.uiState.value.smartHouseState.pantryOpen)
        assertFalse(ItemId.BRASS_OVERRIDE_KEY in vm.uiState.value.inventory)
        vm.onHotspotTapped(smartHouse.hotspots.first { it.id == "house_rotating_pantry" })
        assertTrue(ItemId.SMART_HOUSE_MANUAL in vm.uiState.value.inventory)
        assertTrue(ItemId.BRASS_OVERRIDE_KEY in vm.uiState.value.inventory)

        vm.quickUseItemOnHotspot(ItemId.BRASS_OVERRIDE_KEY, "house_dining_table")
        vm.tapSmartHouseControl(4) // Rogue ceiling ladder decoy resets safely
        assertTrue(vm.uiState.value.smartHouseState.ladderTriggered)
        listOf(0, 1, 2, 3).forEach { vm.tapSmartHouseControl(it) }
        assertTrue(PuzzleType.SMART_HOUSE_PANEL in vm.uiState.value.solvedPuzzles)
        vm.advanceToNextRoomOrFinale()
        assertEquals(RoomId.RISING_SPOON, vm.uiState.value.currentRoomId)

        // Scene 5: The Rising Spoon — rescue Fluff, find Crystallized Honey & Quantum Menu Note, solve Oven Dials
        val risingSpoon = FaradayStoryData.roomFor(RoomId.RISING_SPOON)
        vm.onHotspotTapped(risingSpoon.hotspots.first { it.id == "bakery_snowbank_window" })
        assertTrue(vm.uiState.value.fluffRescued)
        vm.onHotspotTapped(risingSpoon.hotspots.first { it.id == "bakery_honey_jars" })
        vm.onHotspotTapped(risingSpoon.hotspots.first { it.id == "bakery_quantum_note" })
        assertTrue(ItemId.CRYSTALLIZED_HONEY in vm.uiState.value.inventory)

        vm.selectOrInspectInventoryItem(ItemId.CRYSTALLIZED_HONEY)
        vm.onHotspotTapped(risingSpoon.hotspots.first { it.id == "bakery_opinionated_oven" })
        vm.cycleOvenDial(0, -2)
        vm.cycleOvenDial(1, 1)
        vm.cycleOvenDial(2, -1)
        vm.cycleOvenDial(3, 2)
        vm.submitOvenDialCode()
        assertTrue(PuzzleType.OVEN_DIAL_LOCK in vm.uiState.value.solvedPuzzles)
        vm.advanceToNextRoomOrFinale()
        assertEquals(RoomId.GRAVY_TRAIN, vm.uiState.value.currentRoomId)

        // Scene 6: The Gravy Train — select food from train for kids, food from ends for Finn, then chime Tuscan(0), Dessert(2), Irish(1), Frost(3)
        val gravyTrain = FaradayStoryData.roomFor(RoomId.GRAVY_TRAIN)
        vm.onHotspotTapped(gravyTrain.hotspots.first { it.id == "train_shelves" })
        vm.selectOrInspectInventoryItem(ItemId.CONDUCTOR_KEY)

        // Attempting Track Chimes before serving dinner prompts meal selection first
        vm.onHotspotTapped(gravyTrain.hotspots.first { it.id == "train_chime_box" })
        assertTrue(vm.uiState.value.activeOverlay is ActiveOverlay.MessageCard)
        vm.dismissOverlay()

        // 1. Select food from the passing Tuscan train for Ayla & Zoey
        vm.onHotspotTapped(gravyTrain.hotspots.first { it.id == "train_pasta_cars" })
        assertEquals(ActiveOverlay.GravyTrainKidsModal, vm.uiState.value.activeOverlay)
        vm.selectGravyTrainKidsDish(GravyTrainDishId.LYRA_CHEESE_RAVIOLI) // decoy for kids
        assertFalse(vm.uiState.value.gravyTrainMealState.aylaServed)
        vm.selectGravyTrainKidsDish(GravyTrainDishId.AYLA_SPAGHETTI)
        vm.selectGravyTrainKidsDish(GravyTrainDishId.ZOEY_BUTTERED_PENNE)
        vm.selectGravyTrainKidsDish(GravyTrainDishId.ZOEY_MARINARA_RIGATONI)
        vm.selectGravyTrainKidsDish(GravyTrainDishId.ZOEY_MEAT_FUSILLI)
        assertTrue(vm.uiState.value.gravyTrainMealState.kidsMealComplete)

        // 2. Select food from the General Pickup track ends for Finn
        vm.onHotspotTapped(gravyTrain.hotspots.first { it.id == "train_pickup_ends" })
        assertEquals(ActiveOverlay.GravyTrainFinnModal, vm.uiState.value.activeOverlay)
        vm.selectGravyTrainFinnDish(GravyTrainDishId.END_FRIED_RICE) // alt dish
        assertEquals(0, vm.uiState.value.gravyTrainMealState.finnDishCount)
        vm.selectGravyTrainFinnDish(GravyTrainDishId.FINN_STREET_TACOS)
        vm.selectGravyTrainFinnDish(GravyTrainDishId.FINN_SUSHI_ROLL)
        vm.selectGravyTrainFinnDish(GravyTrainDishId.FINN_SHEPHERDS_PIE)
        assertTrue(vm.uiState.value.gravyTrainMealState.finnMealComplete)
        assertTrue(vm.uiState.value.gravyTrainMealState.allMealsServed)
        vm.dismissOverlay()

        vm.selectOrInspectInventoryItem(ItemId.CONDUCTOR_KEY)
        vm.onHotspotTapped(gravyTrain.hotspots.first { it.id == "train_chime_box" })
        listOf(0, 2, 1, 3).forEach { vm.tapTrainBell(it) }
        assertTrue(PuzzleType.TRAIN_CHIMES in vm.uiState.value.solvedPuzzles)
        assertTrue(ItemId.COPPER_LEAD in vm.uiState.value.inventory)
        vm.advanceToNextRoomOrFinale()
        assertEquals(RoomId.SECRET_LAB, vm.uiState.value.currentRoomId)

        // Scene 7: Secret Basement Lab — grab Ridge Crystal, install Copper Lead, flip Mudroom(0), Bedrock(2), Aurora(3)
        val secretLab = FaradayStoryData.roomFor(RoomId.SECRET_LAB)
        vm.onHotspotTapped(secretLab.hotspots.first { it.id == "lab_crystal_vein" })
        vm.selectOrInspectInventoryItem(ItemId.COPPER_LEAD)
        vm.onHotspotTapped(secretLab.hotspots.first { it.id == "lab_bedrock_panel" })
        vm.flipBedrockSwitch(0)
        vm.flipBedrockSwitch(2)
        vm.flipBedrockSwitch(3)
        assertTrue(PuzzleType.BEDROCK_SWITCHBOARD in vm.uiState.value.solvedPuzzles)
        vm.advanceToNextRoomOrFinale()
        assertEquals(RoomId.MAIN_STREET, vm.uiState.value.currentRoomId)

        // Scene 8: Main Street — grab Tom's Two-Rock Charm, make Toast choice, place Crystal & Charm, align Resonant Rings
        val mainStreet = FaradayStoryData.roomFor(RoomId.MAIN_STREET)
        vm.onHotspotTapped(mainStreet.hotspots.first { it.id == "square_apothecary_store" })
        val toastChoice = FaradayStoryData.choices[ChoiceId.MAIN_STREET_TOAST]!!.options.first()
        vm.makeStoryChoice(ChoiceId.MAIN_STREET_TOAST, toastChoice)
        vm.quickUseItemOnHotspot(ItemId.RIDGE_CRYSTAL, "square_grand_tree")
        vm.quickUseItemOnHotspot(ItemId.MINERAL_CHARM, "square_grand_tree")
        repeat(2) { vm.rotateResonantRing(0) }
        repeat(3) { vm.rotateResonantRing(1) }
        repeat(2) { vm.rotateResonantRing(2) }
        assertTrue(PuzzleType.RESONANT_RINGS in vm.uiState.value.solvedPuzzles)

        vm.advanceToNextRoomOrFinale()
        assertEquals(ScreenMode.FINALE, vm.uiState.value.screenMode)
    }

    @Test
    fun `playable Faraday Falls world explores outdoor spots and enters Kids Wing and Toms Apothecary`() {
        val vm = FaradayGameViewModel()
        vm.openPlayableWorld()
        assertEquals(ScreenMode.WORLD_MAP, vm.uiState.value.screenMode)

        // Walk Lyra & Fluff across town and discover an outdoor book landmark
        vm.updateWorldPlayerPosition(0.24f, 0.22f, facingRight = false)
        assertEquals(0.24f, vm.uiState.value.worldMapState.playerX, 0.001f)
        val thinkTankSpot = FaradayWorldData.discoverySpots.first { it.id == "disc_think_tank" }
        vm.discoverWorldSpot(thinkTankSpot)
        assertTrue("disc_think_tank" in vm.uiState.value.worldMapState.discoveredSpots)
        assertEquals(thinkTankSpot, vm.uiState.value.worldMapState.activeDiscovery)
        vm.dismissWorldDiscovery()
        assertEquals(null, vm.uiState.value.worldMapState.activeDiscovery)

        // Enter Chapter 3-4 Upstairs Kids' Wing directly from the playable world
        vm.enterRoomFromWorld(RoomId.KIDS_WING)
        assertEquals(ScreenMode.PLAYING, vm.uiState.value.screenMode)
        assertEquals(RoomId.KIDS_WING, vm.uiState.value.currentRoomId)
        val kidsWing = FaradayStoryData.roomFor(RoomId.KIDS_WING)
        vm.onHotspotTapped(kidsWing.hotspots.first { it.id == "kids_secret_tunnel" })
        assertTrue("kids_secret_tunnel" in vm.uiState.value.inspectedHotspots)
        vm.onHotspotTapped(kidsWing.hotspots.first { it.id == "kids_bubble_bathroom" })
        assertTrue(vm.uiState.value.kidsWingBubblesActive)

        // Step back out to the world and visit Chapter 11 Tom's Apothecary
        vm.openPlayableWorld()
        assertEquals(ScreenMode.WORLD_MAP, vm.uiState.value.screenMode)
        vm.enterRoomFromWorld(RoomId.APOTHECARY)
        assertEquals(RoomId.APOTHECARY, vm.uiState.value.currentRoomId)
        val apothecary = FaradayStoryData.roomFor(RoomId.APOTHECARY)
        vm.onHotspotTapped(apothecary.hotspots.first { it.id == "apothecary_glowing_cellar" })
        assertTrue("apothecary_glowing_cellar" in vm.uiState.value.inspectedHotspots)
        vm.onHotspotTapped(apothecary.hotspots.first { it.id == "apothecary_salve_bench" })
        assertTrue(vm.uiState.value.apothecarySalveMixed)
        assertTrue(ItemId.MINERAL_CHARM in vm.uiState.value.inventory)
    }

    @Test
    fun `storefront exterior opens before interior, Exit Building returns outside, and Back to Map preserves position and zoom`() {
        val vm = FaradayGameViewModel()
        vm.openPlayableWorld()

        // Open Town Tour unlocks every town location right from the start
        assertEquals(RoomId.entries.toSet(), vm.uiState.value.unlockedRooms)

        // Move Lyra & Fluff and adjust zoom on the overworld map
        vm.updateWorldPlayerPosition(0.31f, 0.58f, facingRight = true)
        vm.updateWorldZoomScale(1.85f)

        // Verify all 4 Main Street establishments show their storefront exterior first
        val storefrontRooms = listOf(
            RoomId.RISING_SPOON to "ext_rising_spoon_door",
            RoomId.APOTHECARY to "ext_pebble_pestle_door",
            RoomId.CLOCKWORK_MERCANTILE to "ext_clockwork_mercantile_door",
            RoomId.GRAVY_TRAIN to "ext_whistle_stop_door"
        )
        for ((roomId, doorId) in storefrontRooms) {
            vm.enterRoomFromWorld(roomId)
            assertEquals(ScreenMode.PLAYING, vm.uiState.value.screenMode)
            assertEquals(roomId, vm.uiState.value.currentRoomId)
            assertTrue("Expected exterior view first for $roomId", vm.uiState.value.isShowingBuildingExterior)
            assertFalse(vm.uiState.value.canExitToBuildingExterior)

            // Tap the front door hotspot to step inside
            val doorHotspot = vm.uiState.value.activeSceneHotspots.first { it.id == doorId }
            vm.onHotspotTapped(doorHotspot)
            assertFalse("Expected interior view after tapping front door for $roomId", vm.uiState.value.isShowingBuildingExterior)
            assertTrue(vm.uiState.value.canExitToBuildingExterior)

            // Exit Building returns smoothly back to the storefront exterior
            vm.exitBuildingToExterior()
            assertTrue("Expected Exit Building to return to storefront exterior for $roomId", vm.uiState.value.isShowingBuildingExterior)

            // Back to Map preserves player position and zoom level
            vm.openPlayableWorld()
            assertEquals(ScreenMode.WORLD_MAP, vm.uiState.value.screenMode)
            assertEquals(0.31f, vm.uiState.value.worldMapState.playerX, 0.001f)
            assertEquals(0.58f, vm.uiState.value.worldMapState.playerY, 0.001f)
            assertEquals(1.85f, vm.uiState.value.worldMapState.zoomScale ?: 0f, 0.001f)
        }
    }

    @Test
    fun `every room exterior sub-room and world map drawable decodes to a valid bitmap`() {
        val resources = ApplicationProvider.getApplicationContext<Context>().resources
        val allDrawables = buildList {
            add(R.drawable.img_world_faraday_map)
            add(R.drawable.img_room_smart_house_great_room)
            add(R.drawable.img_room_smart_house_kitchen_pantry)
            add(R.drawable.img_room_smart_house_living_hearth)
            add(R.drawable.img_room_kids_ayla_aurora)
            add(R.drawable.img_room_kids_zoey_stars)
            add(R.drawable.img_room_kids_ocean_bath)
            add(R.drawable.img_room_master_suite)
            add(R.drawable.img_room_little_sprouts_depot)
            add(R.drawable.img_room_sledding_hill)
            add(R.drawable.img_pantry_bay_cocoa_spices)
            add(R.drawable.img_pantry_bay_honey_coffee)
            add(R.drawable.img_pantry_bay_alpine_baking)
            FaradayStoryData.rooms.forEach { room ->
                add(room.imageRes)
                room.exteriorView?.let { add(it.imageRes) }
            }
        }.distinct()

        allDrawables.forEach { resId ->
            val name = resources.getResourceEntryName(resId)
            val bitmap = BitmapFactory.decodeResource(resources, resId)
            assertNotNull("Failed to decode drawable $name", bitmap)
            assertTrue("Decoded width invalid for $name", bitmap.width > 0)
            assertTrue("Decoded height invalid for $name", bitmap.height > 0)
        }
    }

    @Test
    fun `StyleConfig registers all 10 canonical assets and assembles consistent prompts`() {
        val resources = ApplicationProvider.getApplicationContext<Context>().resources
        val expectedAssets = listOf(
            "17601.png" to "Whistle-Stop World Kitchen",
            "17602.png" to "Sterling Rock Lab",
            "17599.png" to "The Little Sprouts Depot",
            "17598.png" to "Faraday Falls General Grocery",
            "17597.png" to "Faraday Falls Apothecary",
            "17596.png" to "The Rising Spoon",
            "17595.png" to "Sterling Living Room",
            "17594.png" to "Sterling Kitchen",
            "17588.png" to "Sterling Mudroom",
            "17587.png" to "Sterling Bathroom"
        )
        assertEquals(10, StyleConfig.canonicalReferences.size)
        expectedAssets.forEach { (assetId, title) ->
            val ref = StyleConfig.referenceByAssetId(assetId)
            assertNotNull("Missing canonical reference $assetId", ref)
            assertEquals(title, ref!!.landmarkTitle)
            val bitmap = BitmapFactory.decodeResource(resources, ref.drawableRes)
            assertNotNull("Canonical drawable failed to decode for $assetId", bitmap)
        }

        // Verify TOWN_WARM vs SMART_TWILIGHT palette assignment & prompt assembly order
        val warmSpec = StyleConfig.assemblePrompt(
            roomId = RoomId.CLOCKWORK_MERCANTILE,
            sceneDescription = "Close-up of brass rotating grocery carousel gears.",
            quarkCharged = true,
            gateOpen = false
        )
        assertEquals("17598.png", warmSpec.referenceAsset.assetId)
        assertEquals(StyleConfig.PaletteChip.TOWN_WARM, warmSpec.paletteChip)
        assertTrue(warmSpec.fullPrompt.startsWith(StyleConfig.MASTER_STYLE_ANCHOR))
        assertTrue(warmSpec.fullPrompt.contains(StyleConfig.PaletteChip.TOWN_WARM.promptFragment))
        assertTrue(warmSpec.fullPrompt.contains(StyleConfig.StateChip.QUARK_CHARGED.promptFragment))
        assertTrue(warmSpec.fullPrompt.contains(StyleConfig.StateChip.GATE_SEALED.promptFragment))

        val twilightSpec = StyleConfig.assemblePrompt(
            roomId = RoomId.MUDROOM,
            quarkCharged = false,
            gateOpen = true
        )
        assertEquals("17588.png", twilightSpec.referenceAsset.assetId)
        assertEquals(StyleConfig.PaletteChip.SMART_TWILIGHT, twilightSpec.paletteChip)
        assertTrue(twilightSpec.fullPrompt.startsWith(StyleConfig.MASTER_STYLE_ANCHOR))
        assertTrue(twilightSpec.fullPrompt.contains(StyleConfig.PaletteChip.SMART_TWILIGHT.promptFragment))
        assertTrue(twilightSpec.fullPrompt.contains(StyleConfig.StateChip.QUARK_LOW_POWER.promptFragment))
        assertTrue(twilightSpec.fullPrompt.contains(StyleConfig.StateChip.GATE_OPEN.promptFragment))

        // Verify direct Sterling House interior navigation across all 5 canonical Sterling rooms
        val vm = FaradayGameViewModel()
        vm.navigateToSterlingRoom(RoomId.SMART_HOUSE, smartHouseView = SmartHouseView.LIVING_HEARTH)
        assertEquals("17595.png", StyleConfig.closestReferenceFor(vm.uiState.value.currentRoomId, vm.uiState.value.smartHouseState.activeView, vm.uiState.value.kidsWingSubRoom).assetId)
        vm.navigateToSterlingRoom(RoomId.SMART_HOUSE, smartHouseView = SmartHouseView.KITCHEN_PANTRY)
        assertEquals("17594.png", StyleConfig.closestReferenceFor(vm.uiState.value.currentRoomId, vm.uiState.value.smartHouseState.activeView, vm.uiState.value.kidsWingSubRoom).assetId)
        vm.navigateToSterlingRoom(RoomId.MUDROOM)
        assertEquals("17588.png", StyleConfig.closestReferenceFor(vm.uiState.value.currentRoomId, vm.uiState.value.smartHouseState.activeView, vm.uiState.value.kidsWingSubRoom).assetId)
        vm.navigateToSterlingRoom(RoomId.KIDS_WING, kidsWingSubRoom = KidsWingSubRoom.OCEAN_BATHROOM)
        assertEquals("17587.png", StyleConfig.closestReferenceFor(vm.uiState.value.currentRoomId, vm.uiState.value.smartHouseState.activeView, vm.uiState.value.kidsWingSubRoom).assetId)
        vm.navigateToSterlingRoom(RoomId.SECRET_LAB)
        assertEquals("17602.png", StyleConfig.closestReferenceFor(vm.uiState.value.currentRoomId, vm.uiState.value.smartHouseState.activeView, vm.uiState.value.kidsWingSubRoom).assetId)
    }

    @Test
    fun `SceneEffectProfile maps all 10 canonical scenes and interactive grocery and mudroom triggers update state`() {
        val resolvedProfiles = listOf(
            SceneEffectProfile.resolve(RoomId.GRAVY_TRAIN, false, SmartHouseView.GREAT_ROOM, KidsWingSubRoom.AURORA_LAB),
            SceneEffectProfile.resolve(RoomId.SECRET_LAB, false, SmartHouseView.GREAT_ROOM, KidsWingSubRoom.AURORA_LAB),
            SceneEffectProfile.resolve(RoomId.LITTLE_SPROUTS_DEPOT, false, SmartHouseView.GREAT_ROOM, KidsWingSubRoom.AURORA_LAB),
            SceneEffectProfile.resolve(RoomId.CLOCKWORK_MERCANTILE, false, SmartHouseView.GREAT_ROOM, KidsWingSubRoom.AURORA_LAB),
            SceneEffectProfile.resolve(RoomId.APOTHECARY, false, SmartHouseView.GREAT_ROOM, KidsWingSubRoom.AURORA_LAB),
            SceneEffectProfile.resolve(RoomId.RISING_SPOON, false, SmartHouseView.GREAT_ROOM, KidsWingSubRoom.AURORA_LAB),
            SceneEffectProfile.resolve(RoomId.SMART_HOUSE, false, SmartHouseView.LIVING_HEARTH, KidsWingSubRoom.AURORA_LAB),
            SceneEffectProfile.resolve(RoomId.SMART_HOUSE, false, SmartHouseView.KITCHEN_PANTRY, KidsWingSubRoom.AURORA_LAB),
            SceneEffectProfile.resolve(RoomId.MUDROOM, false, SmartHouseView.GREAT_ROOM, KidsWingSubRoom.AURORA_LAB),
            SceneEffectProfile.resolve(RoomId.KIDS_WING, false, SmartHouseView.GREAT_ROOM, KidsWingSubRoom.OCEAN_BATHROOM)
        )
        assertEquals(SceneEffectProfile.entries, resolvedProfiles)
        assertEquals(null, SceneEffectProfile.resolve(RoomId.CLOCKWORK_MERCANTILE, true, SmartHouseView.GREAT_ROOM, KidsWingSubRoom.AURORA_LAB))

        // Interactive General Grocery Aisle Control console triggers 2s gear/arrow spin
        val vm = FaradayGameViewModel()
        vm.selectGroceryAisle(GeneralGroceryAisle.BAKING)
        assertEquals(GeneralGroceryAisle.BAKING, vm.uiState.value.mercantileSelectedAisle)
        assertEquals(1, vm.uiState.value.mercantileSpinNonce)
        assertTrue(vm.uiState.value.mercantileCarouselSpun)

        // Interactive Mudroom Flood & Drain sequence increments nonce and completes cleanly
        vm.navigateToSterlingRoom(RoomId.MUDROOM)
        val mudroom = FaradayStoryData.roomFor(RoomId.MUDROOM)
        vm.onHotspotTapped(mudroom.hotspots.first { it.id == "mudroom_system_button" })
        assertTrue(vm.uiState.value.mudroomState.isFlooding)
        assertEquals(1, vm.uiState.value.mudroomState.floodSequenceNonce)
        vm.completeMudroomFloodSequence()
        assertFalse(vm.uiState.value.mudroomState.isFlooding)
    }

    @Test
    fun `Whistle-Stop Express tracks launch mini-game, collect dishes, return empty plates, and award Quark energy and Dessert World clue`() {
        val vm = FaradayGameViewModel()
        vm.enterRoomFromWorld(RoomId.GRAVY_TRAIN)
        vm.enterBuildingInterior()

        val gravyRoom = FaradayStoryData.roomFor(RoomId.GRAVY_TRAIN)
        val trackIds = listOf("track_mexico", "track_italia", "track_ireland", "track_china")
        trackIds.forEach { trackId ->
            val spot = gravyRoom.hotspots.firstOrNull { it.id == trackId }
            assertNotNull("Expected clickable track hotspot $trackId", spot)
        }

        // Clicking any of the four booth train tracks opens Whistle-Stop Express on Order #1 (2 dishes)
        vm.onHotspotTapped(gravyRoom.hotspots.first { it.id == "track_mexico" })
        val initialExpress = vm.uiState.value.whistleStopExpress
        assertTrue(initialExpress.isActive)
        assertEquals(1, initialExpress.currentOrderNumber)
        assertEquals(2, initialExpress.targetDishes.size)
        assertEquals(0, initialExpress.ordersCompleted)
        assertEquals(0, initialExpress.highScore)
        assertEquals(1.0f, initialExpress.speedMultiplier, 0.001f)
        assertEquals(0, initialExpress.emptyPlatesReturned)
        assertEquals(3, initialExpress.emptyPlatesRemaining)
        assertEquals(ExpressSpeed.LOCAL_EXPRESS, initialExpress.speed)

        // Speed toggle switches between Local Express and Bullet Train
        vm.toggleWhistleStopSpeed()
        assertEquals(ExpressSpeed.BULLET_TRAIN, vm.uiState.value.whistleStopExpress.speed)
        vm.toggleWhistleStopSpeed()
        assertEquals(ExpressSpeed.LOCAL_EXPRESS, vm.uiState.value.whistleStopExpress.speed)

        // Clicking a mismatched inbound car lets out a steam puff without collecting it
        val mismatchCar = vm.uiState.value.whistleStopExpress.cars.first { car ->
            !car.isOutboundFlatcar && car.dish !in vm.uiState.value.whistleStopExpress.targetDishes
        }
        vm.tapExpressTrainCar(mismatchCar.id, 0.25f, 0.55f)
        assertNotNull(vm.uiState.value.whistleStopExpress.steamPuff)
        assertTrue(vm.uiState.value.whistleStopExpress.collectedDishes.isEmpty())

        // Clicking all matching inbound cars for Order #1 collects them onto the tray with flying cloche animation
        val matchingCars = vm.uiState.value.whistleStopExpress.cars.filter { car ->
            !car.isOutboundFlatcar && car.dish in vm.uiState.value.whistleStopExpress.targetDishes
        }
        assertEquals(initialExpress.targetDishes.size, matchingCars.size)
        matchingCars.forEach { car ->
            vm.tapExpressTrainCar(car.id, 0.40f, 0.60f)
        }
        assertEquals(initialExpress.targetDishes.size, vm.uiState.value.whistleStopExpress.collectedDishes.size)
        assertNotNull(vm.uiState.value.whistleStopExpress.flyingDish)
        assertFalse(vm.uiState.value.whistleStopExpress.isOrderComplete)

        // Loading 3 empty plates onto outbound return flatcars increments Empty Plates Returned to 3/3
        val outboundCars = vm.uiState.value.whistleStopExpress.cars.filter { it.isOutboundFlatcar }
        assertEquals(4, outboundCars.size)
        val energyBefore = vm.uiState.value.quarkEnergy
        assertFalse(vm.uiState.value.dessertWorldClueUnlocked)

        // Load first plate by selecting plate stack + tapping return car, next two via drag-and-drop callback
        vm.toggleExpressPlateSelection()
        assertTrue(vm.uiState.value.whistleStopExpress.selectedPlateFromTray)
        vm.tapExpressTrainCar(outboundCars[0].id, 0.20f, 0.62f)
        assertEquals(1, vm.uiState.value.whistleStopExpress.emptyPlatesReturned)

        vm.loadEmptyPlateOntoFlatcar(outboundCars[1].id)
        vm.loadEmptyPlateOntoFlatcar(outboundCars[2].id)
        assertEquals(3, vm.uiState.value.whistleStopExpress.emptyPlatesReturned)
        assertEquals(0, vm.uiState.value.whistleStopExpress.emptyPlatesRemaining)
        assertTrue(vm.uiState.value.whistleStopExpress.isOrderComplete)
        assertTrue(vm.uiState.value.whistleStopExpress.rewardClaimed)
        assertEquals(1, vm.uiState.value.whistleStopExpress.ordersCompleted)
        assertEquals(1, vm.uiState.value.whistleStopExpress.highScore)
        assertTrue(vm.uiState.value.whistleStopExpress.isNewHighScore)

        // Completing both dishes and plates awards +20 Quark energy and unlocks Dessert World Clue Token
        assertEquals(energyBefore + 20, vm.uiState.value.quarkEnergy)
        assertTrue(vm.uiState.value.dessertWorldClueUnlocked)
        assertTrue(vm.uiState.value.journal.any { it.title.contains("Dessert World Clue Token") })
    }

    @Test
    fun `Whistle-Stop Express scales order length up to 6, speeds up smoothly with cap, persists high score, and resets run cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences(SharedPrefsExpressHighScoreStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()

        val store = SharedPrefsExpressHighScoreStore(context)
        val vm = FaradayGameViewModel()
        vm.attachHighScoreStore(store)
        vm.openWhistleStopExpress(resetOrder = false)

        // Verify progressive order length across Orders 1..8 and guaranteed solvability on active cars
        val expectedCounts = listOf(2, 2, 3, 3, 4, 5, 6, 6)
        var lastSpeedMultiplier = 0.99f
        expectedCounts.forEachIndexed { index, expectedCount ->
            val orderNum = index + 1
            val exp = vm.uiState.value.whistleStopExpress
            assertEquals("Order #$orderNum number", orderNum, exp.currentOrderNumber)
            assertEquals("Order #$orderNum dish count", expectedCount, exp.targetDishes.size)
            assertTrue("Speed multiplier should increase smoothly", exp.speedMultiplier > lastSpeedMultiplier)
            lastSpeedMultiplier = exp.speedMultiplier

            // Every required dish must exist on an active inbound train car
            val activeDishes = exp.cars.filter { !it.isOutboundFlatcar }.mapNotNull { it.dish }.toSet()
            assertTrue("Order #$orderNum dishes must spawn on trains", exp.targetDishes.all { it in activeDishes })

            // Complete all target dishes + 3 empty plates
            exp.targetDishes.forEach { dish ->
                val car = vm.uiState.value.whistleStopExpress.cars.first { !it.isOutboundFlatcar && it.dish == dish }
                vm.tapExpressTrainCar(car.id, 0.35f, 0.58f)
            }
            val returnCars = vm.uiState.value.whistleStopExpress.cars.filter { it.isOutboundFlatcar }
            vm.loadEmptyPlateOntoFlatcar(returnCars[0].id)
            vm.loadEmptyPlateOntoFlatcar(returnCars[1].id)
            vm.loadEmptyPlateOntoFlatcar(returnCars[2].id)

            val after = vm.uiState.value.whistleStopExpress
            assertTrue(after.isOrderComplete)
            assertEquals(orderNum, after.ordersCompleted)
            assertEquals(orderNum, after.highScore)
            assertTrue(after.isNewHighScore)
            assertEquals(orderNum, store.getHighScore())

            // Advance to next order
            vm.openWhistleStopExpress(resetOrder = true)
        }

        // Verify progressive train speed-up caps cleanly at MAX_SPEED_MULTIPLIER
        assertEquals(
            WhistleStopExpressState.MAX_SPEED_MULTIPLIER,
            WhistleStopExpressState.speedMultiplierFor(ordersCompleted = 30),
            0.0001f
        )

        // Resetting the run resets Orders Completed to 0 and speed to 1.00x while keeping saved High Score intact
        vm.resetWhistleStopRun()
        val afterReset = vm.uiState.value.whistleStopExpress
        assertEquals(0, afterReset.ordersCompleted)
        assertEquals(1, afterReset.currentOrderNumber)
        assertEquals(2, afterReset.targetDishes.size)
        assertEquals(1.0f, afterReset.speedMultiplier, 0.001f)
        assertEquals(8, afterReset.highScore)
        assertFalse(afterReset.isNewHighScore)

        // A brand-new ViewModel session reloads the persisted High Score from SharedPreferences
        val nextSessionVm = FaradayGameViewModel()
        nextSessionVm.attachHighScoreStore(SharedPrefsExpressHighScoreStore(context))
        assertEquals(8, nextSessionVm.uiState.value.whistleStopExpress.highScore)
    }

    @Test
    fun `architectural snow masks, hearth firebox bounds, and perspective-scaled miniature trains stay within exact boundaries`() {
        // 1. All 5 snowy-window rooms define exact non-empty glass pane polygons strictly inside [0..1]
        val allWindowSets = listOf(
            SceneArchitecturalMasks.livingRoomWindowPolygons,
            SceneArchitecturalMasks.kitchenWindowPolygons,
            SceneArchitecturalMasks.risingSpoonWindowPolygons,
            SceneArchitecturalMasks.generalGroceryWindowPolygons,
            SceneArchitecturalMasks.apothecaryWindowPolygons
        )
        allWindowSets.forEach { polygons ->
            assertTrue(polygons.isNotEmpty())
            polygons.forEach { poly ->
                assertTrue("Window polygon needs >= 3 vertices", poly.size >= 3)
                poly.forEach { pt ->
                    assertTrue(pt.x in 0f..1f && pt.y in 0f..1f)
                }
            }
        }
        // Living Room cathedral windows stay strictly on the left wall (x <= 0.25) so zero snow enters the room
        assertTrue(SceneArchitecturalMasks.livingRoomWindowPolygons.flatten().all { it.x <= 0.25f && it.y <= 0.74f })

        // 2. Living Room stone firebox and Rising Spoon brick oven mouth stay strictly inside their openings
        val firebox = SceneArchitecturalMasks.livingRoomFireboxBounds
        assertTrue(firebox.left >= 0.52f && firebox.right <= 0.63f)
        assertTrue(firebox.top >= 0.62f && firebox.bottom <= 0.73f)

        val ovenMouth = SceneArchitecturalMasks.risingSpoonOvenMouthBounds
        assertTrue(ovenMouth.left >= 0.42f && ovenMouth.right <= 0.61f)
        assertTrue(ovenMouth.top >= 0.34f && ovenMouth.bottom <= 0.51f)

        // 3. Coupled miniature trains scale larger in perspective at front U-bend than at back brick tunnels
        ExpressRegion.entries.forEach { region ->
            val backTunnelPose = sampleWhistleStopTrackPose(region, 0.08f)
            val frontUBendPose = sampleWhistleStopTrackPose(region, 0.50f)
            assertTrue(
                "Expected front U-bend scale > back tunnel scale for $region",
                frontUBendPose.perspectiveScale > backTunnelPose.perspectiveScale + 0.35f
            )
            assertTrue(frontUBendPose.position.y > backTunnelPose.position.y + 0.18f)
        }
        assertTrue(TrainConsistOffsets.LOCOMOTIVE < TrainConsistOffsets.DISH_CAR_1)
        assertTrue(TrainConsistOffsets.DISH_CAR_1 < TrainConsistOffsets.DISH_CAR_2)
        assertTrue(TrainConsistOffsets.DISH_CAR_2 < TrainConsistOffsets.RETURN_FLATCAR)
        assertTrue(TrainConsistOffsets.RETURN_FLATCAR < TrainConsistOffsets.CABOOSE)
    }

    @Test
    fun `Whistle-Stop World Kitchen has 4 counters (Mexico, Italia, Ireland, China), aligns all Irish dishes to Ireland, and removes Paris`() {
        assertEquals(
            listOf(ExpressRegion.MEXICO, ExpressRegion.ITALIA, ExpressRegion.IRELAND, ExpressRegion.CHINA),
            ExpressRegion.entries
        )
        assertFalse(ExpressRegion.entries.any { it.name.contains("PARIS", ignoreCase = true) || it.label.contains("Paris", ignoreCase = true) })

        val mexicanDishes = ExpressDish.entries.filter { it.region == ExpressRegion.MEXICO }.toSet()
        assertEquals(
            setOf(
                ExpressDish.ENCHILADAS,
                ExpressDish.SOPES,
                ExpressDish.QUESADILLAS,
                ExpressDish.TACOS,
                ExpressDish.TAMALES,
                ExpressDish.ELOTE,
                ExpressDish.CHURROS
            ),
            mexicanDishes
        )

        val irishDishes = ExpressDish.entries.filter { it.region == ExpressRegion.IRELAND }.toSet()
        assertEquals(
            setOf(
                ExpressDish.SHEPHERDS_PIE,
                ExpressDish.FISH_AND_CHIPS,
                ExpressDish.BANGERS_AND_MASH,
                ExpressDish.IRISH_STEW,
                ExpressDish.IRISH_SODA_BREAD,
                ExpressDish.BOXTY_PANCAKES
            ),
            irishDishes
        )

        // Verify orders across multiple cycles always spawn 100% of their required target dishes on active cars
        for (cycle in 0..10) {
            val orderNum = (cycle % 7) + 1
            val targets = WhistleStopExpressState.generateOrderDishes(orderNumber = orderNum, seed = cycle)
            val cars = WhistleStopExpressState.carsForOrder(targets, seed = cycle)
            val spawned = cars.filter { !it.isOutboundFlatcar }.mapNotNull { it.dish }.toSet()
            assertTrue("Cycle $cycle order $orderNum must be 100% solvable", targets.all { it in spawned })
            assertEquals(4, cars.count { it.isOutboundFlatcar })
        }
    }

    @Test
    fun `Save and Continue automatically persists unlocked buildings, Quark energy, oven puzzle, and Whistle-Stop high score`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences(SharedPrefsGameProgressStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
        context.getSharedPreferences(SharedPrefsExpressHighScoreStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()

        val progressStore = SharedPrefsGameProgressStore(context)
        val highScoreStore = SharedPrefsExpressHighScoreStore(context)

        val vm1 = FaradayGameViewModel()
        vm1.attachHighScoreStore(highScoreStore)
        vm1.attachProgressStore(progressStore)
        assertFalse(vm1.uiState.value.hasSavedProgress)

        // Start a game, visit The Rising Spoon, solve the Opinionated Oven puzzle, and complete a Whistle-Stop order (+20 Quark)
        vm1.startNewAdventure()
        vm1.travelToRoom(RoomId.RISING_SPOON, startAtExterior = false)
        // Solve oven dial lock using the story's canonical ovenDialSolution
        FaradayStoryData.ovenDialSolution.forEachIndexed { dialIndex, targetSymbol ->
            val currentVal = vm1.uiState.value.ovenDialState.dials[dialIndex]
            val steps = (targetSymbol - currentVal + FaradayStoryData.ovenDialSymbols.size) % FaradayStoryData.ovenDialSymbols.size
            repeat(steps) { vm1.cycleOvenDial(dialIndex, 1) }
        }
        vm1.submitOvenDialCode()
        assertTrue(PuzzleType.OVEN_DIAL_LOCK in vm1.uiState.value.solvedPuzzles)

        // Visit Whistle-Stop World Kitchen and finish Order #1 so Quark energy climbs +20 and high score becomes 1
        vm1.travelToRoom(RoomId.GRAVY_TRAIN, startAtExterior = false)
        vm1.openWhistleStopExpress(resetOrder = false)
        val orderTargets = vm1.uiState.value.whistleStopExpress.targetDishes
        orderTargets.forEach { dish ->
            val car = vm1.uiState.value.whistleStopExpress.cars.first { !it.isOutboundFlatcar && it.dish == dish }
            vm1.tapExpressTrainCar(car.id, 0.50f, 0.62f)
        }
        val returnCars = vm1.uiState.value.whistleStopExpress.cars.filter { it.isOutboundFlatcar }
        vm1.loadEmptyPlateOntoFlatcar(returnCars[0].id)
        vm1.loadEmptyPlateOntoFlatcar(returnCars[1].id)
        vm1.loadEmptyPlateOntoFlatcar(returnCars[2].id)
        assertEquals(80, vm1.uiState.value.quarkEnergy)
        assertEquals(1, vm1.uiState.value.whistleStopExpress.highScore)

        // Fresh ViewModel session restores saved progress onto the Title Screen ready for Continue
        val vm2 = FaradayGameViewModel()
        vm2.attachHighScoreStore(SharedPrefsExpressHighScoreStore(context))
        vm2.attachProgressStore(SharedPrefsGameProgressStore(context))
        val restored = vm2.uiState.value
        assertEquals(ScreenMode.TITLE, restored.screenMode)
        assertTrue(restored.hasSavedProgress)
        assertEquals(RoomId.GRAVY_TRAIN, restored.currentRoomId)
        assertTrue(RoomId.RISING_SPOON in restored.visitedRooms)
        assertTrue(RoomId.GRAVY_TRAIN in restored.visitedRooms)
        assertTrue(PuzzleType.OVEN_DIAL_LOCK in restored.solvedPuzzles)
        assertEquals(80, restored.quarkEnergy)
        assertEquals(1, restored.whistleStopExpress.highScore)

        // Continue resumes right where the player left off
        vm2.resumeAdventure()
        assertEquals(ScreenMode.PLAYING, vm2.uiState.value.screenMode)
        assertEquals(RoomId.GRAVY_TRAIN, vm2.uiState.value.currentRoomId)

        // New Game resets story progress cleanly while preserving the Whistle-Stop high score
        vm2.startNewAdventure()
        assertEquals(RoomId.EXTERIOR, vm2.uiState.value.currentRoomId)
        assertTrue(vm2.uiState.value.solvedPuzzles.isEmpty())
        assertEquals(60, vm2.uiState.value.quarkEnergy)
        assertEquals(1, vm2.uiState.value.whistleStopExpress.highScore)
    }

    @Test
    fun `Chapter 1 Story Mode follows 7-stage narrative, verbatim quotes, Lab Notebook, Organized Manual, zero Fluff spoilers, and saves across sessions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences(SharedPrefsGameProgressStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
        val progressStore = SharedPrefsGameProgressStore(context)

        val vm = FaradayGameViewModel()
        vm.attachProgressStore(progressStore)
        vm.startNewAdventure()

        assertEquals(GameMode.STORY, vm.uiState.value.gameMode)
        assertEquals(ChapterOneStage.ARRIVAL, vm.uiState.value.chapterOneState.stage)
        assertFalse(vm.uiState.value.fluffRescued)

        // Hints in Chapter 1 never mention Fluff or Fuzz prematurely
        vm.checkFluffForHint()
        val hintOverlay = vm.uiState.value.activeOverlay as ActiveOverlay.FluffHintModal
        assertEquals("Chapter 1 Tip", hintOverlay.fluffMood)
        assertFalse(hintOverlay.hint.contains("Fluff", ignoreCase = true))
        assertFalse(hintOverlay.hint.contains("Fuzz", ignoreCase = true))
        vm.dismissOverlay()

        // Stage 1: Arrival — admire driveway, meet realtor, advance to porch & mudroom
        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_driveway" })
        assertTrue(vm.uiState.value.chapterOneState.admiredHouse)
        vm.dismissOverlay()

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_realtor" })
        val realtorSeq = vm.uiState.value.activeOverlay as ActiveOverlay.DialogueSequenceModal
        assertTrue(realtorSeq.beats.any { it.text.contains("full of buttons, levers, and switches") })
        assertTrue(realtorSeq.beats.any { it.text.contains("test every single switch and button") })
        vm.runDialogueCta("GOTO_PORCH")
        assertEquals(RoomId.PORCH, vm.uiState.value.currentRoomId)

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_porch_enter" })
        assertEquals(RoomId.MUDROOM, vm.uiState.value.currentRoomId)
        assertEquals(ChapterOneStage.MUDROOM, vm.uiState.value.chapterOneState.stage)
        vm.dismissOverlay()

        // Stage 2: Mudless Mudroom — early press does NOT punish already-stowed items in Story Mode
        val mudroom = FaradayStoryData.roomFor(RoomId.MUDROOM)
        vm.onHotspotTapped(mudroom.hotspots.first { it.id == "mudroom_item_fallen_parka" })
        vm.dropMudroomItemOnZone(MudroomItemId.FALLEN_PARKA, MudroomDropZone.COAT_HOOKS)
        vm.onHotspotTapped(mudroom.hotspots.first { it.id == "mudroom_system_button" })
        assertTrue(MudroomItemId.FALLEN_PARKA in vm.uiState.value.mudroomState.placedItems)
        vm.dismissOverlay()

        // Stow remaining 5 items and activate floor wash -> unlocks Living Room with verbatim 3-beat dialogue
        MudroomItemId.entries.forEach { item ->
            if (item !in vm.uiState.value.mudroomState.collectedItems) {
                vm.onHotspotTapped(mudroom.hotspots.first { it.id == "mudroom_item_${item.name.lowercase()}" })
            }
            if (item !in vm.uiState.value.mudroomState.placedItems) {
                vm.dropMudroomItemOnZone(item, item.targetZone)
            }
        }
        vm.onHotspotTapped(mudroom.hotspots.first { it.id == "mudroom_system_button" })
        assertTrue(vm.uiState.value.mudroomState.systemActivated)
        assertEquals(ChapterOneStage.LIVING_ROOM, vm.uiState.value.chapterOneState.stage)
        val mudSeq = vm.uiState.value.activeOverlay as ActiveOverlay.DialogueSequenceModal
        assertTrue(mudSeq.beats.any { it.text.contains("mudless mudroom") })
        assertTrue(mudSeq.beats.any { it.text.contains("For science?") })
        assertTrue(mudSeq.beats.any { it.text.contains("For science.") })
        vm.runDialogueCta("ENTER_LIVING_ROOM")
        assertEquals(RoomId.SMART_HOUSE, vm.uiState.value.currentRoomId)
        assertEquals(SmartHouseView.LIVING_HEARTH, vm.uiState.value.smartHouseState.activeView)

        // Stage 3: Living Room — Kitchen locked before Stealth TV; find Lab Notebook, fireplace + lights flicker, couch Stealth TV, optional contraption
        vm.selectSmartHouseView(SmartHouseView.KITCHEN_PANTRY)
        assertEquals(SmartHouseView.LIVING_HEARTH, vm.uiState.value.smartHouseState.activeView)
        vm.dismissOverlay()

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_living_windows" })
        assertTrue((vm.uiState.value.activeOverlay as ActiveOverlay.DialogueSequenceModal).beats.any { it.text.contains("Christmas tree") })
        vm.dismissOverlay()

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_lab_notebook" })
        assertTrue(vm.uiState.value.chapterOneState.notebookFound)
        assertTrue(ItemId.SMART_HOUSE_MANUAL in vm.uiState.value.inventory)
        vm.selectOrInspectInventoryItem(ItemId.SMART_HOUSE_MANUAL)
        assertEquals(ActiveOverlay.LabNotebookModal, vm.uiState.value.activeOverlay)
        vm.dismissOverlay()

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_fireplace_btn" })
        vm.dismissOverlay()
        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_overhead_lights" })
        assertTrue(vm.uiState.value.chapterOneState.flickerWitnessed)
        vm.dismissOverlay()

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_opt_telescope" })
        assertTrue(vm.uiState.value.chapterOneState.telescopeUsed)
        vm.dismissOverlay()

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_couch" })
        vm.runDialogueCta("PRESS_STEALTH_TV")
        assertTrue(vm.uiState.value.chapterOneState.stealthTvDown)
        assertEquals(ChapterOneStage.KITCHEN, vm.uiState.value.chapterOneState.stage)
        assertTrue((vm.uiState.value.activeOverlay as ActiveOverlay.DialogueSequenceModal).beats.any { it.text.contains("stealth TV") })
        vm.runDialogueCta("GOTO_KITCHEN")
        assertEquals(SmartHouseView.KITCHEN_PANTRY, vm.uiState.value.smartHouseState.activeView)

        // Stage 4 & 5: Kitchen (optional faucet never blocks!) + Endless Pantry rotation + Bay 3 Brass Key
        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_kitchen_faucet" })
        assertTrue((vm.uiState.value.activeOverlay as ActiveOverlay.DialogueSequenceModal).beats.any { it.text.contains("disappointing") })
        vm.dismissOverlay()

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_upper_cabinets" })
        assertTrue((vm.uiState.value.activeOverlay as ActiveOverlay.DialogueSequenceModal).beats.any { it.text.contains("gravity settings") })
        vm.dismissOverlay()

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_pantry_door" })
        assertEquals(ActiveOverlay.EndlessPantryModal, vm.uiState.value.activeOverlay)
        vm.handlePantryAction("ROTATE") // Bay 1 -> Bay 2 (unlocks Dining Room)
        assertEquals(ChapterOneStage.DINING_ROOM, vm.uiState.value.chapterOneState.stage)
        assertTrue((vm.uiState.value.activeOverlay as ActiveOverlay.DialogueSequenceModal).beats.any { it.text.contains("blueprints for this place") })
        vm.handlePantryAction("ROTATE") // Bay 2 -> Bay 3 (Brass Key)
        vm.handlePantryAction("TAKE_KEY")
        assertTrue(ItemId.BRASS_OVERRIDE_KEY in vm.uiState.value.inventory)
        vm.handlePantryAction("GOTO_DINING")
        assertEquals(SmartHouseView.GREAT_ROOM, vm.uiState.value.smartHouseState.activeView)

        // Stage 6: Dining Room — Large Red Button vanishes dishes, retrieve dishes unlocks Upstairs Hallway
        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_dining_red_button" })
        assertTrue(vm.uiState.value.chapterOneState.tableVanished)
        val dineSeq = vm.uiState.value.activeOverlay as ActiveOverlay.DialogueSequenceModal
        assertTrue(dineSeq.beats.any { it.text.contains("Did the house just eat dinner?") })
        assertTrue(dineSeq.beats.any { it.text.contains("filed it away") })
        vm.dismissOverlay()

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_dining_table" })
        assertEquals(ActiveOverlay.PuzzleModal(PuzzleType.SMART_HOUSE_PANEL), vm.uiState.value.activeOverlay)
        listOf(0, 1, 2, 3).forEach { vm.tapSmartHouseControl(it) }
        assertTrue(vm.uiState.value.chapterOneState.dishesRetrieved)
        assertEquals(ChapterOneStage.UPSTAIRS_HALLWAY, vm.uiState.value.chapterOneState.stage)
        vm.runDialogueCta("GOTO_UPSTAIRS")
        assertEquals(SmartHouseView.UPSTAIRS_HALLWAY, vm.uiState.value.smartHouseState.activeView)
        vm.dismissOverlay()

        // Stage 7: Upstairs Hallway — Ceiling ladder accident ONCE, grab tissues, apply tissues -> Clinic unlocked & Chapter 1 Complete!
        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_upstairs_light" })
        assertTrue(vm.uiState.value.chapterOneState.ladderAccidentTriggered)
        assertTrue((vm.uiState.value.activeOverlay as ActiveOverlay.DialogueSequenceModal).beats.any { it.text.contains("The house... it hit me.") })
        vm.dismissOverlay()

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_lyra_tissues" })
        assertTrue(vm.uiState.value.chapterOneState.tissuesFound)
        vm.dismissOverlay()

        vm.onHotspotTapped(vm.uiState.value.activeSceneHotspots.first { it.id == "ch1_apply_tissues" })
        val endSeq = vm.uiState.value.activeOverlay as ActiveOverlay.DialogueSequenceModal
        assertTrue(endSeq.beats.any { it.text.contains("fought a bear") })
        assertTrue(endSeq.beats.any { it.text.contains("practically a bear in Faraday Falls") })
        assertTrue(endSeq.beats.any { it.text.contains("officially on timeout") })
        assertTrue(vm.uiState.value.chapterOneState.clinicUnlocked)
        assertTrue(vm.uiState.value.chapterOneState.chapterCompleted)
        assertEquals(ChapterOneStage.COMPLETE, vm.uiState.value.chapterOneState.stage)
        assertTrue(vm.uiState.value.chapterOneState.organizedManual.size >= 8)
        assertFalse(vm.uiState.value.fluffRescued)

        // Persistence round-trip restores full Chapter 1 state & Organized Manual
        val restoredVm = FaradayGameViewModel()
        restoredVm.attachProgressStore(SharedPrefsGameProgressStore(context))
        assertEquals(GameMode.STORY, restoredVm.uiState.value.gameMode)
        assertEquals(ChapterOneStage.COMPLETE, restoredVm.uiState.value.chapterOneState.stage)
        assertTrue(restoredVm.uiState.value.chapterOneState.clinicUnlocked)
        assertEquals(vm.uiState.value.chapterOneState.organizedManual.size, restoredVm.uiState.value.chapterOneState.organizedManual.size)
    }

    @Test
    fun `Sterling Smart House cozy mini-games launch from rooms and Cozy Puzzles and persist personal best scores`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = SharedPrefsGameProgressStore(context)

        val vm = FaradayGameViewModel()
        vm.attachProgressStore(store)

        // 1. Kitchen Rotating Pantry Ingredient Dash routes to SMART_HOUSE -> KITCHEN_PANTRY
        vm.openHouseMiniGame(HouseMiniGameType.PANTRY_DASH)
        assertEquals(ScreenMode.PLAYING, vm.uiState.value.screenMode)
        assertEquals(RoomId.SMART_HOUSE, vm.uiState.value.currentRoomId)
        assertEquals(SmartHouseView.KITCHEN_PANTRY, vm.uiState.value.smartHouseState.activeView)
        assertEquals(ActiveOverlay.HouseMiniGameModal(HouseMiniGameType.PANTRY_DASH), vm.uiState.value.activeOverlay)
        vm.recordHouseMiniGameScore(HouseMiniGameType.PANTRY_DASH, 420)
        // Lower score never overwrites personal best
        vm.recordHouseMiniGameScore(HouseMiniGameType.PANTRY_DASH, 250)
        assertEquals(420, vm.uiState.value.houseMiniGameBestScores[HouseMiniGameType.PANTRY_DASH])
        vm.dismissOverlay()
        assertEquals(ActiveOverlay.None, vm.uiState.value.activeOverlay)

        // 2. Sledding Hill Downhill Run routes to SLEDDING_HILL and triggers from sled hotspot CTA
        vm.openHouseMiniGame(HouseMiniGameType.SLEDDING_RUN)
        assertEquals(RoomId.SLEDDING_HILL, vm.uiState.value.currentRoomId)
        assertEquals(ActiveOverlay.HouseMiniGameModal(HouseMiniGameType.SLEDDING_RUN), vm.uiState.value.activeOverlay)
        vm.recordHouseMiniGameScore(HouseMiniGameType.SLEDDING_RUN, 680)
        vm.dismissOverlay()
        val sledSpot = FaradayStoryData.roomFor(RoomId.SLEDDING_HILL).hotspots.first { it.id == "sledding_runner_sled" }
        vm.onHotspotTapped(sledSpot)
        val sledCard = vm.uiState.value.activeOverlay as? ActiveOverlay.MessageCard
        assertNotNull("Expected message card with launch CTA on vintage sled hotspot", sledCard)
        assertEquals(HouseMiniGameType.SLEDDING_RUN, sledCard?.launchMiniGame)

        // 3. Ocean Bathroom Rainbow Bubble Pop routes to KIDS_WING -> OCEAN_BATHROOM
        vm.openHouseMiniGame(HouseMiniGameType.BUBBLE_POP)
        assertEquals(RoomId.KIDS_WING, vm.uiState.value.currentRoomId)
        assertEquals(KidsWingSubRoom.OCEAN_BATHROOM, vm.uiState.value.kidsWingSubRoom)
        assertEquals(ActiveOverlay.HouseMiniGameModal(HouseMiniGameType.BUBBLE_POP), vm.uiState.value.activeOverlay)
        vm.recordHouseMiniGameScore(HouseMiniGameType.BUBBLE_POP, 515)
        vm.dismissOverlay()

        // 4. Starry Nest Constellation Connect routes to KIDS_WING -> STARRY_NEST and triggers from dome hotspot CTA
        vm.openHouseMiniGame(HouseMiniGameType.CONSTELLATION_CONNECT)
        assertEquals(RoomId.KIDS_WING, vm.uiState.value.currentRoomId)
        assertEquals(KidsWingSubRoom.STARRY_NEST, vm.uiState.value.kidsWingSubRoom)
        assertEquals(ActiveOverlay.HouseMiniGameModal(HouseMiniGameType.CONSTELLATION_CONNECT), vm.uiState.value.activeOverlay)
        vm.recordHouseMiniGameScore(HouseMiniGameType.CONSTELLATION_CONNECT, 750)
        vm.dismissOverlay()
        val domeSpot = FaradayStoryData.roomFor(RoomId.KIDS_WING).hotspots.first { it.id == "kids_starry_dome" }
        vm.onHotspotTapped(domeSpot)
        val domeCard = vm.uiState.value.activeOverlay as? ActiveOverlay.MessageCard
        assertNotNull("Expected message card with launch CTA on starry dome hotspot", domeCard)
        assertEquals(HouseMiniGameType.CONSTELLATION_CONNECT, domeCard?.launchMiniGame)

        // Verify persistence across sessions restores all 4 personal best scores
        val restoredVm = FaradayGameViewModel()
        restoredVm.attachProgressStore(SharedPrefsGameProgressStore(context))
        assertEquals(420, restoredVm.uiState.value.houseMiniGameBestScores[HouseMiniGameType.PANTRY_DASH])
        assertEquals(680, restoredVm.uiState.value.houseMiniGameBestScores[HouseMiniGameType.SLEDDING_RUN])
        assertEquals(515, restoredVm.uiState.value.houseMiniGameBestScores[HouseMiniGameType.BUBBLE_POP])
        assertEquals(750, restoredVm.uiState.value.houseMiniGameBestScores[HouseMiniGameType.CONSTELLATION_CONNECT])
    }

    @Test
    fun `Faraday Falls town mini-games and Explorer Stamp Passport unlock stamps, badges, persist, and survive new story`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val progressStore = SharedPrefsGameProgressStore(context)
        val expressStore = SharedPrefsExpressHighScoreStore(context)

        val vm = FaradayGameViewModel()
        vm.attachProgressStore(progressStore)
        vm.attachHighScoreStore(expressStore)

        // 1. Apothecary Brew launches into Tom's Apothecary and unlocks stamp + Master Apothecary badge
        vm.openHouseMiniGame(HouseMiniGameType.APOTHECARY_BREW)
        assertEquals(ScreenMode.PLAYING, vm.uiState.value.screenMode)
        assertEquals(RoomId.APOTHECARY, vm.uiState.value.currentRoomId)
        assertFalse(vm.uiState.value.viewingBuildingExterior)
        assertEquals(ActiveOverlay.HouseMiniGameModal(HouseMiniGameType.APOTHECARY_BREW), vm.uiState.value.activeOverlay)
        vm.recordHouseMiniGameScore(HouseMiniGameType.APOTHECARY_BREW, 410)
        assertTrue(PassportStampId.APOTHECARY_BREW in vm.uiState.value.unlockedPassportStamps)
        assertTrue(PassportBadgeId.MASTER_APOTHECARY in vm.uiState.value.unlockedPassportBadges)
        assertNotNull(vm.uiState.value.passportUnlockBanner)
        assertEquals(1, PassportStampId.APOTHECARY_BREW.starCountFor(410, stamped = true))
        assertEquals(2, PassportStampId.APOTHECARY_BREW.starCountFor(480, stamped = true))
        assertEquals(3, PassportStampId.APOTHECARY_BREW.starCountFor(700, stamped = true))
        vm.dismissOverlay()

        // 2. Quantum Bakery Orders launches into Tilly's Rising Spoon and unlocks stamp + Quantum Pastry Chef badge
        vm.openHouseMiniGame(HouseMiniGameType.QUANTUM_BAKERY)
        assertEquals(RoomId.RISING_SPOON, vm.uiState.value.currentRoomId)
        assertFalse(vm.uiState.value.viewingBuildingExterior)
        assertEquals(ActiveOverlay.HouseMiniGameModal(HouseMiniGameType.QUANTUM_BAKERY), vm.uiState.value.activeOverlay)
        vm.recordHouseMiniGameScore(HouseMiniGameType.QUANTUM_BAKERY, 465)
        assertTrue(PassportStampId.QUANTUM_BAKERY in vm.uiState.value.unlockedPassportStamps)
        assertTrue(PassportBadgeId.QUANTUM_PASTRY_CHEF in vm.uiState.value.unlockedPassportBadges)
        vm.dismissOverlay()

        // 3. Moon Lab Contraptions launches into Faraday Academy and unlocks stamp + Moon Lab Scholar badge
        vm.openHouseMiniGame(HouseMiniGameType.MOON_LAB_CONTRAPTIONS)
        assertEquals(RoomId.FARADAY_ACADEMY, vm.uiState.value.currentRoomId)
        assertFalse(vm.uiState.value.viewingBuildingExterior)
        assertEquals(ActiveOverlay.HouseMiniGameModal(HouseMiniGameType.MOON_LAB_CONTRAPTIONS), vm.uiState.value.activeOverlay)
        vm.recordHouseMiniGameScore(HouseMiniGameType.MOON_LAB_CONTRAPTIONS, 450)
        assertTrue(PassportStampId.MOON_LAB_CONTRAPTIONS in vm.uiState.value.unlockedPassportStamps)
        assertTrue(PassportBadgeId.MOON_LAB_SCHOLAR in vm.uiState.value.unlockedPassportBadges)
        vm.dismissOverlay()

        // 4. All 4 Smart House mini-games unlock Smart House Explorer badge
        vm.recordHouseMiniGameScore(HouseMiniGameType.PANTRY_DASH, 420)
        vm.recordHouseMiniGameScore(HouseMiniGameType.SLEDDING_RUN, 540)
        vm.recordHouseMiniGameScore(HouseMiniGameType.BUBBLE_POP, 520)
        assertFalse(PassportBadgeId.SMART_HOUSE_EXPLORER in vm.uiState.value.unlockedPassportBadges)
        vm.recordHouseMiniGameScore(HouseMiniGameType.CONSTELLATION_CONNECT, 480)
        assertTrue(PassportBadgeId.SMART_HOUSE_EXPLORER in vm.uiState.value.unlockedPassportBadges)

        // 5. Completing a Whistle-Stop Express order unlocks the 8th stamp, Express Conductor, and Grand Faraday Collector
        vm.enterRoomFromWorld(RoomId.GRAVY_TRAIN)
        vm.enterBuildingInterior()
        val trackSpot = FaradayStoryData.roomFor(RoomId.GRAVY_TRAIN).hotspots.first { it.id == "track_mexico" }
        vm.onHotspotTapped(trackSpot)
        val matchingCars = vm.uiState.value.whistleStopExpress.cars.filter { car ->
            !car.isOutboundFlatcar && car.dish in vm.uiState.value.whistleStopExpress.targetDishes
        }
        matchingCars.forEach { car -> vm.tapExpressTrainCar(car.id, 0.40f, 0.60f) }
        val outboundCars = vm.uiState.value.whistleStopExpress.cars.filter { it.isOutboundFlatcar }
        vm.loadEmptyPlateOntoFlatcar(outboundCars[0].id)
        vm.loadEmptyPlateOntoFlatcar(outboundCars[1].id)
        vm.loadEmptyPlateOntoFlatcar(outboundCars[2].id)
        assertTrue(vm.uiState.value.whistleStopExpress.isOrderComplete)
        assertTrue(PassportStampId.WHISTLE_STOP_EXPRESS in vm.uiState.value.unlockedPassportStamps)
        assertTrue(PassportBadgeId.EXPRESS_CONDUCTOR in vm.uiState.value.unlockedPassportBadges)
        assertEquals(PassportStampId.entries.size, vm.uiState.value.unlockedPassportStamps.size)
        assertTrue(PassportBadgeId.GRAND_FARADAY_COLLECTOR in vm.uiState.value.unlockedPassportBadges)
        assertEquals(PassportBadgeId.entries.size, vm.uiState.value.unlockedPassportBadges.size)

        // 6. Opening Explorer's Passport modal displays overlay and clears banner
        vm.openPassportModal()
        assertEquals(ActiveOverlay.PassportModal, vm.uiState.value.activeOverlay)
        assertNull(vm.uiState.value.passportUnlockBanner)
        vm.dismissOverlay()

        // 7. Persistence round-trip restores all 8 stamps, 6 badges, and town best scores
        val restoredVm = FaradayGameViewModel()
        restoredVm.attachProgressStore(SharedPrefsGameProgressStore(context))
        assertEquals(PassportStampId.entries.toSet(), restoredVm.uiState.value.unlockedPassportStamps)
        assertEquals(PassportBadgeId.entries.toSet(), restoredVm.uiState.value.unlockedPassportBadges)
        assertEquals(410, restoredVm.uiState.value.houseMiniGameBestScores[HouseMiniGameType.APOTHECARY_BREW])
        assertEquals(465, restoredVm.uiState.value.houseMiniGameBestScores[HouseMiniGameType.QUANTUM_BAKERY])
        assertEquals(450, restoredVm.uiState.value.houseMiniGameBestScores[HouseMiniGameType.MOON_LAB_CONTRAPTIONS])

        // 8. Starting a New Story preserves Explorer's Stamp Passport & personal bests
        restoredVm.startNewAdventure()
        assertEquals(PassportStampId.entries.toSet(), restoredVm.uiState.value.unlockedPassportStamps)
        assertEquals(PassportBadgeId.entries.toSet(), restoredVm.uiState.value.unlockedPassportBadges)
        assertEquals(410, restoredVm.uiState.value.houseMiniGameBestScores[HouseMiniGameType.APOTHECARY_BREW])
    }
}
