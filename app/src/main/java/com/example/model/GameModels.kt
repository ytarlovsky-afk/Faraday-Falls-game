package com.example.model

import androidx.annotation.DrawableRes

enum class RoomId {
    EXTERIOR,
    PORCH,
    MUDROOM,
    SMART_HOUSE,
    KIDS_WING,
    MASTER_SUITE,
    RISING_SPOON,
    GRAVY_TRAIN,
    APOTHECARY,
    CLOCKWORK_MERCANTILE,
    LITTLE_SPROUTS_DEPOT,
    FARADAY_ACADEMY,
    SLEDDING_HILL,
    SECRET_LAB,
    MAIN_STREET
}

enum class HouseMiniGameType(
    val title: String,
    val shortCta: String,
    val locationLabel: String,
    val roomId: RoomId,
    val smartHouseView: SmartHouseView? = null,
    val kidsWingSubRoom: KidsWingSubRoom? = null,
    val isTownGame: Boolean = false,
    val isInlineSceneGame: Boolean = false
) {
    PANTRY_DASH(
        title = "Rotating Pantry Search",
        shortCta = "Search Pantry",
        locationLabel = "Sterling Kitchen & Pantry",
        roomId = RoomId.SMART_HOUSE,
        smartHouseView = SmartHouseView.KITCHEN_PANTRY,
        isInlineSceneGame = true
    ),
    SLEDDING_RUN(
        title = "Sledding Hill Downhill Run",
        shortCta = "Ride Sledding Hill",
        locationLabel = "Sterling Sledding Hill",
        roomId = RoomId.SLEDDING_HILL
    ),
    BUBBLE_POP(
        title = "Ocean Bath Rainbow Bubble Pop",
        shortCta = "Play Bubble Pop",
        locationLabel = "Kids' Ocean Bathroom",
        roomId = RoomId.KIDS_WING,
        kidsWingSubRoom = KidsWingSubRoom.OCEAN_BATHROOM
    ),
    CONSTELLATION_CONNECT(
        title = "Starry Nest Constellation Connect",
        shortCta = "Trace Constellations",
        locationLabel = "Kids' Starry Nest",
        roomId = RoomId.KIDS_WING,
        kidsWingSubRoom = KidsWingSubRoom.STARRY_NEST
    ),
    APOTHECARY_BREW(
        title = "Apothecary Remedy Brewing",
        shortCta = "Brew Remedies",
        locationLabel = "Tom's Faraday Falls Apothecary",
        roomId = RoomId.APOTHECARY,
        isTownGame = true,
        isInlineSceneGame = true
    ),
    QUANTUM_BAKERY(
        title = "Rising Spoon Quantum Bakery",
        shortCta = "Serve Quantum Menu",
        locationLabel = "Tilly's Rising Spoon Bakery",
        roomId = RoomId.RISING_SPOON,
        isTownGame = true,
        isInlineSceneGame = true
    ),
    MOON_LAB_CONTRAPTIONS(
        title = "Moon Lab Contraptions",
        shortCta = "Enter Moon Lab",
        locationLabel = "Faraday Academy • Moon Lab",
        roomId = RoomId.FARADAY_ACADEMY,
        isTownGame = true
    )
}

enum class PassportStampId(
    val title: String,
    val subtitle: String,
    val locationLabel: String,
    val iconEmoji: String,
    val roomId: RoomId,
    val miniGameType: HouseMiniGameType? = null,
    val isExpress: Boolean = false,
    val bronzeScore: Int = 100,
    val silverScore: Int = 400,
    val goldScore: Int = 650
) {
    PANTRY_DASH(
        title = "Pantry Sleuth",
        subtitle = "Rotating Pantry Search",
        locationLabel = "Sterling Kitchen",
        iconEmoji = "🍯",
        roomId = RoomId.SMART_HOUSE,
        miniGameType = HouseMiniGameType.PANTRY_DASH,
        bronzeScore = 150,
        silverScore = 500,
        goldScore = 720
    ),
    SLEDDING_RUN(
        title = "Alpine Sledder",
        subtitle = "Sledding Hill Run",
        locationLabel = "Sledding Hill",
        iconEmoji = "🛷",
        roomId = RoomId.SLEDDING_HILL,
        miniGameType = HouseMiniGameType.SLEDDING_RUN,
        bronzeScore = 150,
        silverScore = 400,
        goldScore = 600
    ),
    BUBBLE_POP(
        title = "Rainbow Bubbler",
        subtitle = "Ocean Bath Bubble Pop",
        locationLabel = "Kids' Ocean Bath",
        iconEmoji = "🫧",
        roomId = RoomId.KIDS_WING,
        miniGameType = HouseMiniGameType.BUBBLE_POP,
        bronzeScore = 150,
        silverScore = 380,
        goldScore = 560
    ),
    CONSTELLATION_CONNECT(
        title = "Star Weaver",
        subtitle = "Starry Nest Constellations",
        locationLabel = "Kids' Starry Nest",
        iconEmoji = "✨",
        roomId = RoomId.KIDS_WING,
        miniGameType = HouseMiniGameType.CONSTELLATION_CONNECT,
        bronzeScore = 200,
        silverScore = 450,
        goldScore = 650
    ),
    WHISTLE_STOP_EXPRESS(
        title = "Express Conductor",
        subtitle = "Whistle-Stop Toy Trains",
        locationLabel = "Whistle-Stop Kitchen",
        iconEmoji = "🚂",
        roomId = RoomId.GRAVY_TRAIN,
        isExpress = true,
        bronzeScore = 1,
        silverScore = 3,
        goldScore = 6
    ),
    APOTHECARY_BREW(
        title = "Herbal Alchemist",
        subtitle = "Herb & Crystal Remedies",
        locationLabel = "Tom's Apothecary",
        iconEmoji = "🧪",
        roomId = RoomId.APOTHECARY,
        miniGameType = HouseMiniGameType.APOTHECARY_BREW,
        bronzeScore = 150,
        silverScore = 450,
        goldScore = 680
    ),
    QUANTUM_BAKERY(
        title = "Quantum Baker",
        subtitle = "Rising Spoon Pastry Orders",
        locationLabel = "The Rising Spoon",
        iconEmoji = "🥐",
        roomId = RoomId.RISING_SPOON,
        miniGameType = HouseMiniGameType.QUANTUM_BAKERY,
        bronzeScore = 150,
        silverScore = 450,
        goldScore = 680
    ),
    MOON_LAB_CONTRAPTIONS(
        title = "Moon Lab Scholar",
        subtitle = "Orrery, Radio & Rover",
        locationLabel = "Faraday Academy",
        iconEmoji = "🔭",
        roomId = RoomId.FARADAY_ACADEMY,
        miniGameType = HouseMiniGameType.MOON_LAB_CONTRAPTIONS,
        bronzeScore = 150,
        silverScore = 420,
        goldScore = 620
    );

    fun starCountFor(score: Int, stamped: Boolean): Int {
        if (!stamped && score <= 0) return 0
        return when {
            score >= goldScore -> 3
            score >= silverScore -> 2
            else -> 1
        }
    }

    companion object {
        fun forMiniGame(type: HouseMiniGameType): PassportStampId =
            entries.first { it.miniGameType == type }
    }
}

