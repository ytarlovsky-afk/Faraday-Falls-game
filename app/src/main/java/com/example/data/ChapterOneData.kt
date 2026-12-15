package com.example.data

import com.example.model.ChapterOneActionType
import com.example.model.ChapterOneStage
import com.example.model.ChapterOneState
import com.example.model.Hotspot
import com.example.model.HotspotKind
import com.example.model.RoomId
import com.example.model.SmartHouseView

data class LabNotebookPage(
    val id: String,
    val tabLabel: String,
    val title: String,
    val marginNumbers: List<String>,
    val formulas: List<String>,
    val crossedOutMath: String,
    val diagramCaption: String,
    val diagramType: String,
    val arrowsAndDoodles: List<String>,
    val tornWarning: String?,
    val buriedClue: String
)

data class PantryShelfBay(
    val index: Int,
    val name: String,
    val subtitle: String,
    val items: List<String>,
    val detailNote: String,
    val hasBrassKey: Boolean = false
)

data class ChapterOneObjective(
    val stepLabel: String,
    val text: String
)

/**
 * Canonical Chapter 1 ("The House That Ate Dinner") narrative data, chaotic Lab Notebook pages,
 * Endless Pantry rotating shelf bays, objectives, and Story Mode hotspots.
 */
object ChapterOneData {

    val labNotebookPages: List<LabNotebookPage> = listOf(
        LabNotebookPage(
            id = "page_1",
            tabLabel = "p.14 · Mudroom",
            title = "ENTRY 14 — MUDROOM DRAINAGE & HEARTH COUPLING",
            marginNumbers = listOf("4.12 kW", "0.08 s?", "19.7°C", "98-B"),
            formulas = listOf(
                "Q_wash = (V_floor × 2.4) / Δt_drain  ->  CHECK VALVE #4!",
                "T_hearth = 415 K [INSTANT IGNITE]  <-- DO NOT WIRE TO BEDROOM!"
            ),
            crossedOutMath = "∑(boots + snow) × 9.81 = FLOOD!!  no, subtract 14.3 psi...",
            diagramCaption = "Rough wiring doodle: Mudroom Wall Switch → Sub-floor Spray Jets → Hearth Pilot Line",
            diagramType = "mudroom_hearth",
            arrowsAndDoodles = listOf(
                "← Boots OFF floor before pressing switch (mostly solved)",
                "★ Coffee ring stain covering relay #3",
                "↳ Fireplace ignition dips main house bus for ~0.4 seconds (totally normal!! probably)"
            ),
            tornWarning = "NEVER CLEAN THE ████████  — [page corner ripped off & smudged with graphite]",
            buriedClue = "Buried in margin: Brass override for Dining Pedestal moved to Endless Pantry — Shelf Bay #3 behind cinnamon."
        ),
        LabNotebookPage(
            id = "page_2",
            tabLabel = "p.27 · Couch & TV",
            title = "ENTRY 27 — STEALTH VIEWING RECESS & LIVING ROOM EXTRAS",
            marginNumbers = listOf("2.3 m", "72 rpm", "11.4 V", "314?"),
            formulas = listOf(
                "θ_drop = 90°  |  cable_tension = 48 N (whisper-quiet pulley)",
                "Star_Dome_λ = 472 nm  (project only when curtains open?)"
            ),
            crossedOutMath = "Armrest_L = Eject_Cushion -> NO! Move to Stealth_TV_Relay!",
            diagramCaption = "Sketch of sectional couch armrest hiding brass button → ceiling trapdoor → descending screen",
            diagramType = "stealth_tv",
            arrowsAndDoodles = listOf(
                "↑ Hidden brass button tucked inside right sectional armrest",
                "★ Bookshelf sorter: A→Z works (unless someone adds two 'Z' books)",
                "↻ Cozy chair pneumatic footrest — 3 clicks max!"
            ),
            tornWarning = null,
            buriedClue = "Buried doodle: Kitchen faucet intentionally left 100% ordinary ('everyone needs one boring knob for sanity')."
        ),
        LabNotebookPage(
            id = "page_3",
            tabLabel = "p.41 · Pantry & Table",
            title = "ENTRY 41 — ENDLESS PANTRY CAROUSEL & TABLE RETRACTION",
            marginNumbers = listOf("Bay 1–4", "18.6 ft?", "Ø 44 in", "KEY #3"),
            formulas = listOf(
                "L_pantry(apparent) >> L_wall(actual)  [belt-track loop w/ mirror baffle]",
                "Table_Pedestal_Drop: Press RED BUTTON → Plates filed below → Seal Flush"
            ),
            crossedOutMath = "Retrieval_Code: 4-2-1-3  no, 1-2-3-4: Wash -> Hearth -> TV -> Pantry!",
            diagramCaption = "Cross-section of circular dining table pedestal hiding a revolving dish vault & brass keyhole",
            diagramType = "dining_table",
            arrowsAndDoodles = listOf(
                "→ Narrow wooden door in Kitchen opens into rotating pantry track",
                "⚠ DO NOT FORGET: Big Red Button files dinner away immediately!",
                "✓ Safe Retrieval Sequence: Mudroom Wash → Instant Hearth → Stealth TV → Rotating Pantry (skip unlabeled brass lever)"
            ),
            tornWarning = "IF PLATES VANISH: USE BRASS KEY FROM PANTRY BAY #3 BEFORE ANYONE STARVES!",
            buriedClue = "Buried clue: Unlabeled brass lever in the Dining Pedestal is wired to the... wait, where did I wire that?!"
        ),
        LabNotebookPage(
            id = "page_4",
            tabLabel = "p.58 · Upstairs??",
            title = "ENTRY 58 — UPSTAIRS HALLWAY SWITCH BANK (UNFINISHED!)",
            marginNumbers = listOf("SW-1", "SW-2", "SW-3!!", "9.8 m/s²"),
            formulas = listOf(
                "SW-1 = Hall Chime  |  SW-2 = Warm Floor Glow  |  SW-3 = ???",
                "SPRING_K_ATTIC_HATCH = 210 N/m  (TOO STRONG!! REDUCE TUESDAY)"
            ),
            crossedOutMath = "Hallway_Light = SW-3  -> WAIT NO! Swapped SW-3 w/ Attic Ladder Release!",
            diagramCaption = "Frantic arrow pointing from Upstairs Hallway Wall Switch straight up to a spring-loaded wooden ceiling ladder",
            diagramType = "ceiling_ladder",
            arrowsAndDoodles = listOf(
                "⚠ NOTE TO SELF: Label the hallway light switch BEFORE selling the house!",
                "↓ Spring-loaded vintage wooden ceiling ladder drops FAST",
                "★ Tuesday reminder: buy band-aids and travel tissues"
            ),
            tornWarning = "WARNING: DO NOT STAND DIRECTLY UNDER THE HALLWAY HATCH WHEN TESTING LIGHT SWITCHES!",
            buriedClue = "Buried scribble: If the hatch drops, the local clinic in town is ten minutes down the hill."
        )
    )

