package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.FaradayStoryData
import com.example.model.ActiveOverlay
import com.example.model.ChoiceId
import com.example.model.ItemId
import com.example.model.MudroomItemId
import com.example.model.PuzzleType
import com.example.model.RoomId
import com.example.model.ScreenMode
import com.example.model.SmartHouseView
import com.example.ui.theme.FaradayFallsTheme
import com.example.viewmodel.FaradayGameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class MainActivityUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `render prologue exterior porch mudroom flood gag clean win debug toggle and full adventure`() {
        composeRule.mainClock.autoAdvance = false
        val vm = FaradayGameViewModel()

        composeRule.setContent {
            FaradayFallsTheme(darkTheme = false) {
                FaradayFallsApp(viewModel = vm)
            }
        }
        composeRule.mainClock.advanceTimeBy(100)

        // 1. Title screen renders cleanly with Begin Story Adventure immediately visible
        composeRule.onNodeWithTag("new_game_button")
            .assertIsDisplayed()
            .performClick()
        composeRule.mainClock.advanceTimeBy(300)
        // Switch to Free Exploration at Exterior to exercise the full 8-room prologue & town playthrough
        vm.startFreeExploration()
        vm.travelToRoom(RoomId.EXTERIOR, startAtExterior = false)
        composeRule.mainClock.advanceTimeBy(400)

        // 2. Scene 1: Exterior — verify Debug Hotspots toggle & tap Front Porch
        assertEquals(RoomId.EXTERIOR, vm.uiState.value.currentRoomId)
        composeRule.onNodeWithTag("debug_hotspots_toggle").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(150)
        assertTrue(vm.uiState.value.debugHotspots)
        composeRule.onNodeWithTag("debug_hotspots_toggle").performClick()
        composeRule.mainClock.advanceTimeBy(150)
        assertFalse(vm.uiState.value.debugHotspots)

        composeRule.onNodeWithTag("hotspot_exterior_front_porch").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(500)

        // 3. Scene 2: Front Porch — tap Open Doorway
        assertEquals(RoomId.PORCH, vm.uiState.value.currentRoomId)
        composeRule.onNodeWithTag("hotspot_porch_open_doorway").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(500)

        // 4. Scene 3: Mudroom — fit view, spot a scattered item, trigger Flood Gag early -> warning modal & reset
        assertEquals(RoomId.MUDROOM, vm.uiState.value.currentRoomId)
        composeRule.onNodeWithTag("scene_zoom_fit_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(200)

        composeRule.onNodeWithTag("hotspot_mudroom_item_fallen_parka").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(150)
        assertTrue(MudroomItemId.FALLEN_PARKA in vm.uiState.value.mudroomState.collectedItems)
        composeRule.onNodeWithTag("mudroom_tray_item_fallen_parka").assertIsDisplayed()

        composeRule.onNodeWithTag("hotspot_mudroom_system_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertTrue(vm.uiState.value.mudroomState.isFlooding)
        assertTrue(vm.uiState.value.mudroomState.collectedItems.isEmpty())
        composeRule.onNodeWithText("Oops! Now everything is wet. Pick up first!", substring = true)
            .assertIsDisplayed()
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertFalse(vm.uiState.value.mudroomState.isFlooding)

        // Search and collect all 6 scattered mudroom items, then place each onto its matching drop zone
        val searchAndPlace = listOf(
            "hotspot_mudroom_item_fallen_parka" to "hotspot_mudroom_zone_hooks",
            "hotspot_mudroom_item_puffer_coat" to "hotspot_mudroom_zone_hooks",
            "hotspot_mudroom_item_knit_mittens" to "hotspot_mudroom_zone_cubbies",
            "hotspot_mudroom_item_plaid_scarf" to "hotspot_mudroom_zone_cubbies",
            "hotspot_mudroom_item_snow_boots" to "hotspot_mudroom_zone_floor",
            "hotspot_mudroom_item_wet_sneakers" to "hotspot_mudroom_zone_floor"
        )
        searchAndPlace.forEach { (pickupTag, dropZoneTag) ->
            composeRule.onNodeWithTag(pickupTag).assertIsDisplayed().performClick()
            composeRule.mainClock.advanceTimeBy(150)
            composeRule.onNodeWithTag(dropZoneTag).assertIsDisplayed().performClick()
            composeRule.mainClock.advanceTimeBy(150)
        }
        assertTrue(vm.uiState.value.mudroomState.allTasksComplete)

        composeRule.onNodeWithTag("hotspot_mudroom_system_button").performClick()
        composeRule.mainClock.advanceTimeBy(250)
        assertTrue(vm.uiState.value.mudroomState.systemActivated)
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        composeRule.onNodeWithTag("hotspot_mudroom_interior_door").performClick()
        composeRule.mainClock.advanceTimeBy(500)

        // 5. Scene 4: Double-Height Living Room ("The Benevolent Overlord")
        assertEquals(RoomId.SMART_HOUSE, vm.uiState.value.currentRoomId)
        vm.selectSmartHouseView(SmartHouseView.GREAT_ROOM)
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onNodeWithTag("hud_map_button").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_journal_button").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_orientation_button").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_fluff_hint_button").assertIsDisplayed()
        composeRule.onNodeWithTag("scene_zoom_in_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("scene_zoom_out_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("scene_zoom_fit_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("hotspot_house_mudroom_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("hotspot_house_dining_table").assertIsDisplayed()

        // Tap Hint Orb -> highlights mudroom panel in the Smart House scene & auto-pans to it
        composeRule.onNodeWithTag("hud_fluff_hint_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertEquals("house_mudroom_panel", vm.uiState.value.hintTargetHotspotId)
        composeRule.onNodeWithTag("fluff_hint_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("fluff_hint_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        // Collect Tattered Lab Notebook, push Fireplace Button, open shut Pantry & grab Brass Override Key
        assertFalse(vm.uiState.value.smartHouseState.pantryOpen)
        assertFalse(vm.uiState.value.smartHouseState.fireplaceLit)

        composeRule.onNodeWithTag("hotspot_house_mudroom_panel").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertTrue(ItemId.SMART_HOUSE_MANUAL in vm.uiState.value.inventory)
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        // Switch to Fireplace Lounge sub-view for hearth button
        vm.selectSmartHouseView(SmartHouseView.LIVING_HEARTH)
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("hotspot_house_fireplace_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(250)
        assertTrue(vm.uiState.value.smartHouseState.fireplaceLit)
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        // Switch to Kitchen & Pantry sub-view for rotating pantry & Brass Override Key
        vm.selectSmartHouseView(SmartHouseView.KITCHEN_PANTRY)
        composeRule.mainClock.advanceTimeBy(200)
        // 1st tap opens the shut pantry door
        composeRule.onNodeWithTag("hotspot_house_rotating_pantry").performClick()
        composeRule.mainClock.advanceTimeBy(250)
        assertTrue(vm.uiState.value.smartHouseState.pantryOpen)
        assertFalse(ItemId.BRASS_OVERRIDE_KEY in vm.uiState.value.inventory)
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        // 2nd tap grabs the Brass Override Key from the open rotating shelves
        composeRule.onNodeWithTag("hotspot_house_rotating_pantry").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertTrue(ItemId.BRASS_OVERRIDE_KEY in vm.uiState.value.inventory)
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        // Return to Great Room sub-view for sectional couch story choice & Smart House Control Panel
        vm.selectSmartHouseView(SmartHouseView.GREAT_ROOM)
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("hotspot_house_sectional_couch").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("story_choice_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("story_choice_option_for_science").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertTrue(ChoiceId.SMART_HOUSE_SCIENCE in vm.uiState.value.choicesMade)
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        composeRule.onNodeWithTag("hotspot_house_dining_table").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("quick_use_item_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertEquals(ActiveOverlay.PuzzleModal(PuzzleType.SMART_HOUSE_PANEL), vm.uiState.value.activeOverlay)
        composeRule.onNodeWithTag("puzzle_modal_card").assertIsDisplayed()
        composeRule.onNodeWithTag("smart_house_control_4").performClick()
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onNodeWithTag("smart_house_control_0").performClick()
        composeRule.onNodeWithTag("smart_house_control_1").performClick()
        composeRule.onNodeWithTag("smart_house_control_2").performClick()
        composeRule.onNodeWithTag("smart_house_control_3").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertTrue(PuzzleType.SMART_HOUSE_PANEL in vm.uiState.value.solvedPuzzles)
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        // Advance to Scene 5: The Rising Spoon
        composeRule.onNodeWithTag("advance_next_room_button").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(500)
        assertEquals(RoomId.RISING_SPOON, vm.uiState.value.currentRoomId)

        // Rescue Fluff, collect honey, open & solve Oven Dial puzzle
        composeRule.onNodeWithTag("scene_zoom_fit_button").performClick()
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onNodeWithTag("hotspot_bakery_snowbank_window").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertTrue(vm.uiState.value.fluffRescued)
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        composeRule.onNodeWithTag("hotspot_bakery_honey_jars").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        composeRule.onNodeWithTag("hotspot_bakery_opinionated_oven").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("quick_use_item_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("puzzle_modal_card").assertIsDisplayed()
        vm.cycleOvenDial(0, -2)
        vm.cycleOvenDial(1, 1)
        vm.cycleOvenDial(2, -1)
        vm.cycleOvenDial(3, 2)
        vm.submitOvenDialCode()
        vm.dismissOverlay()
        vm.advanceToNextRoomOrFinale()
        composeRule.mainClock.advanceTimeBy(500)

        // Scene 6: The Gravy Train — Kids' Pasta from Tuscan Train + Finn's Platter from General Pickup Ends + Train Chimes
        composeRule.onNodeWithTag("scene_zoom_fit_button").performClick()
        composeRule.mainClock.advanceTimeBy(150)

        composeRule.onNodeWithTag("hotspot_train_pasta_cars").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("gravy_kids_food_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("gravy_kids_dish_ayla_spaghetti").performClick()
        composeRule.onNodeWithTag("gravy_kids_dish_zoey_buttered_penne").performClick()
        composeRule.onNodeWithTag("gravy_kids_dish_zoey_marinara_rigatoni").performClick()
        composeRule.onNodeWithTag("gravy_kids_dish_zoey_meat_fusilli").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertTrue(vm.uiState.value.gravyTrainMealState.kidsMealComplete)
        composeRule.onNodeWithTag("gravy_kids_continue_button").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(200)

        composeRule.onNodeWithTag("gravy_finn_food_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("gravy_finn_dish_finn_street_tacos").performClick()
        composeRule.onNodeWithTag("gravy_finn_dish_finn_sushi_roll").performClick()
        composeRule.onNodeWithTag("gravy_finn_dish_finn_shepherds_pie").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertTrue(vm.uiState.value.gravyTrainMealState.finnMealComplete)
        composeRule.onNodeWithTag("gravy_finn_continue_button").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(200)

        val trainRoom = FaradayStoryData.roomFor(RoomId.GRAVY_TRAIN)
        vm.onHotspotTapped(trainRoom.hotspots.first { it.id == "train_shelves" })
        vm.dismissOverlay()
        vm.quickUseItemOnHotspot(ItemId.CONDUCTOR_KEY, "train_chime_box")
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("puzzle_modal_card").assertIsDisplayed()
        listOf(0, 2, 1, 3).forEach { composeRule.onNodeWithTag("train_bell_$it").performClick() }
        composeRule.mainClock.advanceTimeBy(200)
        vm.dismissOverlay()
        vm.advanceToNextRoomOrFinale()
        composeRule.mainClock.advanceTimeBy(500)

        // Scene 7: Secret Lab + Bedrock Switchboard puzzle modal
        val labRoom = FaradayStoryData.roomFor(RoomId.SECRET_LAB)
        vm.onHotspotTapped(labRoom.hotspots.first { it.id == "lab_crystal_vein" })
        vm.dismissOverlay()
        vm.quickUseItemOnHotspot(ItemId.COPPER_LEAD, "lab_bedrock_panel")
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("puzzle_modal_card").assertIsDisplayed()
        listOf(0, 2, 3).forEach { composeRule.onNodeWithTag("bedrock_switch_$it").performClick() }
        composeRule.mainClock.advanceTimeBy(200)
        vm.dismissOverlay()
        vm.advanceToNextRoomOrFinale()
        composeRule.mainClock.advanceTimeBy(500)

        // Scene 8: Main Street + Resonant Rings puzzle modal + FinaleScreen
        val squareRoom = FaradayStoryData.roomFor(RoomId.MAIN_STREET)
        vm.onHotspotTapped(squareRoom.hotspots.first { it.id == "square_apothecary_store" })
        vm.dismissOverlay()
        vm.quickUseItemOnHotspot(ItemId.RIDGE_CRYSTAL, "square_grand_tree")
        vm.dismissOverlay()
        vm.quickUseItemOnHotspot(ItemId.MINERAL_CHARM, "square_grand_tree")
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("puzzle_modal_card").assertIsDisplayed()
        repeat(2) { composeRule.onNodeWithTag("rotate_ring_0").performClick() }
        repeat(3) { composeRule.onNodeWithTag("rotate_ring_1").performClick() }
        repeat(2) { composeRule.onNodeWithTag("rotate_ring_2").performClick() }
        composeRule.mainClock.advanceTimeBy(200)
        vm.dismissOverlay()
        vm.advanceToNextRoomOrFinale()
        composeRule.mainClock.advanceTimeBy(600)

        assertEquals(ScreenMode.FINALE, vm.uiState.value.screenMode)
        composeRule.onNodeWithTag("play_again_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w891dp-h411dp-xxhdpi")
    fun `render widescreen landscape mode cleanly with zoom controls and mudroom gameplay`() {
        composeRule.mainClock.autoAdvance = false
        val vm = FaradayGameViewModel()
        vm.startFreeExploration()
        vm.travelToRoom(RoomId.EXTERIOR, startAtExterior = false)

        composeRule.setContent {
            FaradayFallsTheme(darkTheme = true) {
                FaradayFallsApp(viewModel = vm)
            }
        }
        composeRule.mainClock.advanceTimeBy(300)

        composeRule.onNodeWithTag("toggle_orientation_button").assertIsDisplayed()
        composeRule.onNodeWithTag("scene_zoom_in_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("scene_zoom_fit_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("hotspot_exterior_front_porch").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(500)
        assertEquals(RoomId.PORCH, vm.uiState.value.currentRoomId)

        composeRule.onNodeWithTag("hotspot_porch_open_doorway").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(500)
        assertEquals(RoomId.MUDROOM, vm.uiState.value.currentRoomId)
        composeRule.onNodeWithTag("hotspot_mudroom_item_fallen_parka").assertIsDisplayed()
        composeRule.onNodeWithTag("hotspot_mudroom_zone_hooks").assertIsDisplayed()
        composeRule.onNodeWithTag("hotspot_mudroom_system_button").assertIsDisplayed()
        composeRule.onNodeWithTag("hotspot_mudroom_interior_door").assertIsDisplayed()
    }

    @Test
    fun `render world map and all new Faraday Falls rooms and multi-room views cleanly`() {
        composeRule.mainClock.autoAdvance = false
        val vm = FaradayGameViewModel()
        vm.openPlayableWorld()

        composeRule.setContent {
            FaradayFallsTheme(darkTheme = true) {
                FaradayFallsApp(viewModel = vm)
            }
        }
        composeRule.mainClock.advanceTimeBy(300)

        composeRule.onNodeWithTag("faraday_world_canvas").assertIsDisplayed()

        // Little Sprouts Depot
        vm.enterRoomFromWorld(RoomId.LITTLE_SPROUTS_DEPOT)
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithTag("scene_zoom_fit_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onNodeWithTag("hotspot_sprouts_sensory_garden").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        // Sterling Sledding Hill
        vm.enterRoomFromWorld(RoomId.SLEDDING_HILL)
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithTag("scene_zoom_fit_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onNodeWithTag("hotspot_sledding_runner_sled").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("message_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)

        // Master Suite
        vm.enterRoomFromWorld(RoomId.MASTER_SUITE)
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithTag("scene_zoom_fit_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onNodeWithTag("hotspot_master_canopy_bed").assertIsDisplayed()

        // Upstairs Kids' Wing — switch across all 3 sub-rooms
        vm.enterRoomFromWorld(RoomId.KIDS_WING)
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithTag("kids_wing_subroom_starry_nest").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithTag("kids_wing_subroom_ocean_bathroom").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(500)

        // Smart House — switch across all 3 views & open Contraption Inspection modal
        vm.enterRoomFromWorld(RoomId.SMART_HOUSE)
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithTag("smart_house_view_kitchen_pantry").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithTag("smart_house_view_living_hearth").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(500)

        // Open zoomed-in contraption inspection view, toggle Quark & Gate states, inspect assembled STYLE_CONFIG prompt
        composeRule.onNodeWithTag("scene_inspect_contraption_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(250)
        composeRule.onNodeWithTag("contraption_inspection_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("inspect_quark_low_power_chip").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(150)
        assertFalse(vm.uiState.value.isQuarkCharged)
        composeRule.onNodeWithTag("inspect_gate_open_chip").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(150)
        assertTrue(vm.uiState.value.isCurrentGateOpen)
        composeRule.onNodeWithTag("inspect_toggle_prompt_button").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(400)
        composeRule.onNodeWithTag("inspect_assembled_prompt_text").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("contraption_inspect_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertEquals(ActiveOverlay.None, vm.uiState.value.activeOverlay)
        composeRule.onNodeWithTag("scene_effects_overlay_sterling_living_room").assertIsDisplayed()

        // General Grocery — verify SceneEffectsOverlay & interactive Aisle Control brass console buttons
        vm.enterRoomFromWorld(RoomId.CLOCKWORK_MERCANTILE)
        composeRule.mainClock.advanceTimeBy(500)
        vm.enterBuildingInterior()
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithTag("scene_effects_overlay_general_grocery").assertIsDisplayed()
        composeRule.onNodeWithTag("grocery_aisle_btn_baking").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300)
        assertTrue(vm.uiState.value.mercantileSpinNonce >= 1)

        // Whistle-Stop World Kitchen — launch Whistle-Stop Express by clicking a booth train track
        vm.enterRoomFromWorld(RoomId.GRAVY_TRAIN)
        composeRule.mainClock.advanceTimeBy(500)
        vm.enterBuildingInterior()
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithTag("scene_zoom_fit_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onNodeWithTag("whistle_stop_express_launch_button").assertIsDisplayed()
        composeRule.onNodeWithTag("hotspot_track_mexico").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(250)

        composeRule.onNodeWithTag("whistle_stop_express_tracks_layer").assertIsDisplayed()
        composeRule.onNodeWithTag("express_order_ticket_hud").assertIsDisplayed()
        composeRule.onNodeWithTag("express_orders_completed_text").assertIsDisplayed()
        composeRule.onNodeWithTag("express_high_score_text").assertIsDisplayed()
        composeRule.onNodeWithTag("express_reset_run_button").assertIsDisplayed()
        composeRule.onNodeWithTag("express_table_tray").assertIsDisplayed()
        composeRule.onNodeWithTag("express_speed_toggle").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(150)
        assertEquals(com.example.model.ExpressSpeed.BULLET_TRAIN, vm.uiState.value.whistleStopExpress.speed)

        // Tap all Order #1 matching inbound cars and return 3 empty plates to complete Order #1
        val matchingCars = vm.uiState.value.whistleStopExpress.cars.filter {
            !it.isOutboundFlatcar && it.dish in vm.uiState.value.whistleStopExpress.targetDishes
        }
        matchingCars.forEach { car ->
            composeRule.onNodeWithTag("express_car_${car.id}").performClick()
            composeRule.mainClock.advanceTimeBy(100)
        }
        assertEquals(matchingCars.size, vm.uiState.value.whistleStopExpress.collectedDishes.size)

        val flatcars = vm.uiState.value.whistleStopExpress.cars.filter { it.isOutboundFlatcar }
        composeRule.onNodeWithTag("express_empty_plate_stack").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithTag("express_car_${flatcars[0].id}").performClick()
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithTag("express_car_${flatcars[1].id}").performClick()
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithTag("express_car_${flatcars[2].id}").performClick()
        composeRule.mainClock.advanceTimeBy(150)
        assertEquals(3, vm.uiState.value.whistleStopExpress.emptyPlatesReturned)
        assertEquals(1, vm.uiState.value.whistleStopExpress.ordersCompleted)
        assertTrue(vm.uiState.value.whistleStopExpress.highScore >= 1)
        composeRule.onNodeWithTag("express_new_high_score_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("express_play_again_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(150)
        assertEquals(2, vm.uiState.value.whistleStopExpress.currentOrderNumber)

        // Reset Run button resets Orders Completed to 0 while keeping saved High Score intact
        composeRule.onNodeWithTag("express_reset_run_button").performClick()
        composeRule.mainClock.advanceTimeBy(150)
        assertEquals(0, vm.uiState.value.whistleStopExpress.ordersCompleted)
        assertTrue(vm.uiState.value.whistleStopExpress.highScore >= 1)

        composeRule.onNodeWithTag("express_close_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(200)
        assertFalse(vm.uiState.value.whistleStopExpress.isActive)
    }

    @Test
    fun `black bottom dock, zoom-out, and multi-view edge panning work cleanly in Smart House and Kids Wing`() {
        composeRule.mainClock.autoAdvance = false
        val vm = FaradayGameViewModel()
        vm.openPlayableWorld()
        vm.enterRoomFromWorld(RoomId.SMART_HOUSE)
        vm.selectSmartHouseView(SmartHouseView.KITCHEN_PANTRY)

        composeRule.setContent {
            FaradayFallsTheme(darkTheme = true) {
                FaradayFallsApp(viewModel = vm)
            }
        }
        composeRule.mainClock.advanceTimeBy(300)

        // Dedicated black bottom dock and zoom-out controls render below the artwork
        composeRule.onNodeWithTag("scene_black_bottom_dock").assertIsDisplayed()
        composeRule.onNodeWithTag("scene_zoom_out_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onNodeWithTag("scene_zoom_fit_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(150)

        // Smart House edge-panning: KITCHEN_PANTRY -> right -> GREAT_ROOM -> right -> LIVING_HEARTH -> left -> GREAT_ROOM -> left -> KITCHEN_PANTRY
        composeRule.onNodeWithTag("scene_edge_pan_right").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300)
        assertEquals(SmartHouseView.GREAT_ROOM, vm.uiState.value.smartHouseState.activeView)

        composeRule.onNodeWithTag("scene_edge_pan_right").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300)
        assertEquals(SmartHouseView.LIVING_HEARTH, vm.uiState.value.smartHouseState.activeView)

        composeRule.onNodeWithTag("scene_edge_pan_left").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300)
        assertEquals(SmartHouseView.GREAT_ROOM, vm.uiState.value.smartHouseState.activeView)

        composeRule.onNodeWithTag("scene_edge_pan_left").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300)
        assertEquals(SmartHouseView.KITCHEN_PANTRY, vm.uiState.value.smartHouseState.activeView)

        // Kids' Wing edge-panning: AURORA_LAB -> right -> OCEAN_BATHROOM -> right -> STARRY_NEST -> left -> OCEAN_BATHROOM -> left -> AURORA_LAB
        vm.enterRoomFromWorld(RoomId.KIDS_WING)
        vm.selectKidsWingSubRoom(com.example.model.KidsWingSubRoom.AURORA_LAB)
        composeRule.mainClock.advanceTimeBy(550)

        composeRule.onNodeWithTag("scene_edge_pan_right").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300)
        assertEquals(com.example.model.KidsWingSubRoom.OCEAN_BATHROOM, vm.uiState.value.kidsWingSubRoom)

        composeRule.onNodeWithTag("scene_edge_pan_right").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300)
        assertEquals(com.example.model.KidsWingSubRoom.STARRY_NEST, vm.uiState.value.kidsWingSubRoom)

        composeRule.onNodeWithTag("scene_edge_pan_left").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300)
        assertEquals(com.example.model.KidsWingSubRoom.OCEAN_BATHROOM, vm.uiState.value.kidsWingSubRoom)

        composeRule.onNodeWithTag("scene_edge_pan_left").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300)
        assertEquals(com.example.model.KidsWingSubRoom.AURORA_LAB, vm.uiState.value.kidsWingSubRoom)
    }
}