enum class PassportBadgeId(
    val title: String,
    val description: String,
    val iconEmoji: String
) {
    SMART_HOUSE_EXPLORER(
        title = "Smart House Explorer",
        description = "Earn all 4 Sterling Smart House stamps.",
        iconEmoji = "🏡"
    ),
    MASTER_APOTHECARY(
        title = "Master Apothecary",
        description = "Brew winter remedies at Tom's Apothecary.",
        iconEmoji = "🌿"
    ),
    QUANTUM_PASTRY_CHEF(
        title = "Quantum Pastry Chef",
        description = "Serve Tilly's Quantum Menu at The Rising Spoon.",
        iconEmoji = "🥐"
    ),
    MOON_LAB_SCHOLAR(
        title = "Moon Lab Scholar",
        description = "Master Faraday Academy's Moon Lab contraptions.",
        iconEmoji = "🌙"
    ),
    EXPRESS_CONDUCTOR(
        title = "Express Conductor",
        description = "Deliver meals on the Whistle-Stop Express.",
        iconEmoji = "🚂"
    ),
    GRAND_FARADAY_COLLECTOR(
        title = "Grand Faraday Collector",
        description = "Collect all 8 House & Town stamps across Faraday Falls!",
        iconEmoji = "🏆"
    )
}

enum class GameMode {
    STORY,
    FREE_EXPLORE
}

enum class ChapterOneStage {
    ARRIVAL,
    MUDROOM,
    LIVING_ROOM,
    KITCHEN,
    PANTRY,
    DINING_ROOM,
    UPSTAIRS_HALLWAY,
    COMPLETE
}

enum class ChapterOneActionType {
    ADMIRE_DRIVEWAY,
    MEET_REALTOR,
    GOTO_PORCH,
    ENTER_MUDROOM,
    ADMIRE_LIVING_WINDOWS,
    FIND_NOTEBOOK,
    TOGGLE_FIREPLACE,
    TOGGLE_OVERHEAD_LIGHTS,
    INVESTIGATE_COUCH,
    TOGGLE_STEALTH_TV,
    OPT_TELESCOPE,
    OPT_BOOKSHELF,
    OPT_ARMCHAIR,
    TOGGLE_FAUCET,
    INSPECT_UPPER_CABINETS,
    TEST_MYSTERY_SWITCHES,
    OPEN_ENDLESS_PANTRY,
    ENTER_DINING_ROOM,
    PRESS_DINING_RED_BUTTON,
    INVESTIGATE_DINING_TABLE,
    CLIMB_STAIRS,
    UPSTAIRS_SWITCH_A,
    UPSTAIRS_SWITCH_B,
    UPSTAIRS_HALLWAY_LIGHT,
    FIND_TISSUES,
    APPLY_TISSUES
}

enum class ManualEntryCategory(val label: String) {
    PRACTICAL("Practical"),
    OPTIONAL("Optional Fun"),
    WARNING("Caution")
}

data class OrganizedManualEntry(
    val id: String,
    val room: String,
    val controlName: String,
    val instruction: String,
    val category: ManualEntryCategory = ManualEntryCategory.PRACTICAL
)

data class DialogueBeat(
    val speaker: String,
    val text: String,
    val badge: String? = null,
    val ctaLabel: String? = null,
    val ctaAction: String? = null
)

data class DialogueLogEntry(
    val id: String,
    val roomTitle: String,
    val title: String,
    val beats: List<DialogueBeat>
)

data class ChapterOneState(
    val stage: ChapterOneStage = ChapterOneStage.ARRIVAL,
    val admiredHouse: Boolean = false,
    val metRealtor: Boolean = false,
    val mudroomWarned: Boolean = false,
    val mudroomCleaned: Boolean = false,
    val livingAdmired: Boolean = false,
    val notebookFound: Boolean = false,
    val fireplaceLit: Boolean = false,
    val overheadLightsOn: Boolean = false,
    val flickerWitnessed: Boolean = false,
    val couchInvestigated: Boolean = false,
    val stealthTvDown: Boolean = false,
    val telescopeUsed: Boolean = false,
    val bookshelfAlphabetized: Boolean = false,
    val armchairReclined: Boolean = false,
    val kitchenFaucetTested: Boolean = false,
    val kitchenCabinetsInspected: Boolean = false,
    val kitchenSwitchesTested: Boolean = false,
    val pantryDiscovered: Boolean = false,
    val pantryRotated: Boolean = false,
    val pantryShelfIndex: Int = 0,
    val pantrySpicesSpun: Boolean = false,
    val pantryJarsExplored: Boolean = false,
    val diningButtonPressed: Boolean = false,
    val tableVanished: Boolean = false,
    val tableInvestigated: Boolean = false,
    val dishesRetrieved: Boolean = false,
    val upstairsVisited: Boolean = false,
    val upstairsSwitchATested: Boolean = false,
    val upstairsSwitchBTested: Boolean = false,
    val ladderAccidentTriggered: Boolean = false,
    val tissuesFound: Boolean = false,
    val tissuesApplied: Boolean = false,
    val clinicUnlocked: Boolean = false,
    val chapterCompleted: Boolean = false,
    val notebookPage: Int = 0,
    val organizedManual: List<OrganizedManualEntry> = emptyList()
) {
    fun isStageUnlocked(target: ChapterOneStage): Boolean = stage.ordinal >= target.ordinal

    val optionalContraptionsCount: Int
        get() = listOf(
            telescopeUsed,
            bookshelfAlphabetized,
            armchairReclined,
            kitchenFaucetTested,
            pantrySpicesSpun,
            pantryJarsExplored,
            upstairsSwitchATested,
            upstairsSwitchBTested
        ).count { it }
}