    val pantryShelves: List<PantryShelfBay> = listOf(
        PantryShelfBay(
            index = 0,
            name = "Bay 1 · Preserves & Winter Syrups",
            subtitle = "Soft amber wall sconces stretch far deeper than the house wall allows",
            items = listOf(
                "Maple Syrup Carboys (labeled '1987–2024')",
                "Sparkling Blackberry Preserves",
                "Pickled Mountain Spruce Tips",
                "Glass Honey Jars stacked 4 deep"
            ),
            detailNote = "Every glass jar sits inside a velvet-lined brass ring so nothing rattles when the track glides."
        ),
        PantryShelfBay(
            index = 1,
            name = "Bay 2 · Rotating Spice Carousel",
            subtitle = "Three-tier brass lazy-Susan spinning smoothly on ball bearings",
            items = listOf(
                "Smoked Paprika & Mountain Sage",
                "Ceylon Cinnamon Quills",
                "Cardamom Pods & Star Anise",
                "Mystery Tin labeled 'DO NOT SNEEZE NEAR'"
            ),
            detailNote = "Give the brass carousel a flick and the whole spice column whistles a soft C-major chord."
        ),
        PantryShelfBay(
            index = 2,
            name = "Bay 3 · Bulk Grains & Brass Key Hook",
            subtitle = "Far back in the softly-lit corridor — an impossibly deep storage run",
            items = listOf(
                "Rolled Oats & Heirloom Popcorn Tins",
                "Hand-stamped Baking Flour Canisters",
                "Tucked Brass Override Key (tag: 'DINING TABLE RETRIEVAL')",
                "Blueprints rolled into an empty pasta tube (mostly coffee stains)"
            ),
            detailNote = "A small brass hook behind the cinnamon jars holds the Dining Table Brass Override Key!",
            hasBrassKey = true
        ),
        PantryShelfBay(
            index = 3,
            name = "Bay 4 · Midnight Cocoa & Oddities",
            subtitle = "More shelves disappear around a gentle corner — additional pantry puzzles coming later",
            items = listOf(
                "Double-Dutch Hot Cocoa Tins",
                "Giant Marshmallow Jars",
                "A labeled jar: 'Emergency Soup (Do Not Shake)'",
                "Locked Brass Hatch ('Future Pantry Puzzle Wing')"
            ),
            detailNote = "Finn squints down the impossibly long lit track. There is definitely more to uncover here in future chapters."
        )
    )

    fun objectiveFor(ch1: ChapterOneState): ChapterOneObjective = when (ch1.stage) {
        ChapterOneStage.ARRIVAL -> when {
            !ch1.admiredHouse -> ChapterOneObjective(
                "Chapter 1 · Step 1 of 7",
                "Admire the snow-bright house & heated driveway, then greet the Realtor."
            )
            !ch1.metRealtor -> ChapterOneObjective(
                "Chapter 1 · Step 1 of 7",
                "Talk to the Realtor by the front path before heading inside."
            )
            else -> ChapterOneObjective(
                "Chapter 1 · Step 1 of 7",
                "Walk up to the front porch and step into the Mudroom."
            )
        }
        ChapterOneStage.MUDROOM -> ChapterOneObjective(
            "Chapter 1 · Step 2 of 7",
            "Stow all 6 coats, mittens, scarf, and boots, then press the Mudroom Floor Switch."
        )
        ChapterOneStage.LIVING_ROOM -> when {
            !ch1.notebookFound -> ChapterOneObjective(
                "Chapter 1 · Step 3 of 7",
                "Find the previous owner's chaotic Lab Notebook on the coffee table (and admire the window!)."
            )
            !ch1.fireplaceLit || !ch1.overheadLightsOn -> ChapterOneObjective(
                "Chapter 1 · Step 3 of 7",
                "Activate both the Fireplace Button and Overhead Lights to test the Living Room."
            )
            !ch1.stealthTvDown -> ChapterOneObjective(
                "Chapter 1 · Step 3 of 7",
                "Investigate the sectional couch and test its hidden armrest button!"
            )
            else -> ChapterOneObjective(
                "Chapter 1 · Step 3 of 7",
                "Try the optional contraptions or head into the Kitchen!"
            )
        }
        ChapterOneStage.KITCHEN -> when {
            !ch1.kitchenCabinetsInspected -> ChapterOneObjective(
                "Chapter 1 · Step 4 of 7",
                "Inspect the upper cabinets, test the kitchen faucet or mystery switches, and find the narrow pantry door."
            )
            else -> ChapterOneObjective(
                "Chapter 1 · Step 4 of 7",
                "Open the narrow wooden Pantry Door on the left to discover the Endless Pantry!"
            )
        }
        ChapterOneStage.PANTRY -> ChapterOneObjective(
            "Chapter 1 · Step 5 of 7",
            "Rotate the Endless Pantry shelves (and grab the Brass Key on Bay #3) to unlock the Dining Room."
        )
        ChapterOneStage.DINING_ROOM -> when {
            !ch1.tableVanished -> ChapterOneObjective(
                "Chapter 1 · Step 6 of 7",
                "Discover and press the Large Red Button under the Dining Table!"
            )
            !ch1.dishesRetrieved -> ChapterOneObjective(
                "Chapter 1 · Step 6 of 7",
                "Investigate the seamless tabletop to retrieve dinner and unlock the Upstairs Hallway."
            )
            else -> ChapterOneObjective(
                "Chapter 1 · Step 6 of 7",
                "Head to the staircase to investigate the Upstairs Hallway!"
            )
        }
        ChapterOneStage.UPSTAIRS_HALLWAY -> when {
            !ch1.ladderAccidentTriggered -> ChapterOneObjective(
                "Chapter 1 · Step 7 of 7",
                "Experiment with the upstairs loft switches and try turning on the Hallway Light."
            )
            !ch1.tissuesFound -> ChapterOneObjective(
                "Chapter 1 · Step 7 of 7",
                "Grab the travel pack of tissues from Lyra's coat pocket right away!"
            )
            !ch1.tissuesApplied -> ChapterOneObjective(
                "Chapter 1 · Step 7 of 7",
                "Tap Zoey to gently press the tissues to her forehead."
            )
            else -> ChapterOneObjective(
                "Chapter 1 Complete",
                "Dr. Arthur's Clinic is unlocked on the Town Map!"
            )
        }
        ChapterOneStage.COMPLETE -> ChapterOneObjective(
            "Chapter 1 Complete",
            "Dr. Arthur's Clinic is unlocked on the Town Map. Explore freely or inspect your Journal!"
        )
    }