enum class SmartHouseView(val label: String) {
    GREAT_ROOM("Dining & Great Room"),
    KITCHEN_PANTRY("Kitchen & Pantry"),
    LIVING_HEARTH("Living Room"),
    UPSTAIRS_HALLWAY("Upstairs Hallway")
}

enum class KidsWingSubRoom(val label: String) {
    AURORA_LAB("Aurora Lab"),
    STARRY_NEST("Starry Nest"),
    OCEAN_BATHROOM("Ocean Bath")
}

enum class ItemId {
    SMART_HOUSE_MANUAL,
    BRASS_OVERRIDE_KEY,
    CRYSTALLIZED_HONEY,
    LAB_NOTEBOOK,
    CONDUCTOR_KEY,
    TRAIN_SCHEDULE,
    COPPER_LEAD,
    RIDGE_CRYSTAL,
    MINERAL_CHARM
}

enum class ItemIconType {
    HONEY,
    SCROLL,
    KEY,
    MUSIC,
    COIL,
    STAR_PRISM,
    RIBBON
}

enum class PuzzleType {
    MUDROOM_SYSTEM,
    SMART_HOUSE_PANEL,
    OVEN_DIAL_LOCK,
    TRAIN_CHIMES,
    BEDROCK_SWITCHBOARD,
    RESONANT_RINGS
}

enum class MudroomActionType {
    ACTIVATE_SYSTEM_BUTTON,
    ENTER_LIVING_ROOM
}

enum class SmartHouseActionType {
    PUSH_FIREPLACE_BUTTON,
    INSPECT_FIREPLACE,
    INTERACT_PANTRY
}

enum class GravyTrainActionType {
    SELECT_KIDS_TRAIN_FOOD,
    SELECT_FINN_END_FOOD,
    LAUNCH_EXPRESS
}

enum class KidsWingActionType {
    TOGGLE_AURORA_BED,
    CRAWL_SECRET_TUNNEL,
    TRIGGER_BUBBLE_BATHROOM
}

enum class ApothecaryActionType {
    INSPECT_GLOWING_CELLAR,
    MIX_TWO_ROCK_SALVE
}

enum class MercantileActionType {
    SPIN_CAROUSEL
}

enum class GeneralGroceryAisle(val label: String, val summary: String) {
    CEREAL("Cereal", "Honey-oat loops, starry cornflakes, and alpine granola spin into reach!"),
    DRY_GOODS("Dry Goods", "Mason jars of wild rice, lentils, rolled oats, and winter beans glide forward!"),
    BAKING("Baking", "Pastry flour, cinnamon tins, maple sugar, and cocoa rotate into the archway!"),
    CANNED("Canned", "Heirloom tomato jars, spiced pears, and alpine broth tins lock into place!"),
    SNACKS("Snacks", "Peppermint bark, spiced winter crackers, and honey-roasted nuts roll around!"),
    HOUSEHOLD("Household", "Beeswax tapers, brass polish, wool soaps, and lantern wicks slide right up!")
}

enum class ExpressRegion(val label: String, val accentHex: Long) {
    MEXICO("México", 0xFFE57373),
    ITALIA("Italia", 0xFF66BB6A),
    IRELAND("Ireland", 0xFF2E9B5F),
    CHINA("China", 0xFFFFB74D)
}

enum class ExpressDish(
    val region: ExpressRegion,
    val label: String,
    val shortLabel: String = label.take(7)
) {
    // Expanded México Counter Pool (7 visually distinct dishes)
    ENCHILADAS(ExpressRegion.MEXICO, "Enchiladas", "Enchil."),
    SOPES(ExpressRegion.MEXICO, "Sopes", "Sopes"),
    QUESADILLAS(ExpressRegion.MEXICO, "Quesadillas", "Quesad."),
    TACOS(ExpressRegion.MEXICO, "Street Tacos", "Tacos"),
    TAMALES(ExpressRegion.MEXICO, "Tamales", "Tamales"),
    ELOTE(ExpressRegion.MEXICO, "Elote", "Elote"),
    CHURROS(ExpressRegion.MEXICO, "Churros", "Churros"),
    // Italia Counter Pool
    RAVIOLI(ExpressRegion.ITALIA, "Ravioli", "Ravioli"),
    BRUSCHETTA(ExpressRegion.ITALIA, "Bruschetta", "Brusch."),
    // Ireland Counter Pool (6 visually distinct dishes)
    SHEPHERDS_PIE(ExpressRegion.IRELAND, "Shepherd's Pie", "Shep.Pie"),
    FISH_AND_CHIPS(ExpressRegion.IRELAND, "Fish & Chips", "Fish&Chp"),
    BANGERS_AND_MASH(ExpressRegion.IRELAND, "Bangers & Mash", "Bangers"),
    IRISH_STEW(ExpressRegion.IRELAND, "Irish Stew", "Stew"),
    IRISH_SODA_BREAD(ExpressRegion.IRELAND, "Irish Soda Bread", "Soda Brd"),
    BOXTY_PANCAKES(ExpressRegion.IRELAND, "Boxty Pancakes", "Boxty"),
    // China Counter Pool
    DUMPLINGS(ExpressRegion.CHINA, "Dumplings", "Dumpl."),
    BAO(ExpressRegion.CHINA, "Bao", "Bao")
}

enum class ExpressSpeed(val label: String, val loopDurationMs: Int) {
    LOCAL_EXPRESS("Local Express", 9000),
    BULLET_TRAIN("Bullet Train", 4800)
}

data class ExpressTrainCar(
    val id: String,
    val region: ExpressRegion,
    val isOutboundFlatcar: Boolean,
    val dish: ExpressDish? = null,
    val phaseOffset: Float = 0f,
    val clocheLifted: Boolean = false,
    val plateLoaded: Boolean = false
)

data class ExpressFlyingDish(
    val id: Long,
    val dish: ExpressDish,
    val startNormX: Float,
    val startNormY: Float
)

data class ExpressSteamPuff(
    val id: Long,
    val normX: Float,
    val normY: Float
)