    /**
     * Returns Chapter 1 Story Mode hotspots for the active room/view, or null to fall back
     * to the room's standard hotspots (e.g., Mudroom's existing 6-item drag-and-drop puzzle).
     * Every coordinate is measured directly against the natural pixels of its background artwork.
     */
    fun storyModeHotspots(
        roomId: RoomId,
        smartHouseView: SmartHouseView,
        ch1: ChapterOneState
    ): List<Hotspot>? {
        return when (roomId) {
            RoomId.EXTERIOR -> buildList {
                add(
                    Hotspot(
                        id = "ch1_driveway",
                        label = "Heated Driveway & House",
                        normX = 0.58f,
                        normY = 0.89f,
                        normWidth = 0.40f,
                        normHeight = 0.16f,
                        kind = HotspotKind.ChapterOneAction(
                            actionType = ChapterOneActionType.ADMIRE_DRIVEWAY,
                            isRequired = !ch1.admiredHouse
                        )
                    )
                )
                add(
                    Hotspot(
                        id = "ch1_realtor",
                        label = "Meet the Realtor",
                        normX = 0.25f,
                        normY = 0.78f,
                        normWidth = 0.18f,
                        normHeight = 0.18f,
                        kind = HotspotKind.ChapterOneAction(
                            actionType = ChapterOneActionType.MEET_REALTOR,
                            isRequired = !ch1.metRealtor
                        )
                    )
                )
                add(
                    Hotspot(
                        id = "ch1_front_porch",
                        label = if (ch1.metRealtor) "Walk to Front Porch →" else "Front Porch Door",
                        normX = 0.445f,
                        normY = 0.635f,
                        normWidth = 0.20f,
                        normHeight = 0.25f,
                        kind = HotspotKind.ChapterOneAction(
                            actionType = ChapterOneActionType.GOTO_PORCH,
                            isRequired = ch1.metRealtor,
                            isDoorLike = true
                        )
                    )
                )
            }

            RoomId.PORCH -> listOf(
                Hotspot(
                    id = "ch1_porch_realtor",
                    label = "Realtor by Porch Chair",
                    normX = 0.245f,
                    normY = 0.69f,
                    normWidth = 0.20f,
                    normHeight = 0.34f,
                    kind = HotspotKind.ChapterOneAction(
                        actionType = ChapterOneActionType.MEET_REALTOR,
                        isRequired = !ch1.metRealtor
                    )
                ),
                Hotspot(
                    id = "ch1_porch_enter",
                    label = "Enter Mudroom →",
                    normX = 0.53f,
                    normY = 0.50f,
                    normWidth = 0.23f,
                    normHeight = 0.68f,
                    kind = HotspotKind.ChapterOneAction(
                        actionType = ChapterOneActionType.ENTER_MUDROOM,
                        isRequired = true,
                        isDoorLike = true
                    )
                )
            )

            // Reuse existing 6-item Mudroom drag-and-drop puzzle intact!
            RoomId.MUDROOM -> null

            RoomId.SMART_HOUSE -> when (smartHouseView) {
                SmartHouseView.LIVING_HEARTH -> buildList {
                    add(
                        Hotspot(
                            id = "ch1_living_windows",
                            label = "Tall Snowy Windows",
                            normX = 0.12f,
                            normY = 0.40f,
                            normWidth = 0.20f,
                            normHeight = 0.44f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.ADMIRE_LIVING_WINDOWS,
                                isRequired = !ch1.livingAdmired
                            )
                        )
                    )
                    add(
                        Hotspot(
                            id = "ch1_lab_notebook",
                            label = if (ch1.notebookFound) "Open Lab Notebook" else "Chaotic Lab Notebook",
                            normX = 0.56f,
                            normY = 0.79f,
                            normWidth = 0.16f,
                            normHeight = 0.11f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.FIND_NOTEBOOK,
                                isRequired = !ch1.notebookFound
                            )
                        )
                    )
                    add(
                        Hotspot(
                            id = "ch1_fireplace_btn",
                            label = if (ch1.fireplaceLit) "Fireplace: Roaring" else "Fireplace Button",
                            normX = 0.58f,
                            normY = 0.62f,
                            normWidth = 0.17f,
                            normHeight = 0.18f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.TOGGLE_FIREPLACE,
                                isRequired = !ch1.fireplaceLit
                            )
                        )
                    )
                    add(
                        Hotspot(
                            id = "ch1_overhead_lights",
                            label = if (ch1.overheadLightsOn) "Overhead Lights (On)" else "Overhead Lights Switch",
                            normX = 0.382f,
                            normY = 0.585f,
                            normWidth = 0.09f,
                            normHeight = 0.14f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.TOGGLE_OVERHEAD_LIGHTS,
                                isRequired = !ch1.overheadLightsOn
                            )
                        )
                    )
                    add(
                        Hotspot(
                            id = "ch1_couch",
                            label = if (ch1.couchInvestigated) "Armrest Stealth TV Button" else "Sectional Couch",
                            normX = 0.25f,
                            normY = 0.80f,
                            normWidth = 0.34f,
                            normHeight = 0.18f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = if (ch1.couchInvestigated) ChapterOneActionType.TOGGLE_STEALTH_TV else ChapterOneActionType.INVESTIGATE_COUCH,
                                isRequired = !ch1.stealthTvDown
                            )
                        )
                    )
                    add(
                        Hotspot(
                            id = "ch1_opt_telescope",
                            label = "Window Brass Telescope (Optional)",
                            normX = 0.23f,
                            normY = 0.65f,
                            normWidth = 0.09f,
                            normHeight = 0.11f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.OPT_TELESCOPE,
                                isOptional = true
                            )
                        )
                    )
                    add(
                        Hotspot(
                            id = "ch1_opt_bookshelf",
                            label = "Bookshelf Brass Lever (Optional)",
                            normX = 0.74f,
                            normY = 0.57f,
                            normWidth = 0.14f,
                            normHeight = 0.18f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.OPT_BOOKSHELF,
                                isOptional = true
                            )
                        )
                    )
                    add(
                        Hotspot(
                            id = "ch1_opt_armchair",
                            label = "Cozy Reading Chair (Optional)",
                            normX = 0.74f,
                            normY = 0.77f,
                            normWidth = 0.15f,
                            normHeight = 0.16f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.OPT_ARMCHAIR,
                                isOptional = true
                            )
                        )
                    )
                    if (ch1.dishesRetrieved) {
                        add(
                            Hotspot(
                                id = "ch1_living_staircase",
                                label = "Climb Stairs Upstairs →",
                                normX = 0.935f,
                                normY = 0.64f,
                                normWidth = 0.12f,
                                normHeight = 0.34f,
                                kind = HotspotKind.ChapterOneAction(
                                    actionType = ChapterOneActionType.CLIMB_STAIRS,
                                    isRequired = !ch1.upstairsVisited,
                                    isDoorLike = true
                                )
                            )
                        )
                    }
                }

                SmartHouseView.KITCHEN_PANTRY -> listOf(
                    Hotspot(
                        id = "ch1_pantry_door",
                        label = if (ch1.pantryRotated) "Open Endless Pantry" else "Narrow Wooden Pantry Door →",
                        normX = 0.17f,
                        normY = 0.56f,
                        normWidth = 0.14f,
                        normHeight = 0.44f,
                        kind = HotspotKind.ChapterOneAction(
                            actionType = ChapterOneActionType.OPEN_ENDLESS_PANTRY,
                            isRequired = !ch1.pantryRotated,
                            isDoorLike = true
                        )
                    ),
                    Hotspot(
                        id = "ch1_upper_cabinets",
                        label = "High Upper Cabinets",
                        normX = 0.405f,
                        normY = 0.42f,
                        normWidth = 0.12f,
                        normHeight = 0.18f,
                        kind = HotspotKind.ChapterOneAction(
                            actionType = ChapterOneActionType.INSPECT_UPPER_CABINETS,
                            isRequired = !ch1.kitchenCabinetsInspected
                        )
                    ),
                    Hotspot(
                        id = "ch1_kitchen_switches",
                        label = "Kitchen Island Smart Panel",
                        normX = 0.395f,
                        normY = 0.79f,
                        normWidth = 0.10f,
                        normHeight = 0.14f,
                        kind = HotspotKind.ChapterOneAction(
                            actionType = ChapterOneActionType.TEST_MYSTERY_SWITCHES,
                            isOptional = true
                        )
                    ),
                    Hotspot(
                        id = "ch1_kitchen_faucet",
                        label = "Kitchen Sink Faucet (Optional)",
                        normX = 0.735f,
                        normY = 0.58f,
                        normWidth = 0.11f,
                        normHeight = 0.14f,
                        kind = HotspotKind.ChapterOneAction(
                            actionType = ChapterOneActionType.TOGGLE_FAUCET,
                            isOptional = true
                        )
                    )
                )

                SmartHouseView.GREAT_ROOM -> buildList {
                    add(
                        Hotspot(
                            id = "ch1_dining_table",
                            label = when {
                                ch1.dishesRetrieved -> "Restored Dining Table"
                                ch1.tableVanished -> "Investigate Seamless Tabletop"
                                else -> "Set Dining Table"
                            },
                            normX = 0.55f,
                            normY = 0.615f,
                            normWidth = 0.22f,
                            normHeight = 0.09f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.INVESTIGATE_DINING_TABLE,
                                isRequired = ch1.tableVanished && !ch1.dishesRetrieved
                            )
                        )
                    )
                    add(
                        Hotspot(
                            id = "ch1_dining_red_button",
                            label = if (ch1.tableVanished) "Large Red Button (Activated)" else "Large Red Button!",
                            normX = 0.55f,
                            normY = 0.725f,
                            normWidth = 0.12f,
                            normHeight = 0.10f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.PRESS_DINING_RED_BUTTON,
                                isRequired = !ch1.tableVanished
                            )
                        )
                    )
                    if (ch1.dishesRetrieved) {
                        add(
                            Hotspot(
                                id = "ch1_staircase",
                                label = "Head to Upstairs Hallway →",
                                normX = 0.87f,
                                normY = 0.74f,
                                normWidth = 0.20f,
                                normHeight = 0.28f,
                                kind = HotspotKind.ChapterOneAction(
                                    actionType = ChapterOneActionType.CLIMB_STAIRS,
                                    isRequired = !ch1.upstairsVisited,
                                    isDoorLike = true
                                )
                            )
                        )
                    }
                }

                SmartHouseView.UPSTAIRS_HALLWAY -> buildList {
                    add(
                        Hotspot(
                            id = "ch1_upstairs_sw_a",
                            label = "Brass Toggle #1 (Optional)",
                            normX = 0.43f,
                            normY = 0.33f,
                            normWidth = 0.12f,
                            normHeight = 0.14f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.UPSTAIRS_SWITCH_A,
                                isOptional = true
                            )
                        )
                    )
                    add(
                        Hotspot(
                            id = "ch1_upstairs_light",
                            label = if (ch1.ladderAccidentTriggered) "Hallway Light Switch (Tape Over!)" else "Hallway Light Switch",
                            normX = 0.585f,
                            normY = 0.33f,
                            normWidth = 0.13f,
                            normHeight = 0.14f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.UPSTAIRS_HALLWAY_LIGHT,
                                isRequired = !ch1.ladderAccidentTriggered
                            )
                        )
                    )
                    add(
                        Hotspot(
                            id = "ch1_upstairs_sw_b",
                            label = "Glowing Rocker #2 (Optional)",
                            normX = 0.74f,
                            normY = 0.33f,
                            normWidth = 0.12f,
                            normHeight = 0.14f,
                            kind = HotspotKind.ChapterOneAction(
                                actionType = ChapterOneActionType.UPSTAIRS_SWITCH_B,
                                isOptional = true
                            )
                        )
                    )
                    if (ch1.ladderAccidentTriggered && !ch1.tissuesFound) {
                        add(
                            Hotspot(
                                id = "ch1_lyra_tissues",
                                label = "Grab Travel Tissues (Lyra's Coat)",
                                normX = 0.74f,
                                normY = 0.76f,
                                normWidth = 0.16f,
                                normHeight = 0.16f,
                                kind = HotspotKind.ChapterOneAction(
                                    actionType = ChapterOneActionType.FIND_TISSUES,
                                    isRequired = true
                                )
                            )
                        )
                    }
                    if (ch1.ladderAccidentTriggered && ch1.tissuesFound && !ch1.tissuesApplied) {
                        add(
                            Hotspot(
                                id = "ch1_apply_tissues",
                                label = "Apply Tissues to Zoey's Forehead",
                                normX = 0.54f,
                                normY = 0.64f,
                                normWidth = 0.20f,
                                normHeight = 0.18f,
                                kind = HotspotKind.ChapterOneAction(
                                    actionType = ChapterOneActionType.APPLY_TISSUES,
                                    isRequired = true
                                )
                            )
                        )
                    }
                }
            }

            else -> null
        }
    }
}