data class WhistleStopExpressState(
    val isActive: Boolean = false,
    val speed: ExpressSpeed = ExpressSpeed.LOCAL_EXPRESS,
    val currentOrderNumber: Int = 1,
    val ordersCompleted: Int = 0,
    val highScore: Int = 0,
    val isNewHighScore: Boolean = false,
    val orderCounted: Boolean = false,
    val targetDishes: List<ExpressDish> = generateOrderDishes(orderNumber = 1, seed = 0),
    val collectedDishes: Set<ExpressDish> = emptySet(),
    val emptyPlatesRemaining: Int = 3,
    val emptyPlatesReturned: Int = 0,
    val selectedPlateFromTray: Boolean = false,
    val cars: List<ExpressTrainCar> = carsForOrder(generateOrderDishes(orderNumber = 1, seed = 0), seed = 0),
    val rewardClaimed: Boolean = false,
    val lastFeedback: String = "Order #1 up! Tap matching golden cloches across all 4 counters & return 3 empty plates!",
    val flyingDish: ExpressFlyingDish? = null,
    val steamPuff: ExpressSteamPuff? = null
) {
    val isOrderComplete: Boolean
        get() = targetDishes.all { it in collectedDishes } && emptyPlatesReturned >= 3

    /**
     * Smooth progressive speed-up: +9% train speed per completed order, capped at a fast
     * but playable 2.15x maximum multiplier.
     */
    val speedMultiplier: Float
        get() = speedMultiplierFor(ordersCompleted)

    val effectiveLoopDurationMs: Int
        get() = (speed.loopDurationMs / speedMultiplier).toInt().coerceAtLeast(MIN_LOOP_DURATION_MS)

    companion object {
        const val SPEED_INCREMENT_PER_ORDER = 0.09f
        const val MAX_SPEED_MULTIPLIER = 2.15f
        const val MIN_LOOP_DURATION_MS = 2200
        const val MAX_ORDER_ITEMS = 6

        fun speedMultiplierFor(ordersCompleted: Int): Float =
            (1f + ordersCompleted.coerceAtLeast(0) * SPEED_INCREMENT_PER_ORDER)
                .coerceAtMost(MAX_SPEED_MULTIPLIER)

        /**
         * Progressive order length curve:
         * - Order 1..2: 2 dishes (gentle ramp-in)
         * - Order 3..4: 3 dishes
         * - Order 5: 4 dishes
         * - Order 6: 5 dishes
         * - Order 7+: 6 dishes (maximum)
         */
        fun targetItemCountForOrder(orderNumber: Int): Int = when {
            orderNumber <= 2 -> 2
            orderNumber <= 4 -> 3
            orderNumber == 5 -> 4
            orderNumber == 6 -> 5
            else -> MAX_ORDER_ITEMS
        }

        /**
         * Deterministically picks [targetItemCountForOrder] visually distinct dishes spread across
         * all 4 cuisine counters (highlighting México & Ireland early and cycling through all 17 dishes).
         */
        fun generateOrderDishes(orderNumber: Int, seed: Int): List<ExpressDish> {
            val count = targetItemCountForOrder(orderNumber).coerceIn(1, MAX_ORDER_ITEMS)
            val safeSeed = (seed % 1024 + 1024) % 1024
            val featuredOrder = listOf(
                ExpressRegion.MEXICO,
                ExpressRegion.IRELAND,
                ExpressRegion.ITALIA,
                ExpressRegion.CHINA
            )
            val orderedRegions = List(featuredOrder.size) { idx ->
                featuredOrder[(safeSeed + idx) % featuredOrder.size]
            }
            val firstPass = orderedRegions.mapIndexed { idx, region ->
                val options = ExpressDish.entries.filter { it.region == region }
                options[(safeSeed + idx * 2) % options.size]
            }
            val secondPass = orderedRegions.mapIndexed { idx, region ->
                val options = ExpressDish.entries.filter { it.region == region }
                options[(safeSeed + idx * 2 + 1) % options.size]
            }
            return (firstPass + secondPass).distinct().take(count)
        }

        /**
         * Builds all 4 regional train consists (2 inbound dish cars + 1 outbound empty-plate Return
         * flatcar per counter = 12 cars) guaranteeing every dish in [targetDishes] spawns on its
         * matching regional train while remaining slots rotate through the expanded menu pools.
         */
        fun carsForOrder(targetDishes: List<ExpressDish>, seed: Int = 0): List<ExpressTrainCar> {
            val safeSeed = (seed % 1024 + 1024) % 1024
            val result = mutableListOf<ExpressTrainCar>()
            ExpressRegion.entries.forEachIndexed { regIdx, region ->
                val pool = ExpressDish.entries.filter { it.region == region }
                val needed = targetDishes.filter { it.region == region }
                val chosen = needed.toMutableList()
                var cursor = (safeSeed + regIdx * 3) % pool.size
                while (chosen.size < 2 && pool.isNotEmpty()) {
                    val candidate = pool[cursor % pool.size]
                    if (candidate !in chosen) chosen.add(candidate)
                    cursor++
                    if (cursor > pool.size * 3) break
                }
                val slug = region.name.lowercase()
                chosen.take(2).forEachIndexed { slotIdx, dish ->
                    result.add(
                        ExpressTrainCar(
                            id = "car_${slug}_d${slotIdx}_${dish.name.lowercase()}",
                            region = region,
                            isOutboundFlatcar = false,
                            dish = dish,
                            phaseOffset = if (slotIdx == 0) 0.08f else 0.58f
                        )
                    )
                }
                result.add(
                    ExpressTrainCar(
                        id = "car_${slug}_flatcar",
                        region = region,
                        isOutboundFlatcar = true,
                        dish = null,
                        phaseOffset = 0.16f
                    )
                )
            }
            return result
        }

        fun defaultExpressCars(): List<ExpressTrainCar> =
            carsForOrder(generateOrderDishes(orderNumber = 1, seed = 0), seed = 0)
    }
}

enum class GravyTrainFoodSource {
    TUSCAN_TRAIN,
    GENERAL_PICKUP_ENDS
}

enum class GravyTrainDishId(
    val displayName: String,
    val stationLabel: String,
    val description: String,
    val source: GravyTrainFoodSource,
    val targetDiner: String?
) {
    AYLA_SPAGHETTI(
        displayName = "Classic Spaghetti",
        stationLabel = "Tuscan Train Car #1",
        description = "Steaming miniature bowl under a glass dome — Ayla points and cheers 'Pa-ta!'",
        source = GravyTrainFoodSource.TUSCAN_TRAIN,
        targetDiner = "Ayla"
    ),
    ZOEY_BUTTERED_PENNE(
        displayName = "Buttered Penne",
        stationLabel = "Tuscan Train Car #2",
        description = "Plain buttered penne with no sauce — Zoey's pasta flight Trial #1",
        source = GravyTrainFoodSource.TUSCAN_TRAIN,
        targetDiner = "Zoey"
    ),
    ZOEY_MARINARA_RIGATONI(
        displayName = "Marinara Rigatoni",
        stationLabel = "Tuscan Train Car #3",
        description = "Bright tomato marinara over rigatoni — Zoey's pasta flight Trial #2",
        source = GravyTrainFoodSource.TUSCAN_TRAIN,
        targetDiner = "Zoey"
    ),
    ZOEY_MEAT_FUSILLI(
        displayName = "Meat Sauce Fusilli",
        stationLabel = "Tuscan Train Car #4",
        description = "Hearty meat sauce atop twirled fusilli — Zoey's pasta flight Trial #3",
        source = GravyTrainFoodSource.TUSCAN_TRAIN,
        targetDiner = "Zoey"
    ),
    LYRA_CHEESE_RAVIOLI(
        displayName = "Cheese Ravioli",
        stationLabel = "Tuscan Train Car #5",
        description = "Delicate cheese ravioli under a warming dome — Lyra's comfort favorite",
        source = GravyTrainFoodSource.TUSCAN_TRAIN,
        targetDiner = null
    ),
    LYRA_FETTUCCINE_ALFREDO(
        displayName = "Fettuccine Alfredo",
        stationLabel = "Tuscan Train Car #6",
        description = "Creamy fettuccine Alfredo — Lyra's second comfort plate",
        source = GravyTrainFoodSource.TUSCAN_TRAIN,
        targetDiner = null
    ),
    FINN_STREET_TACOS(
        displayName = "Street Tacos",
        stationLabel = "Mexican Plaza End",
        description = "Exposed turnaround curve beneath colorful papel picado banners",
        source = GravyTrainFoodSource.GENERAL_PICKUP_ENDS,
        targetDiner = "Finn"
    ),
    FINN_SUSHI_ROLL(
        displayName = "Sushi Roll",
        stationLabel = "Asian Market End",
        description = "Exposed turnaround curve glowing beneath red pagoda lanterns",
        source = GravyTrainFoodSource.GENERAL_PICKUP_ENDS,
        targetDiner = "Finn"
    ),
    FINN_SHEPHERDS_PIE(
        displayName = "Shepherd's Pie",
        stationLabel = "Ireland Counter",
        description = "Miniature crock on the emerald Ireland castle-and-cottage turnaround curve",
        source = GravyTrainFoodSource.GENERAL_PICKUP_ENDS,
        targetDiner = "Finn"
    ),
    END_CHICKEN_ENCHILADAS(
        displayName = "Chicken Enchiladas",
        stationLabel = "Mexican Plaza End",
        description = "Steaming enchiladas with rice & frijoles from the Mexican loop",
        source = GravyTrainFoodSource.GENERAL_PICKUP_ENDS,
        targetDiner = null
    ),
    END_FRIED_RICE(
        displayName = "Steaming Fried Rice",
        stationLabel = "Asian Market End",
        description = "Fragrant wok-tossed rice gliding around the pagoda curve",
        source = GravyTrainFoodSource.GENERAL_PICKUP_ENDS,
        targetDiner = null
    ),
    END_FLAKY_BISCUITS(
        displayName = "Southern Biscuits",
        stationLabel = "Country-Kitchen End",
        description = "Warm buttered biscuits & gravy from the country-kitchen depot",
        source = GravyTrainFoodSource.GENERAL_PICKUP_ENDS,
        targetDiner = null
    )
}

enum class MudroomDropZone(val label: String) {
    COAT_HOOKS("Brass Coat Hooks"),
    CUBBY_BASKETS("Upper Cubby Baskets"),
    FLOOR_TILES("Tiled Floor Sensors")
}

enum class MudroomItemId(
    val displayName: String,
    val shortName: String,
    val targetZone: MudroomDropZone,
    val spotHint: String,
    val normX: Float,
    val normY: Float
) {
    FALLEN_PARKA(
        displayName = "Fallen Parka",
        shortName = "Parka",
        targetZone = MudroomDropZone.COAT_HOOKS,
        spotHint = "draped beside the left counter edge near the front corner",
        normX = 0.19f,
        normY = 0.68f
    ),
    PUFFER_COAT(
        displayName = "Striped Puffer",
        shortName = "Puffer",
        targetZone = MudroomDropZone.COAT_HOOKS,
        spotHint = "slipped onto the right side of the oak bench cushion",
        normX = 0.67f,
        normY = 0.66f
    ),
    KNIT_MITTENS(
        displayName = "Knit Mittens",
        shortName = "Mittens",
        targetZone = MudroomDropZone.CUBBY_BASKETS,
        spotHint = "tossed on the left side of the wooden bench cushion",
        normX = 0.36f,
        normY = 0.66f
    ),
    PLAID_SCARF(
        displayName = "Beanie & Scarf",
        shortName = "Scarf",
        targetZone = MudroomDropZone.CUBBY_BASKETS,
        spotHint = "draped across the middle of the wooden bench cushion",
        normX = 0.51f,
        normY = 0.66f
    ),
    SNOW_BOOTS(
        displayName = "Snow Boots",
        shortName = "Boots",
        targetZone = MudroomDropZone.FLOOR_TILES,
        spotHint = "tipped sideways on the left tiled floor beside the glowing sensor",
        normX = 0.36f,
        normY = 0.88f
    ),
    WET_SNEAKERS(
        displayName = "Muddy Sneakers",
        shortName = "Shoes",
        targetZone = MudroomDropZone.FLOOR_TILES,
        spotHint = "kicked crooked on the right tiled floor beside the glowing sensor",
        normX = 0.65f,
        normY = 0.89f
    )
}

enum class SoundEffectType {
    CHIME,
    WATER_SPLASH,
    VICTORY
}

data class SoundEvent(
    val id: Long,
    val type: SoundEffectType
)

enum class ChoiceId {
    SMART_HOUSE_SCIENCE,
    KIDS_WING_EXPLORE,
    RISING_SPOON_BAKE,
    GRAVY_TRAIN_TEST,
    APOTHECARY_REMEDY,
    THINK_TANK_SECRET,
    MAIN_STREET_TOAST
}

enum class ScreenMode {
    TITLE,
    WORLD_MAP,
    PLAYING,
    FINALE
}

data class WorldLocationPin(
    val id: String,
    val title: String,
    val subtitle: String,
    val chapterBadge: String,
    val roomId: RoomId,
    val normX: Float,
    val normY: Float,
    val accentHex: Long
)

data class WorldDiscoverySpot(
    val id: String,
    val title: String,
    val chapterBadge: String,
    val description: String,
    val normX: Float,
    val normY: Float
)

data class WorldMapState(
    val playerX: Float = 0.45f,
    val playerY: Float = 0.75f,
    val facingRight: Boolean = true,
    val zoomScale: Float? = null,
    val hasVisitedWorld: Boolean = false,
    val discoveredSpots: Set<String> = emptySet(),
    val activeDiscovery: WorldDiscoverySpot? = null
)

data class InventoryItem(
    val id: ItemId,
    val name: String,
    val shortName: String,
    val description: String,
    val clueText: String? = null,
    val iconType: ItemIconType
)

data class StoryChoiceOption(
    val optionId: String,
    val label: String,
    val subtitle: String,
    val reactionText: String,
    val cheerTag: String,
    val finaleSnippet: String
)

data class StoryChoiceEvent(
    val id: ChoiceId,
    val speakerName: String,
    val speakerRole: String,
    val prompt: String,
    val options: List<StoryChoiceOption>
)

sealed interface HotspotKind {
    data class FindItem(
        val itemId: ItemId,
        val discoveryTitle: String,
        val discoveryStory: String,
        val afterFoundMessage: String
    ) : HotspotKind

    data class RescueFluff(
        val discoveryTitle: String,
        val discoveryStory: String,
        val afterFoundMessage: String
    ) : HotspotKind

    data class StoryCharacter(
        val choiceId: ChoiceId,
        val afterChoiceMessage: String
    ) : HotspotKind

    data class UseItemOrPuzzle(
        val requiredItems: List<ItemId>,
        val requiresFluff: Boolean = false,
        val missingFluffPrompt: String = "",
        val missingItemPrompt: String,
        val onItemPlacedMessage: String,
        val puzzleType: PuzzleType,
        val solvedMessage: String
    ) : HotspotKind

    data class InspectLore(
        val title: String,
        val story: String
    ) : HotspotKind

    data class SceneTransition(
        val targetRoomId: RoomId,
        val transitionHint: String
    ) : HotspotKind

    data class EnterBuildingInterior(
        val transitionHint: String
    ) : HotspotKind

    data class MudroomPickup(
        val itemId: MudroomItemId
    ) : HotspotKind

    data class MudroomDropTarget(
        val zone: MudroomDropZone
    ) : HotspotKind

    data class MudroomAction(
        val actionType: MudroomActionType
    ) : HotspotKind

    data class SmartHouseAction(
        val actionType: SmartHouseActionType
    ) : HotspotKind

    data class GravyTrainAction(
        val actionType: GravyTrainActionType
    ) : HotspotKind

    data class KidsWingAction(
        val actionType: KidsWingActionType
    ) : HotspotKind

    data class ApothecaryAction(
        val actionType: ApothecaryActionType
    ) : HotspotKind

    data class MercantileAction(
        val actionType: MercantileActionType
    ) : HotspotKind

    data class ChapterOneAction(
        val actionType: ChapterOneActionType,
        val isRequired: Boolean = false,
        val isOptional: Boolean = false,
        val isDoorLike: Boolean = false
    ) : HotspotKind
}

data class Hotspot(
    val id: String,
    val label: String,
    val normX: Float,
    val normY: Float,
    val normWidth: Float = 0.14f,
    val normHeight: Float = 0.18f,
    val kind: HotspotKind,
    val smartHouseView: SmartHouseView? = null,
    val kidsWingSubRoom: KidsWingSubRoom? = null
)

data class BuildingExteriorDefinition(
    @DrawableRes val imageRes: Int,
    val imageAspectRatio: Float = 16f / 9f,
    val title: String,
    val subtitle: String,
    val introStory: String,
    val doorHotspotId: String,
    val hotspots: List<Hotspot>
)

data class RoomDefinition(
    val id: RoomId,
    val number: Int,
    val title: String,
    val subtitle: String,
    @DrawableRes val imageRes: Int,
    val imageAspectRatio: Float = 4f / 3f,
    val introStory: String,
    val exitLabel: String,
    val hotspots: List<Hotspot>,
    val puzzleType: PuzzleType? = null,
    val exteriorView: BuildingExteriorDefinition? = null
)

data class JournalEntry(
    val title: String,
    val body: String,
    val roomTitle: String,
    val isChoice: Boolean = false
)

sealed interface ActiveOverlay {
    data object None : ActiveOverlay
    data class MessageCard(
        val title: String,
        val body: String,
        val badge: String? = null,
        val itemUnlocked: InventoryItem? = null,
        val quickUseItemId: ItemId? = null,
        val quickUseHotspotId: String? = null,
        val launchMiniGame: HouseMiniGameType? = null,
        val launchMiniGameLabel: String? = null
    ) : ActiveOverlay

    data class StoryChoiceModal(val event: StoryChoiceEvent) : ActiveOverlay
    data class PuzzleModal(val puzzleType: PuzzleType) : ActiveOverlay
    data class HouseMiniGameModal(val gameType: HouseMiniGameType) : ActiveOverlay
    data object PassportModal : ActiveOverlay
    data class FluffHintModal(val hint: String, val fluffMood: String, val fluffRescued: Boolean) : ActiveOverlay
    data class ItemInspectModal(val item: InventoryItem) : ActiveOverlay
    data object GravyTrainKidsModal : ActiveOverlay
    data object GravyTrainFinnModal : ActiveOverlay
    data object ContraptionInspectionModal : ActiveOverlay
    data object JournalModal : ActiveOverlay
    data object MapModal : ActiveOverlay
    data class DialogueSequenceModal(
        val beats: List<DialogueBeat>,
        val currentIndex: Int = 0
    ) : ActiveOverlay
    data object LabNotebookModal : ActiveOverlay
    data object EndlessPantryModal : ActiveOverlay
    data object ChapterOneCompleteModal : ActiveOverlay
}

data class MudroomState(
    val collectedItems: Set<MudroomItemId> = emptySet(),
    val placedItems: Set<MudroomItemId> = emptySet(),
    val selectedItem: MudroomItemId? = null,
    val isFlooding: Boolean = false,
    val floodSequenceNonce: Int = 0,
    val systemActivated: Boolean = false
) {
    val trayItems: List<MudroomItemId>
        get() = MudroomItemId.entries.filter { it in collectedItems && it !in placedItems }

    val coatsCount: Int
        get() = listOf(MudroomItemId.FALLEN_PARKA, MudroomItemId.PUFFER_COAT).count { it in placedItems }

    val accessoriesCount: Int
        get() = listOf(MudroomItemId.KNIT_MITTENS, MudroomItemId.PLAID_SCARF).count { it in placedItems }

    val bootsCount: Int
        get() = listOf(MudroomItemId.SNOW_BOOTS, MudroomItemId.WET_SNEAKERS).count { it in placedItems }

    val coatsHung: Boolean
        get() = coatsCount == 2

    val accessoriesStored: Boolean
        get() = accessoriesCount == 2

    val bootsLinedUp: Boolean
        get() = bootsCount == 2

    val allTasksComplete: Boolean
        get() = placedItems.size == MudroomItemId.entries.size
}

data class SmartHousePuzzleState(
    val activeView: SmartHouseView = SmartHouseView.GREAT_ROOM,
    val pantryOpen: Boolean = false,
    val fireplaceLit: Boolean = false,
    val fireplaceFlickerNonce: Int = 0,
    val enteredSequence: List<Int> = emptyList(),
    val ladderTriggered: Boolean = false,
    val feedbackMessage: String = "Activate the 4 safe house controls in the Tattered Lab Notebook's order—avoid the unlabeled brass lever!"
)

data class OvenDialPuzzleState(
    val dials: List<Int> = listOf(2, 0, 3, 1),
    val errorShakeCount: Int = 0
)

data class TrainChimePuzzleState(
    val enteredSequence: List<Int> = emptyList(),
    val lastTappedBell: Int? = null,
    val feedbackMessage: String = "Tap the 4 regional route chimes from Sylvie & Walt's schedule!"
)

data class GravyTrainMealState(
    val kidsSelectedDishes: Set<GravyTrainDishId> = emptySet(),
    val finnSelectedDishes: Set<GravyTrainDishId> = emptySet(),
    val kidsFeedback: String = "Swivel around on your stool and lift glass warming domes off the passing Tuscan train for Ayla ('Pa-ta!') and Zoey's 3-pasta scientific tasting flight!",
    val finnFeedback: String = "Stroll to the General Pickup curved turnaround ends of the México, China, and Ireland counters to assemble Finn's eclectic international sampler!"
) {
    val aylaServed: Boolean
        get() = GravyTrainDishId.AYLA_SPAGHETTI in kidsSelectedDishes

    val zoeyPastaCount: Int
        get() = listOf(
            GravyTrainDishId.ZOEY_BUTTERED_PENNE,
            GravyTrainDishId.ZOEY_MARINARA_RIGATONI,
            GravyTrainDishId.ZOEY_MEAT_FUSILLI
        ).count { it in kidsSelectedDishes }

    val kidsMealComplete: Boolean
        get() = aylaServed && zoeyPastaCount == 3

    val finnDishCount: Int
        get() = listOf(
            GravyTrainDishId.FINN_STREET_TACOS,
            GravyTrainDishId.FINN_SUSHI_ROLL,
            GravyTrainDishId.FINN_SHEPHERDS_PIE
        ).count { it in finnSelectedDishes }

    val finnMealComplete: Boolean
        get() = finnDishCount == 3

    val allMealsServed: Boolean
        get() = kidsMealComplete && finnMealComplete
}

data class BedrockCircuitPuzzleState(
    // Solvable in 3 moves: Flip Mudroom (0), Bedrock (2), Aurora (3)
    val bulbsOn: List<Boolean> = listOf(true, false, false, true, false, true),
    val movesCount: Int = 0
)

data class ResonantRingsPuzzleState(
    val outerStep: Int = 4,
    val middleStep: Int = 3,
    val innerStep: Int = 1
)

data class GameUiState(
    val screenMode: ScreenMode = ScreenMode.TITLE,
    val gameMode: GameMode = GameMode.STORY,
    val chapterOneState: ChapterOneState = ChapterOneState(),
    val currentRoomId: RoomId = RoomId.EXTERIOR,
    val unlockedRooms: Set<RoomId> = RoomId.entries.toSet(),
    val visitedRooms: Set<RoomId> = emptySet(),
    val viewingBuildingExterior: Boolean = false,
    val fluffRescued: Boolean = false,
    val inventory: List<ItemId> = emptyList(),
    val usedItems: Set<ItemId> = emptySet(),
    val placedItemsByHotspot: Map<String, Set<ItemId>> = emptyMap(),
    val selectedItemId: ItemId? = null,
    val solvedPuzzles: Set<PuzzleType> = emptySet(),
    val choicesMade: Map<ChoiceId, StoryChoiceOption> = emptyMap(),
    val inspectedHotspots: Set<String> = emptySet(),
    val journal: List<JournalEntry> = emptyList(),
    val dialogueHistory: List<DialogueLogEntry> = emptyList(),
    val dialogueMinimized: Boolean = false,
    val storyBannerText: String = "",
    val hintsUsed: Int = 0,
    val hintTargetHotspotId: String? = null,
    val debugHotspots: Boolean = false,
    val lastSoundEvent: SoundEvent? = null,
    val activeOverlay: ActiveOverlay = ActiveOverlay.None,
    val mudroomState: MudroomState = MudroomState(),
    val smartHouseState: SmartHousePuzzleState = SmartHousePuzzleState(),
    val ovenDialState: OvenDialPuzzleState = OvenDialPuzzleState(),
    val trainChimeState: TrainChimePuzzleState = TrainChimePuzzleState(),
    val gravyTrainMealState: GravyTrainMealState = GravyTrainMealState(),
    val bedrockCircuitState: BedrockCircuitPuzzleState = BedrockCircuitPuzzleState(),
    val resonantRingsState: ResonantRingsPuzzleState = ResonantRingsPuzzleState(),
    val worldMapState: WorldMapState = WorldMapState(),
    val kidsWingSubRoom: KidsWingSubRoom = KidsWingSubRoom.AURORA_LAB,
    val kidsWingAuroraOn: Boolean = true,
    val kidsWingBubblesActive: Boolean = false,
    val apothecarySalveMixed: Boolean = false,
    val mercantileCarouselSpun: Boolean = false,
    val mercantileSelectedAisle: GeneralGroceryAisle = GeneralGroceryAisle.CEREAL,
    val mercantileSpinNonce: Int = 0,
    val quarkEnergy: Int = 60,
    val dessertWorldClueUnlocked: Boolean = false,
    val whistleStopExpress: WhistleStopExpressState = WhistleStopExpressState(),
    val houseMiniGameBestScores: Map<HouseMiniGameType, Int> = emptyMap(),
    val unlockedPassportStamps: Set<PassportStampId> = emptySet(),
    val unlockedPassportBadges: Set<PassportBadgeId> = emptySet(),
    val passportUnlockBanner: String? = null,
    val hasSavedProgress: Boolean = false,
    val quarkEnergyPreviewOverride: Boolean? = null,
    val gateOpenPreviewOverride: Boolean? = null
) {
    val currentRoom: RoomDefinition
        get() = com.example.data.FaradayStoryData.roomFor(currentRoomId)

    val isShowingBuildingExterior: Boolean
        get() = viewingBuildingExterior && currentRoom.exteriorView != null

    val canExitToBuildingExterior: Boolean
        get() = (!isShowingBuildingExterior && currentRoom.exteriorView != null) ||
            currentRoomId in setOf(
                RoomId.PORCH,
                RoomId.MUDROOM,
                RoomId.SMART_HOUSE,
                RoomId.KIDS_WING,
                RoomId.MASTER_SUITE,
                RoomId.SECRET_LAB
            )

    val activeSceneTitle: String
        get() = when {
            isShowingBuildingExterior -> currentRoom.exteriorView!!.title
            gameMode == GameMode.STORY && currentRoomId == RoomId.SMART_HOUSE -> when (smartHouseState.activeView) {
                SmartHouseView.LIVING_HEARTH -> "Chapter 1 · The Living Room"
                SmartHouseView.KITCHEN_PANTRY -> "Chapter 1 · The Kitchen & Endless Pantry"
                SmartHouseView.GREAT_ROOM -> "Chapter 1 · The Dining Room"
                SmartHouseView.UPSTAIRS_HALLWAY -> "Chapter 1 · Upstairs Hallway"
            }
            else -> currentRoom.title
        }

    val activeSceneAspectRatio: Float
        get() = SceneGeometry.activeAspectRatio(
            roomId = currentRoomId,
            viewingBuildingExterior = isShowingBuildingExterior,
            smartHouseView = smartHouseState.activeView,
            kidsWingSubRoom = kidsWingSubRoom
        )

    val activeSceneHotspots: List<Hotspot>
        get() {
            if (isShowingBuildingExterior) return currentRoom.exteriorView!!.hotspots
            if (gameMode == GameMode.STORY) {
                val storySpots = com.example.data.ChapterOneData.storyModeHotspots(
                    roomId = currentRoomId,
                    smartHouseView = smartHouseState.activeView,
                    ch1 = chapterOneState
                )
                if (storySpots != null) return storySpots
            }
            return currentRoom.hotspots.filter { spot ->
                val matchesSmartView = currentRoomId != RoomId.SMART_HOUSE ||
                    spot.smartHouseView == null ||
                    spot.smartHouseView == smartHouseState.activeView
                val matchesKidsView = currentRoomId != RoomId.KIDS_WING ||
                    spot.kidsWingSubRoom == null ||
                    spot.kidsWingSubRoom == kidsWingSubRoom
                matchesSmartView && matchesKidsView
            }
        }

    val isCurrentRoomSolved: Boolean
        get() = !isShowingBuildingExterior && (currentRoom.puzzleType?.let { it in solvedPuzzles } ?: false)

    val isQuarkCharged: Boolean
        get() = quarkEnergyPreviewOverride
            ?: (fluffRescued || solvedPuzzles.isNotEmpty() || smartHouseState.fireplaceLit || kidsWingAuroraOn)

    val isCurrentGateOpen: Boolean
        get() = gateOpenPreviewOverride ?: when (currentRoomId) {
            RoomId.MUDROOM -> mudroomState.systemActivated
            RoomId.SMART_HOUSE -> PuzzleType.SMART_HOUSE_PANEL in solvedPuzzles
            RoomId.RISING_SPOON -> PuzzleType.OVEN_DIAL_LOCK in solvedPuzzles
            RoomId.GRAVY_TRAIN -> PuzzleType.TRAIN_CHIMES in solvedPuzzles
            RoomId.SECRET_LAB -> PuzzleType.BEDROCK_SWITCHBOARD in solvedPuzzles
            RoomId.MAIN_STREET -> PuzzleType.RESONANT_RINGS in solvedPuzzles
            else -> true
        }

    val fluffMood: String
        get() = when {
            !fluffRescued -> "Not Yet Met"
            solvedPuzzles.size >= 5 -> "Radiantly Purring"
            solvedPuzzles.size >= 3 -> "Warm & Cozy"
            ItemId.CRYSTALLIZED_HONEY in inventory -> "Sniffing Honey"
            else -> "Shivering in Pocket"
        }

    val nextRoomId: RoomId?
        get() = when (currentRoomId) {
            RoomId.EXTERIOR -> RoomId.PORCH
            RoomId.PORCH -> RoomId.MUDROOM
            RoomId.MUDROOM -> RoomId.SMART_HOUSE
            RoomId.SMART_HOUSE -> RoomId.RISING_SPOON
            RoomId.KIDS_WING -> RoomId.RISING_SPOON
            RoomId.MASTER_SUITE -> RoomId.RISING_SPOON
            RoomId.RISING_SPOON -> RoomId.GRAVY_TRAIN
            RoomId.GRAVY_TRAIN -> RoomId.SECRET_LAB
            RoomId.APOTHECARY -> RoomId.MAIN_STREET
            RoomId.CLOCKWORK_MERCANTILE -> RoomId.MAIN_STREET
            RoomId.LITTLE_SPROUTS_DEPOT -> RoomId.MAIN_STREET
            RoomId.FARADAY_ACADEMY -> RoomId.MAIN_STREET
            RoomId.SLEDDING_HILL -> RoomId.SMART_HOUSE
            RoomId.SECRET_LAB -> RoomId.MAIN_STREET
            RoomId.MAIN_STREET -> null
        }
}
