package com.example.data

import com.example.R
import com.example.model.ApothecaryActionType
import com.example.model.BuildingExteriorDefinition
import com.example.model.ChoiceId
import com.example.model.GravyTrainActionType
import com.example.model.Hotspot
import com.example.model.HotspotKind
import com.example.model.InventoryItem
import com.example.model.ItemIconType
import com.example.model.ItemId
import com.example.model.KidsWingActionType
import com.example.model.KidsWingSubRoom
import com.example.model.MercantileActionType
import com.example.model.MudroomActionType
import com.example.model.MudroomDropZone
import com.example.model.MudroomItemId
import com.example.model.PuzzleType
import com.example.model.RoomDefinition
import com.example.model.RoomId
import com.example.model.SmartHouseActionType
import com.example.model.SmartHouseView
import com.example.model.StoryChoiceEvent
import com.example.model.StoryChoiceOption

object FaradayStoryData {

    val items: Map<ItemId, InventoryItem> = mapOf(
        ItemId.SMART_HOUSE_MANUAL to InventoryItem(
            id = ItemId.SMART_HOUSE_MANUAL,
            name = "Tattered Lab Notebook",
            shortName = "House Manual",
            description = "Handed over by the nervous realtor like an unexploded firework! Crammed with erratic arrows, 'Never clean the...' scribbled out, and the safe reset sequence for the dining table.",
            clueText = "Benevolent Overlord Safe Reset:\n1. Mudroom Wash\n2. Instant Hearth\n3. Stealth TV\n4. Rotating Pantry\n(Never flip the unlabeled brass switch!)",
            iconType = ItemIconType.SCROLL
        ),
        ItemId.BRASS_OVERRIDE_KEY to InventoryItem(
            id = ItemId.BRASS_OVERRIDE_KEY,
            name = "Brass Override Key",
            shortName = "Brass Key",
            description = "A gleaming vintage brass key riding on the impossibly deep rotating pantry carousel! Unlocks the dining nook's hidden mechanical control panel.",
            iconType = ItemIconType.KEY
        ),
        ItemId.CRYSTALLIZED_HONEY to InventoryItem(
            id = ItemId.CRYSTALLIZED_HONEY,
            name = "Crystallized Honey",
            shortName = "Honey Jar",
            description = "Who puts honey in the fridge?! Still, a warm dab of sweet honey is just the thing to perk up a shivering pocket-sized puffball.",
            iconType = ItemIconType.HONEY
        ),
        ItemId.LAB_NOTEBOOK to InventoryItem(
            id = ItemId.LAB_NOTEBOOK,
            name = "Quantum Menu & Lab Note",
            shortName = "Oven Clue",
            description = "Tilly's chalkboard recipe note scribbled alongside Frank's brass-dial sketch for the opinionated steampunk oven.",
            clueText = "Oven Calibration Order:\n1. Snowflake (Snowbank Rescue)\n2. Candy Cane (Sparkling Lemonade)\n3. Cinnamon Swirl (Mini Pastries)\n4. Golden Star (Quantum Harmony)",
            iconType = ItemIconType.SCROLL
        ),
        ItemId.CONDUCTOR_KEY to InventoryItem(
            id = ItemId.CONDUCTOR_KEY,
            name = "Walt's Conductor Key",
            shortName = "Train Key",
            description = "A gleaming brass key tucked in the caboose of Walt Bellwether's painted steam locomotive. Unlocks the Gravy Train chime switchboard!",
            iconType = ItemIconType.KEY
        ),
        ItemId.TRAIN_SCHEDULE to InventoryItem(
            id = ItemId.TRAIN_SCHEDULE,
            name = "Sylvie's Route Schedule",
            shortName = "Route Clue",
            description = "A flour-dusted route card tucked by the Ireland castle diorama showing the exact 4-bell dispatch order so Walt's trains never collide!",
            clueText = "Gravy Train 4-Chime Sequence:\n1st: Tuscan Red\n2nd: Dessert Gold\n3rd: Irish Pine\n4th: Frost Blue",
            iconType = ItemIconType.MUSIC
        ),
        ItemId.COPPER_LEAD to InventoryItem(
            id = ItemId.COPPER_LEAD,
            name = "Copper Coupling Lead",
            shortName = "Copper Lead",
            description = "A gleaming hand-wound copper lab lead (with a suspiciously helpful hint of chocolate pudding luck!) for Finn's secret basement bedrock panel.",
            iconType = ItemIconType.COIL
        ),
        ItemId.RIDGE_CRYSTAL to InventoryItem(
            id = ItemId.RIDGE_CRYSTAL,
            name = "Battery Bedrock Crystal",
            shortName = "Glow Stone",
            description = "A pale translucent crystal from the glowing subterranean vein beneath the Sterling house—just like Tom's ridge rock that lights up whenever Fluff hops near!",
            iconType = ItemIconType.STAR_PRISM
        ),
        ItemId.MINERAL_CHARM to InventoryItem(
            id = ItemId.MINERAL_CHARM,
            name = "Tom's Two-Rock Charm",
            shortName = "Salve Charm",
            description = "A festive crimson-ribboned charm from Tom's Apothecary & Mabel's General Store, blending Faraday Falls' two-rock herbal wonder with holiday cheer.",
            iconType = ItemIconType.RIBBON
        )
    )

    val choices: Map<ChoiceId, StoryChoiceEvent> = mapOf(
        ChoiceId.SMART_HOUSE_SCIENCE to StoryChoiceEvent(
            id = ChoiceId.SMART_HOUSE_SCIENCE,
            speakerName = "Zoey & Finn",
            speakerRole = "NASA-Grade House Testers",
            prompt = "Zoey bounces twice on the plush sectional, deploys the Stealth TV from the ceiling, and grins up at you like a seasoned flight director. \"Don't worry, Mom! I'll just test every single switch and button. Can I keep investigating? For science?\"",
            options = listOf(
                StoryChoiceOption(
                    optionId = "for_science",
                    label = "\"For science!\" (Explore Boldly)",
                    subtitle = "Cheer on Zoey and Finn's fearless curiosity—just watch out for rogue switches!",
                    reactionText = "\"YES!\" Zoey cheers while Finn grins like a kid in a candy factory. \"Check the endless rotating pantry on the right for a brass key so we can get our dinner back from the table!\"",
                    cheerTag = "For Science!",
                    finaleSnippet = "Zoey and Finn laughed about conquering The Benevolent Overlord on day one 'for science!'"
                ),
                StoryChoiceOption(
                    optionId = "lab_protocol",
                    label = "\"Check the Lab Notebook First!\"",
                    subtitle = "Run a careful, peer-reviewed household experiment with Finn",
                    reactionText = "Finn salutes with the tattered lab notebook while Ayla claps happily! \"Smart call, Dr. Sterling—let's check the rotating pantry on the right for the key to unlock the dining table!\"",
                    cheerTag = "Lab Protocol",
                    finaleSnippet = "Lyra's careful lab notebook notes finally tamed every quirky button inside The Benevolent Overlord"
                )
            )
        ),
        ChoiceId.KIDS_WING_EXPLORE to StoryChoiceEvent(
            id = ChoiceId.KIDS_WING_EXPLORE,
            speakerName = "Zoey Sterling",
            speakerRole = "Chief Lab Officer of Upstairs Wing",
            prompt = "Zoey bounces on the rope-suspended ceiling bed beneath shimmering emerald Aurora lights, grinning beneath her pristine forehead bandage. \"Mom! Real borosilicate flasks AND a twenty-five-foot secret crawl tunnel! What should we test first?\"",
            options = listOf(
                StoryChoiceOption(
                    optionId = "crawl_tunnel",
                    label = "Crawl the Secret Tunnel to Ayla's Stars",
                    subtitle = "Commute on hands and knees to Ayla's starry planetarium ('Tars!')",
                    reactionText = "Halfway through the softly lit tunnel, your palm brushes a shimmering wisp of snowy white fluff—and moments later Ayla points straight up at Orion and whispers, 'Tars...'",
                    cheerTag = "Starlight Explorer",
                    finaleSnippet = "Zoey and Ayla giggled in their starry observatory and rope-suspended Aurora lair"
                ),
                StoryChoiceOption(
                    optionId = "bubble_bathroom",
                    label = "Test Page 22: The Bubble Bathroom!",
                    subtitle = "Flip Finn's kid-safe brass toggle for dry-touch vanilla rainbow bubbles",
                    reactionText = "BLOOP-BLOOP! Iridescent dry-touch bubbles cascade floor-to-ceiling while Zoey catches a grapefruit-sized rainbow bubble on her fingertip. 'Can we take a bath every morning?!'",
                    cheerTag = "Bubble Nobel Prize",
                    finaleSnippet = "rainbow dry-touch soap bubbles drifted cheerfully out of the girls' famous bubble bathroom"
                )
            )
        ),
        ChoiceId.RISING_SPOON_BAKE to StoryChoiceEvent(
            id = ChoiceId.RISING_SPOON_BAKE,
            speakerName = "Tilly",
            speakerRole = "Owner of The Rising Spoon",
            prompt = "\"Oh, look at those sparkling sapphire eyes peeking out of your coat pocket! My opinionated oven has been acting moody with the town's power flickering. What shall we let him bake for Fluff and the girls?\"",
            options = listOf(
                StoryChoiceOption(
                    optionId = "cinnamon_pastries",
                    label = "Cinnamon-Cherry Mini Pastries",
                    subtitle = "Hockey-puck-sized golden swirls that make Fluff purr",
                    reactionText = "\"Head Chef Fluff approves! The steampunk oven's brass dial practically beamed—check my giant Quantum Chalkboard Menu behind the counter to calibrate its 4 dials!\"",
                    cheerTag = "Cozy Purr",
                    finaleSnippet = "Tilly passed out warm trays of Fluff's favorite cinnamon-cherry mini pastries while her opinionated oven hummed with pride"
                ),
                StoryChoiceOption(
                    optionId = "quantum_pizzas",
                    label = "Oven-Vetoed Pepperoni & Cheese Pizzas",
                    subtitle = "Piping-hot kid-approved slices with sparkling lemonade",
                    reactionText = "\"Ha! Never argue with a sentient brick-and-steel oven when Zoey and Ayla are hungry! Peek at the giant Quantum Chalkboard Menu behind the counter to calibrate the brass dials!\"",
                    cheerTag = "Oven Approved",
                    finaleSnippet = "Tilly's opinionated oven triumphantly served bubbling holiday pizzas and sparkling lemonade that had Zoey and Ayla cheering"
                )
            )
        ),
        ChoiceId.GRAVY_TRAIN_TEST to StoryChoiceEvent(
            id = ChoiceId.GRAVY_TRAIN_TEST,
            speakerName = "Walt & Sylvie Bellwether",
            speakerRole = "Conductors of The Gravy Train",
            prompt = "\"Welcome back aboard, eccentric misfits!\" Sylvie laughs softly, eyeing your wiggling coat pocket while Walt polishes a brass locomotive. \"How should we test whether happy Fluff really steadies our kitchen and tracks?\"",
            options = listOf(
                StoryChoiceOption(
                    optionId = "purr_lasagna",
                    label = "Sylvie's Purr-Baked Lasagna Test",
                    subtitle = "Let Sylvie rub Fluff's belly right beside the French kitchen ovens",
                    reactionText = "\"Mon dieu—he purred and the lasagna baked to perfection three minutes early! Grab Walt's brass key by the train shelves and Sylvie's schedule by the figurines!\"",
                    cheerTag = "Purr-Baked Magic",
                    finaleSnippet = "Sylvie unveiled a bubbling feast of purr-baked holiday lasagna while Walt's global locomotives chimed in flawless harmony"
                ),
                StoryChoiceOption(
                    optionId = "dessert_world",
                    label = "Dessert World Chocolate Mountain Lap",
                    subtitle = "Let Zoey, Ayla, and Fluff sample melted vanilla cream & churros",
                    reactionText = "\"Look at Fluff licking vanilla cream off Ayla's spoon—the candy-lit carnival track just brightened right up! Check the train shelves for Walt's brass key!\"",
                    cheerTag = "Dessert Express",
                    finaleSnippet = "the Bellwether Express looped merrily through Dessert World with cinnamon churros, vanilla cream, and a dazzling chocolate fountain"
                )
            )
        ),
        ChoiceId.APOTHECARY_REMEDY to StoryChoiceEvent(
            id = ChoiceId.APOTHECARY_REMEDY,
            speakerName = "Tom",
            speakerRole = "Herbalist, Chemist & Rock Collector",
            prompt = "Tom sets down his stoneware jar of cooling two-rock salve as Fluff's snowy head pops straight out of your coat pocket, sapphire eyes gleaming at the greenhouse herbs and illuminated rock cellar. \"Well, hello there, little one! What brings a biologist and a sparkling puffball to my apothecary?\"",
            options = listOf(
                StoryChoiceOption(
                    optionId = "biologist_notes",
                    label = "Share Lyra's Biologist Field Notes",
                    subtitle = "Discuss thermoregulation, honey metabolism, and mineral resonance",
                    reactionText = "Tom chuckles warmly, his eyes crinkling. 'No need to apologize for lecturing in Faraday Falls—half the town talks like that before breakfast! Step into my rock cellar on the left!'",
                    cheerTag = "Field Biologist",
                    finaleSnippet = "Lyra and Tom swapped chemistry stories beside his greenhouse apothecary and thousand-specimen mineral cellar"
                ),
                StoryChoiceOption(
                    optionId = "fly_me_moon",
                    label = "Ask About His Two-Rock Salve Discovery",
                    subtitle = "Hear the hilarious rubber-mallet & 'Fly Me to the Moon' story!",
                    reactionText = "Tom lets out a booming laugh that rattles his amber vials! 'Three weeks of humming Fly Me to the Moon with lucky socks before I realized it was rock dust from two minerals! Come see the glowing ridge stone downstairs!'",
                    cheerTag = "Two-Rock Chemist",
                    finaleSnippet = "Tom laughed about lucky socks and 'Fly Me to the Moon' while mixing jars of his legendary two-rock mineral salve"
                )
            )
        ),
        ChoiceId.THINK_TANK_SECRET to StoryChoiceEvent(
            id = ChoiceId.THINK_TANK_SECRET,
            speakerName = "Finn Sterling",
            speakerRole = "Think Tank Physicist & Dad",
            prompt = "\"Whoa—Fluff isn't a battery, he's resonating with the Battery Bedrock itself!\" Finn grins behind his glasses, still half-amazed by the hidden basement lab. \"What's our official scientific plan for tomorrow at the Think Tank?\"",
            options = listOf(
                StoryChoiceOption(
                    optionId = "misfits_secret",
                    label = "Keep Fluff Safe with the Eccentric Misfits",
                    subtitle = "Go at Fluff's pace with Tilly, Sylvie, and Tom—no multimeters allowed!",
                    reactionText = "\"You're right, Dr. Sterling—living systems don't come with an on/off switch! Let's connect the Copper Lead to the switchboard and steady the house's Christmas lights first!\"",
                    cheerTag = "Gentle Biology",
                    finaleSnippet = "Lyra, Finn, Tilly, Sylvie, and Tom raised their mugs to their secret 'Eccentric Misfits' pact—protecting Fluff at his own gentle pace"
                ),
                StoryChoiceOption(
                    optionId = "pudding_physics",
                    label = "Quiet Resonance Notes + Chocolate Pudding!",
                    subtitle = "Share calm coupling insights (and a snack pack!) without exposing Fluff",
                    reactionText = "\"Ha! Wait till the engineers see chocolate pudding logged right beside calm resonance! Pop the Copper Lead onto the brass panel and let's light all six bulbs!\"",
                    cheerTag = "Pudding Physics",
                    finaleSnippet = "Finn grinned over his Think Tank badge as calm resonance—and a legendary cup of chocolate pudding—kept the entire valley's lights humming"
                )
            )
        ),
        ChoiceId.MAIN_STREET_TOAST to StoryChoiceEvent(
            id = ChoiceId.MAIN_STREET_TOAST,
            speakerName = "Mabel, Jasper & Tom",
            speakerRole = "Faraday Falls Neighbors",
            prompt = "\"Look at Zoey chatting with Rose and Lily about board game night, and Ayla clapping at the stars!\" Mabel smiles warmly while Tom chuckles beside the glowing tree. \"Lyra, give us your official Faraday Falls holiday toast!\"",
            options = listOf(
                StoryChoiceOption(
                    optionId = "science_magic",
                    label = "\"To Science Waiting to Be Explained!\"",
                    subtitle = "Celebrating lateral thinkers, bubble bathrooms, and glowing fluffballs",
                    reactionText = "\"Hear, hear!\" Tom beams while Jasper tips his coffee mug. \"Now place your Glow Stone and Two-Rock Charm on the Grand Tree to align the starlight rings!\"",
                    cheerTag = "Curious Hearts",
                    finaleSnippet = "everyone lifted steaming cocoa mugs to Lyra's bright toast: \"To Science Waiting to Be Explained!\""
                ),
                StoryChoiceOption(
                    optionId = "eccentric_misfits",
                    label = "\"To Eccentric Misfits & Found Family!\"",
                    subtitle = "Celebrating Tilly's window booth, Miss Winnie's hugs, and home at last",
                    reactionText = "\"Welcome home, Sterlings!\" Mabel cheers as Ayla giggles \"Tars!\" Now place the Glow Stone and Two-Rock Charm on the Grand Tree to crown Faraday Falls!\"",
                    cheerTag = "Found Family",
                    finaleSnippet = "the whole snow-dusted square echoed Lyra's heartwarming toast: \"To Eccentric Misfits & Found Family!\""
                )
            )
        )
    )

    val rooms: List<RoomDefinition> = listOf(
        RoomDefinition(
            id = RoomId.EXTERIOR,
            number = 1,
            title = "Sterling Smart House",
            subtitle = "Heated Driveway & Twin-Turret Arrival",
            imageRes = R.drawable.img_scene_01_house_exterior,
            imageAspectRatio = 1448f / 1086f,
            introStory = "Your car rolls onto the steaming heated driveway! Light-blue siding, twin turrets, and a snowy waterfall backdrop welcome the Sterlings to Faraday Falls. Step onto the glowing front porch!",
            exitLabel = "Step onto the Front Porch",
            puzzleType = null,
            hotspots = listOf(
                Hotspot(
                    id = "exterior_front_porch",
                    label = "Front Porch & Door",
                    normX = 0.445f,
                    normY = 0.635f,
                    normWidth = 0.20f,
                    normHeight = 0.25f,
                    kind = HotspotKind.SceneTransition(
                        targetRoomId = RoomId.PORCH,
                        transitionHint = "Approach the twinkling front porch!"
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.PORCH,
            number = 2,
            title = "Front Porch",
            subtitle = "Open Doorway to The Benevolent Overlord",
            imageRes = R.drawable.img_scene_02_porch_open_door,
            imageAspectRatio = 1672f / 941f,
            introStory = "Warm string lights glow overhead and the stained-glass front door stands invitingly open into the mudless mudroom. Step inside to unpack your winter gear!",
            exitLabel = "Enter the Mudroom",
            puzzleType = null,
            hotspots = listOf(
                Hotspot(
                    id = "porch_open_doorway",
                    label = "Open Doorway Inside",
                    normX = 0.53f,
                    normY = 0.50f,
                    normWidth = 0.23f,
                    normHeight = 0.68f,
                    kind = HotspotKind.SceneTransition(
                        targetRoomId = RoomId.MUDROOM,
                        transitionHint = "Step through the open doorway into the mudroom!"
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.MUDROOM,
            number = 3,
            title = "The Mudless Mudroom",
            subtitle = "Find & Drag Winter Gear Into Place!",
            imageRes = R.drawable.img_scene_04_mudroom_clean,
            imageAspectRatio = 1536f / 1024f,
            introStory = "Search the glowing smart mudroom for 6 scattered winter items, then drag each one from your tray onto the Coat Hooks, upper Cubby Baskets, or Tiled Floor Sensor BEFORE pressing the wall Smart Panel!",
            exitLabel = "Enter Double-Height Living Room",
            puzzleType = PuzzleType.MUDROOM_SYSTEM,
            hotspots = listOf(
                // 3 Organizing Drop Zones (accept drag-and-drop or tap-to-place!)
                Hotspot(
                    id = "mudroom_zone_cubbies",
                    label = "MITTENS / HATS / SCARVES Cubbies",
                    normX = 0.50f,
                    normY = 0.23f,
                    normWidth = 0.44f,
                    normHeight = 0.14f,
                    kind = HotspotKind.MudroomDropTarget(MudroomDropZone.CUBBY_BASKETS)
                ),
                Hotspot(
                    id = "mudroom_zone_hooks",
                    label = "Brass Coat Hooks",
                    normX = 0.50f,
                    normY = 0.45f,
                    normWidth = 0.44f,
                    normHeight = 0.22f,
                    kind = HotspotKind.MudroomDropTarget(MudroomDropZone.COAT_HOOKS)
                ),
                Hotspot(
                    id = "mudroom_zone_floor",
                    label = "Tiled Floor Sensor Zone",
                    normX = 0.51f,
                    normY = 0.89f,
                    normWidth = 0.42f,
                    normHeight = 0.18f,
                    kind = HotspotKind.MudroomDropTarget(MudroomDropZone.FLOOR_TILES)
                ),
                // 6 Scattered Searchable Winter Items (disappear from scene once collected!)
                Hotspot(
                    id = "mudroom_item_fallen_parka",
                    label = "Fallen Parka",
                    normX = MudroomItemId.FALLEN_PARKA.normX,
                    normY = MudroomItemId.FALLEN_PARKA.normY,
                    normWidth = 0.11f,
                    normHeight = 0.14f,
                    kind = HotspotKind.MudroomPickup(MudroomItemId.FALLEN_PARKA)
                ),
                Hotspot(
                    id = "mudroom_item_puffer_coat",
                    label = "Striped Puffer",
                    normX = MudroomItemId.PUFFER_COAT.normX,
                    normY = MudroomItemId.PUFFER_COAT.normY,
                    normWidth = 0.10f,
                    normHeight = 0.13f,
                    kind = HotspotKind.MudroomPickup(MudroomItemId.PUFFER_COAT)
                ),
                Hotspot(
                    id = "mudroom_item_knit_mittens",
                    label = "Knit Mittens",
                    normX = MudroomItemId.KNIT_MITTENS.normX,
                    normY = MudroomItemId.KNIT_MITTENS.normY,
                    normWidth = 0.10f,
                    normHeight = 0.11f,
                    kind = HotspotKind.MudroomPickup(MudroomItemId.KNIT_MITTENS)
                ),
                Hotspot(
                    id = "mudroom_item_plaid_scarf",
                    label = "Beanie & Scarf",
                    normX = MudroomItemId.PLAID_SCARF.normX,
                    normY = MudroomItemId.PLAID_SCARF.normY,
                    normWidth = 0.11f,
                    normHeight = 0.11f,
                    kind = HotspotKind.MudroomPickup(MudroomItemId.PLAID_SCARF)
                ),
                Hotspot(
                    id = "mudroom_item_snow_boots",
                    label = "Snow Boots",
                    normX = MudroomItemId.SNOW_BOOTS.normX,
                    normY = MudroomItemId.SNOW_BOOTS.normY,
                    normWidth = 0.11f,
                    normHeight = 0.12f,
                    kind = HotspotKind.MudroomPickup(MudroomItemId.SNOW_BOOTS)
                ),
                Hotspot(
                    id = "mudroom_item_wet_sneakers",
                    label = "Muddy Sneakers",
                    normX = MudroomItemId.WET_SNEAKERS.normX,
                    normY = MudroomItemId.WET_SNEAKERS.normY,
                    normWidth = 0.11f,
                    normHeight = 0.12f,
                    kind = HotspotKind.MudroomPickup(MudroomItemId.WET_SNEAKERS)
                ),
                // System Start Button & Hallway Doorway
                Hotspot(
                    id = "mudroom_system_button",
                    label = "HOUSE LIGHTS / SYSTEM START",
                    normX = 0.10f,
                    normY = 0.44f,
                    normWidth = 0.12f,
                    normHeight = 0.20f,
                    kind = HotspotKind.MudroomAction(MudroomActionType.ACTIVATE_SYSTEM_BUTTON)
                ),
                Hotspot(
                    id = "mudroom_interior_door",
                    label = "Door to Living Room",
                    normX = 0.93f,
                    normY = 0.55f,
                    normWidth = 0.14f,
                    normHeight = 0.72f,
                    kind = HotspotKind.MudroomAction(MudroomActionType.ENTER_LIVING_ROOM)
                )
            )
        ),
        RoomDefinition(
            id = RoomId.SMART_HOUSE,
            number = 4,
            title = "Sterling Smart House",
            subtitle = "Great Room, Kitchen Pantry & Stone Fireplace",
            imageRes = R.drawable.img_room_smart_house_great_room,
            imageAspectRatio = 1672f / 941f,
            introStory = "The main house lights blaze on across the spotless timber-and-glass Sterling Smart House! Switch between the Great Room, Kitchen & Pantry, and Fireplace Lounge—push the Fireplace Button, open the pantry for the Brass Override Key, and calm The Benevolent Overlord!",
            exitLabel = "Drive to The Rising Spoon",
            puzzleType = PuzzleType.SMART_HOUSE_PANEL,
            hotspots = listOf(
                // === GREAT_ROOM (Dining & Great Room) ===
                Hotspot(
                    id = "house_mudroom_panel",
                    label = "Kitchen Island Smart Panel",
                    normX = 0.21f,
                    normY = 0.78f,
                    normWidth = 0.14f,
                    normHeight = 0.20f,
                    smartHouseView = SmartHouseView.GREAT_ROOM,
                    kind = HotspotKind.FindItem(
                        itemId = ItemId.SMART_HOUSE_MANUAL,
                        discoveryTitle = "Found: Tattered Lab Notebook!",
                        discoveryStory = "Tucked right beside the glowing blue droplet smart-home panel on the timber kitchen island sits the nervous realtor's Tattered Lab Notebook with the safe Smart-House reset order!",
                        afterFoundMessage = "The kitchen island panel glows steady—tap the House Manual in your tray anytime to review the 4-step reset sequence!"
                    )
                ),
                Hotspot(
                    id = "house_dining_table",
                    label = "The Table That Ate Dinner",
                    normX = 0.55f,
                    normY = 0.66f,
                    normWidth = 0.22f,
                    normHeight = 0.22f,
                    smartHouseView = SmartHouseView.GREAT_ROOM,
                    kind = HotspotKind.UseItemOrPuzzle(
                        requiredItems = listOf(ItemId.BRASS_OVERRIDE_KEY),
                        missingItemPrompt = "Whir-CLICK! The wooden bay-window dining table just swallowed the plates and silverware straight down into its glowing pedestal! Open the tall wooden pantry door in the Kitchen & Pantry view to search for the Brass Override Key.",
                        onItemPlacedMessage = "Click! The Brass Override Key opens the hidden Smart-House Control Panel! Activate the 4 safe controls in the Tattered Lab Notebook's order—and steer clear of the unlabeled brass lever!",
                        puzzleType = PuzzleType.SMART_HOUSE_PANEL,
                        solvedMessage = "WHIRRR-DING! The tabletop glides open to return the dishes, the house lights steady, and everyone's stomach rumbles—Dr. Arthur recommended Tilly's Rising Spoon three blocks down Main Street!"
                    )
                ),
                Hotspot(
                    id = "house_sectional_couch",
                    label = "Plush Leather Sectional",
                    normX = 0.87f,
                    normY = 0.76f,
                    normWidth = 0.22f,
                    normHeight = 0.30f,
                    smartHouseView = SmartHouseView.GREAT_ROOM,
                    kind = HotspotKind.StoryCharacter(
                        choiceId = ChoiceId.SMART_HOUSE_SCIENCE,
                        afterChoiceMessage = "Zoey grins from the plush leather sectional while Ayla beams at the snowy mountain pines towering outside the bay windows!"
                    )
                ),
                // === KITCHEN_PANTRY (Kitchen & Pantry) ===
                Hotspot(
                    id = "house_rotating_pantry",
                    label = "Tall Pantry Door & Kitchen",
                    normX = 0.17f,
                    normY = 0.56f,
                    normWidth = 0.14f,
                    normHeight = 0.44f,
                    smartHouseView = SmartHouseView.KITCHEN_PANTRY,
                    kind = HotspotKind.SmartHouseAction(SmartHouseActionType.INTERACT_PANTRY)
                ),
                Hotspot(
                    id = "house_kitchen_island_panel",
                    label = "Island Smart Droplet Panel",
                    normX = 0.395f,
                    normY = 0.79f,
                    normWidth = 0.10f,
                    normHeight = 0.14f,
                    smartHouseView = SmartHouseView.KITCHEN_PANTRY,
                    kind = HotspotKind.FindItem(
                        itemId = ItemId.SMART_HOUSE_MANUAL,
                        discoveryTitle = "Found: Tattered Lab Notebook!",
                        discoveryStory = "Tucked beside the glowing blue droplet panel on the kitchen island sits the realtor's Tattered Lab Notebook with the safe Smart-House reset order!",
                        afterFoundMessage = "The kitchen island panel glows steady—check the House Manual in your tray anytime!"
                    )
                ),
                Hotspot(
                    id = "house_kitchen_window_sink",
                    label = "Kitchen Window & Faucet",
                    normX = 0.735f,
                    normY = 0.56f,
                    normWidth = 0.14f,
                    normHeight = 0.22f,
                    smartHouseView = SmartHouseView.KITCHEN_PANTRY,
                    kind = HotspotKind.InspectLore(
                        title = "Refreshingly Ordinary Faucet",
                        story = "Through the multipaned kitchen window, snow blankets the pine trees—and twisting the brass faucet yields plain, clear mountain water with zero surprises!"
                    )
                ),
                // === LIVING_HEARTH (Living Room & Loft) ===
                Hotspot(
                    id = "house_fireplace_button",
                    label = "Fireplace Push-Button",
                    normX = 0.382f,
                    normY = 0.585f,
                    normWidth = 0.09f,
                    normHeight = 0.14f,
                    smartHouseView = SmartHouseView.LIVING_HEARTH,
                    kind = HotspotKind.SmartHouseAction(SmartHouseActionType.PUSH_FIREPLACE_BUTTON)
                ),
                Hotspot(
                    id = "house_stone_fireplace",
                    label = "Instant Stone Hearth",
                    normX = 0.58f,
                    normY = 0.63f,
                    normWidth = 0.18f,
                    normHeight = 0.20f,
                    smartHouseView = SmartHouseView.LIVING_HEARTH,
                    kind = HotspotKind.SmartHouseAction(SmartHouseActionType.INSPECT_FIREPLACE)
                ),
                Hotspot(
                    id = "house_unlabeled_switch",
                    label = "Upstairs Loft Brass Switch",
                    normX = 0.585f,
                    normY = 0.33f,
                    normWidth = 0.16f,
                    normHeight = 0.14f,
                    smartHouseView = SmartHouseView.LIVING_HEARTH,
                    kind = HotspotKind.InspectLore(
                        title = "Rogue Ceiling Ladder!",
                        story = "CLATTER! A heavy vintage wooden ladder drops straight out of the upstairs ceiling hatch! 'The house hit me!' Zoey squeaks—thank goodness Dr. Arthur's clinic is just fifteen minutes away. The Benevolent Overlord is officially on timeout!"
                    )
                ),
                Hotspot(
                    id = "house_living_couch",
                    label = "Living Room Sectional",
                    normX = 0.25f,
                    normY = 0.80f,
                    normWidth = 0.34f,
                    normHeight = 0.18f,
                    smartHouseView = SmartHouseView.LIVING_HEARTH,
                    kind = HotspotKind.StoryCharacter(
                        choiceId = ChoiceId.SMART_HOUSE_SCIENCE,
                        afterChoiceMessage = "Zoey grins from the plush leather sectional beside the roaring river-stone hearth!"
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.KIDS_WING,
            number = 5,
            title = "Upstairs Kids' Wing",
            subtitle = "Aurora Lab, Starry Nest & Ocean Bubble Bath",
            imageRes = R.drawable.img_room_kids_ayla_aurora,
            imageAspectRatio = 1670f / 942f,
            introStory = "Welcome to Chapters 3 & 4! Shimmering Aurora Borealis ribbons dance across the dome ceiling above glowing marine biology tanks, an arched 25-foot secret crawl tunnel connects directly to the Starry Nest bedroom, and a bioluminescent ocean bathroom glows between the two rooms!",
            exitLabel = "Visit The Rising Spoon",
            puzzleType = null,
            hotspots = listOf(
                // === AURORA_LAB ===
                Hotspot(
                    id = "kids_aurora_bed",
                    label = "Bioluminescent Bed & Aurora Ceiling",
                    normX = 0.20f,
                    normY = 0.64f,
                    normWidth = 0.30f,
                    normHeight = 0.36f,
                    kidsWingSubRoom = KidsWingSubRoom.AURORA_LAB,
                    kind = HotspotKind.KidsWingAction(KidsWingActionType.TOGGLE_AURORA_BED)
                ),
                Hotspot(
                    id = "kids_lab_bench",
                    label = "Marine Science Bench & Flasks",
                    normX = 0.72f,
                    normY = 0.56f,
                    normWidth = 0.26f,
                    normHeight = 0.28f,
                    kidsWingSubRoom = KidsWingSubRoom.AURORA_LAB,
                    kind = HotspotKind.StoryCharacter(
                        choiceId = ChoiceId.KIDS_WING_EXPLORE,
                        afterChoiceMessage = "Zoey beams beside her glowing Erlenmeyer flasks, dual marine-science monitors, and chalkboard whale sketches!"
                    )
                ),
                Hotspot(
                    id = "kids_secret_tunnel",
                    label = "25-Foot Secret Crawl Tunnel",
                    normX = 0.935f,
                    normY = 0.71f,
                    normWidth = 0.13f,
                    normHeight = 0.36f,
                    kidsWingSubRoom = KidsWingSubRoom.AURORA_LAB,
                    kind = HotspotKind.KidsWingAction(KidsWingActionType.CRAWL_SECRET_TUNNEL)
                ),
                Hotspot(
                    id = "kids_aurora_window_seat",
                    label = "Snowy Dormer Window Seat",
                    normX = 0.495f,
                    normY = 0.52f,
                    normWidth = 0.16f,
                    normHeight = 0.32f,
                    kidsWingSubRoom = KidsWingSubRoom.AURORA_LAB,
                    kind = HotspotKind.KidsWingAction(KidsWingActionType.TRIGGER_BUBBLE_BATHROOM)
                ),
                // === STARRY_NEST ===
                Hotspot(
                    id = "kids_starry_tunnel",
                    label = "Secret Tunnel to Aurora Lab",
                    normX = 0.075f,
                    normY = 0.71f,
                    normWidth = 0.14f,
                    normHeight = 0.36f,
                    kidsWingSubRoom = KidsWingSubRoom.STARRY_NEST,
                    kind = HotspotKind.KidsWingAction(KidsWingActionType.CRAWL_SECRET_TUNNEL)
                ),
                Hotspot(
                    id = "kids_starry_dome",
                    label = "Constellation Planetarium Dome",
                    normX = 0.48f,
                    normY = 0.18f,
                    normWidth = 0.62f,
                    normHeight = 0.24f,
                    kidsWingSubRoom = KidsWingSubRoom.STARRY_NEST,
                    kind = HotspotKind.InspectLore(
                        title = "Ayla's Starry Constellation Dome",
                        story = "Twinkling fiber-optic constellations trace Orion, Cassiopeia, and the Milky Way across the curved ceiling—Ayla points straight up and beams, 'Tars!'"
                    )
                ),
                Hotspot(
                    id = "kids_starry_nest_bed",
                    label = "Cozy Round Starry Nest Bed",
                    normX = 0.49f,
                    normY = 0.78f,
                    normWidth = 0.40f,
                    normHeight = 0.28f,
                    kidsWingSubRoom = KidsWingSubRoom.STARRY_NEST,
                    kind = HotspotKind.StoryCharacter(
                        choiceId = ChoiceId.KIDS_WING_EXPLORE,
                        afterChoiceMessage = "Ayla curls up with her plush bunny and golden star pillow in the cloud-soft nest!"
                    )
                ),
                // === OCEAN_BATHROOM ===
                Hotspot(
                    id = "kids_bubble_bathroom",
                    label = "Coral Bubble Tub & Shower",
                    normX = 0.435f,
                    normY = 0.56f,
                    normWidth = 0.27f,
                    normHeight = 0.44f,
                    kidsWingSubRoom = KidsWingSubRoom.OCEAN_BATHROOM,
                    kind = HotspotKind.KidsWingAction(KidsWingActionType.TRIGGER_BUBBLE_BATHROOM)
                ),
                Hotspot(
                    id = "kids_bath_panel",
                    label = "Smart Bubble Control Panel",
                    normX = 0.735f,
                    normY = 0.50f,
                    normWidth = 0.08f,
                    normHeight = 0.13f,
                    kidsWingSubRoom = KidsWingSubRoom.OCEAN_BATHROOM,
                    kind = HotspotKind.KidsWingAction(KidsWingActionType.TRIGGER_BUBBLE_BATHROOM)
                ),
                Hotspot(
                    id = "kids_bath_to_aurora",
                    label = "Archway to Aurora Lab",
                    normX = 0.05f,
                    normY = 0.56f,
                    normWidth = 0.10f,
                    normHeight = 0.56f,
                    kidsWingSubRoom = KidsWingSubRoom.OCEAN_BATHROOM,
                    kind = HotspotKind.KidsWingAction(KidsWingActionType.TOGGLE_AURORA_BED)
                ),
                Hotspot(
                    id = "kids_bath_to_stars",
                    label = "Archway to Starry Nest",
                    normX = 0.95f,
                    normY = 0.56f,
                    normWidth = 0.10f,
                    normHeight = 0.56f,
                    kidsWingSubRoom = KidsWingSubRoom.OCEAN_BATHROOM,
                    kind = HotspotKind.KidsWingAction(KidsWingActionType.CRAWL_SECRET_TUNNEL)
                )
            )
        ),
        RoomDefinition(
            id = RoomId.MASTER_SUITE,
            number = 6,
            title = "Lyra & Finn's Master Suite",
            subtitle = "Living-Branch Canopy, Hearth & Copper Tub",
            imageRes = R.drawable.img_room_master_suite,
            imageAspectRatio = 1671f / 941f,
            introStory = "Step into the serene timber sanctuary upstairs! Carved living tree branches arch over a cozy forest-green canopy bed, red cardinals perch outside the grand arched sunset lake window, a stone hearth crackles beside a glowing amethyst geode, and a gleaming copper soaking tub beckons through the archway.",
            exitLabel = "Visit The Rising Spoon",
            puzzleType = null,
            hotspots = listOf(
                Hotspot(
                    id = "master_canopy_bed",
                    label = "Carved Forest-Canopy Bed",
                    normX = 0.21f,
                    normY = 0.62f,
                    normWidth = 0.32f,
                    normHeight = 0.46f,
                    kind = HotspotKind.InspectLore(
                        title = "Living-Branch Canopy Bed",
                        story = "Twisted timber pillars carved like climbing mountain pines hold draped linen curtains and warm lanterns above a deep emerald quilt—a peaceful retreat after wrangling the Benevolent Overlord downstairs."
                    )
                ),
                Hotspot(
                    id = "master_sunset_window",
                    label = "Grand Arched Sunset Window",
                    normX = 0.49f,
                    normY = 0.38f,
                    normWidth = 0.28f,
                    normHeight = 0.46f,
                    kind = HotspotKind.InspectLore(
                        title = "Faraday Valley Sunset & Cardinals",
                        story = "Through towering cathedral panes framed in carved oak branches, scarlet cardinals watch the alpine lake glow gold and violet beneath snow-crowned peaks."
                    )
                ),
                Hotspot(
                    id = "master_stone_fireplace",
                    label = "Stone Hearth & Amethyst Crystal",
                    normX = 0.74f,
                    normY = 0.56f,
                    normWidth = 0.18f,
                    normHeight = 0.38f,
                    kind = HotspotKind.InspectLore(
                        title = "Resonant Amethyst Hearthstone",
                        story = "A cluster of luminous lavender amethyst sits right beside the crackling river-stone fireplace—and whenever Fluff purrs nearby, the crystal shimmers softly in harmony!"
                    )
                ),
                Hotspot(
                    id = "master_copper_tub",
                    label = "Copper Soaking Tub Sanctuary",
                    normX = 0.89f,
                    normY = 0.60f,
                    normWidth = 0.14f,
                    normHeight = 0.38f,
                    kind = HotspotKind.InspectLore(
                        title = "Candlelit Copper Tub",
                        story = "Through the arched stone doorway waits a hammered copper soaking tub warmed by glowing pillar candles and overlooking the snowy pine ridge."
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.RISING_SPOON,
            number = 7,
            title = "The Rising Spoon",
            subtitle = "Quantum Chalkboard & Tilly's Steampunk Oven",
            imageRes = R.drawable.img_room_rising_spoon,
            imageAspectRatio = 1672f / 941f,
            introStory = "The brass door bell chimes over a wave of cinnamon, yeast, and butter! Warm brass lanterns, a curved glass pastry case, Tilly's Quantum Menu board, and her opinionated brick-and-brass steampunk oven greet you—and outside the arched snowy window on the left, something tiny is sparkling in the snowbank!",
            exitLabel = "Visit Whistle-Stop World Kitchen",
            puzzleType = PuzzleType.OVEN_DIAL_LOCK,
            hotspots = listOf(
                Hotspot(
                    id = "bakery_snowbank_window",
                    label = "Arched Snowy Main Street Window",
                    normX = 0.11f,
                    normY = 0.25f,
                    normWidth = 0.20f,
                    normHeight = 0.36f,
                    kind = HotspotKind.RescueFluff(
                        discoveryTitle = "Rescued: Fluff!",
                        discoveryStory = "Just beyond the sidewalk's steaming iron exhaust grate outside The Rising Spoon's arched snowy window, you scoop up a shivering, snow-caked white puffball! Warmed in your scarf, it puffs into a living marshmallow with dazzling sapphire-blue eyes and hops right into your coat pocket!",
                        afterFoundMessage = "Fluff peeks happily out of your warm coat pocket with sparkling sapphire eyes, watching snow drift past Main Street outside the wreath-hung bakery windows!"
                    )
                ),
                Hotspot(
                    id = "bakery_honey_jars",
                    label = "Curved Glass Pastry Case & Honey",
                    normX = 0.19f,
                    normY = 0.57f,
                    normWidth = 0.26f,
                    normHeight = 0.34f,
                    kind = HotspotKind.FindItem(
                        itemId = ItemId.CRYSTALLIZED_HONEY,
                        discoveryTitle = "Found: Crystallized Honey!",
                        discoveryStory = "Ugh, who puts honey in the fridge?! Beside the curved glass pastry case piled high with Schrödinger's Croissants and muffins, you scoop a warm spoonful of sweet Crystallized Honey—perfect for perking up your shivering pocket puffball!",
                        afterFoundMessage = "Golden croissants, swirled cinnamon-cherry pastries, and Newton's Apple Turnovers gleam warmly inside Tilly's curved glass pastry case."
                    )
                ),
                Hotspot(
                    id = "bakery_quantum_note",
                    label = "Today's Quantum Menu Board",
                    normX = 0.775f,
                    normY = 0.245f,
                    normWidth = 0.20f,
                    normHeight = 0.38f,
                    kind = HotspotKind.FindItem(
                        itemId = ItemId.LAB_NOTEBOOK,
                        discoveryTitle = "Found: Quantum Menu & Lab Note!",
                        discoveryStory = "Right beside Schrödinger's Croissant, Newton's Apple Turnover, The Heisenberg Mystery Muffin, The Quantum Club, and The Double Helix Melt on Tilly's framed Quantum Menu board is Frank's brass-dial calibration order: Snowflake, Candy Cane, Cinnamon Swirl, Golden Star!",
                        afterFoundMessage = "You tucked the Quantum Menu & Lab Note into your pocket—tap it anytime to check the 4 steampunk oven dials!"
                    )
                ),
                Hotspot(
                    id = "bakery_tilly",
                    label = "Tilly's Pastry Counter & Brass Bell",
                    normX = 0.47f,
                    normY = 0.64f,
                    normWidth = 0.32f,
                    normHeight = 0.22f,
                    kind = HotspotKind.StoryCharacter(
                        choiceId = ChoiceId.RISING_SPOON_BAKE,
                        afterChoiceMessage = "Tilly beams with her silver-streaked curls and flour-dusted apron—your standing table by the candlelit window is always waiting!"
                    )
                ),
                Hotspot(
                    id = "bakery_opinionated_oven",
                    label = "Steampunk Brick & Brass Oven",
                    normX = 0.515f,
                    normY = 0.37f,
                    normWidth = 0.24f,
                    normHeight = 0.30f,
                    kind = HotspotKind.UseItemOrPuzzle(
                        requiredItems = listOf(ItemId.CRYSTALLIZED_HONEY),
                        requiresFluff = true,
                        missingFluffPrompt = "Tilly's massive brick-and-brass steampunk oven gives a moody whir and its brass gauges flicker—and look out the arched snowy window on the left! Something tiny and iridescent is shivering in the snowbank outside!",
                        missingItemPrompt = "Fluff is curled in your coat pocket, still a little chilly! Grab the Crystallized Honey by the curved glass pastry case on the left to perk Fluff up and steady the steampunk oven's brass dials.",
                        onItemPlacedMessage = "Fluff licks the sweet Crystallized Honey with a joyful chirp—and the brass gears and gauges blaze steady! Now dial in Tilly's 4 symbols!",
                        puzzleType = PuzzleType.OVEN_DIAL_LOCK,
                        solvedMessage = "DING! Tilly's steampunk oven pops open with golden swirled cinnamon-cherry mini pastries! Fluff purrs happily as you head down Main Street to The Whistle-Stop World Kitchen!"
                    )
                )
            ),
            exteriorView = BuildingExteriorDefinition(
                imageRes = R.drawable.img_ext_rising_spoon,
                imageAspectRatio = 1376f / 768f,
                title = "The Rising Spoon — Storefront",
                subtitle = "Tap the glowing front door to step inside Tilly's bakery",
                introStory = "Golden light pours through the frosted bakery windows of The Rising Spoon beneath snow-draped Tudor gables and twinkling garland! Smells of fresh croissants and cinnamon curl into the winter air—tap the wooden front door beneath the carved sign to step inside!",
                doorHotspotId = "ext_rising_spoon_door",
                hotspots = listOf(
                    Hotspot(
                        id = "ext_rising_spoon_door",
                        label = "The Rising Spoon Front Door",
                        normX = 0.645f,
                        normY = 0.66f,
                        normWidth = 0.18f,
                        normHeight = 0.42f,
                        kind = HotspotKind.EnterBuildingInterior(
                            transitionHint = "Push open the warm wooden door of The Rising Spoon!"
                        )
                    ),
                    Hotspot(
                        id = "ext_rising_spoon_window",
                        label = "Warm Pastry Display Window",
                        normX = 0.40f,
                        normY = 0.59f,
                        normWidth = 0.18f,
                        normHeight = 0.28f,
                        kind = HotspotKind.InspectLore(
                            title = "Fresh Daily Pastries & Coffee",
                            story = "Golden braided loaves, flaky croissants, and frosted holiday buns glow warmly behind the multipaned bakery glass—and right next to the doorway hangs Tilly's chalkboard sign reading 'Fresh Daily • Coffee & Pastries'!"
                        )
                    ),
                    Hotspot(
                        id = "ext_rising_spoon_lantern",
                        label = "Wreath-Trimmed Streetlamp & Snowbank",
                        normX = 0.11f,
                        normY = 0.45f,
                        normWidth = 0.14f,
                        normHeight = 0.56f,
                        kind = HotspotKind.InspectLore(
                            title = "Snowy Sidewalk Outside Tilly's",
                            story = "A vintage black iron streetlamp wrapped in a red-bowed evergreen wreath lights the snowy brick sidewalk—right where Fluff shivered by the steaming bakery vent before Lyra scooped him up!"
                        )
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.GRAVY_TRAIN,
            number = 7,
            title = "The Whistle-Stop World Kitchen",
            subtitle = "México, Italia, Ireland & China Toy-Train Counters + Dessert World & Drinks Self-Serve",
            imageRes = R.drawable.img_room_gravy_train,
            imageAspectRatio = 1672f / 941f,
            introStory = "All aboard Walt & Sylvie's Whistle-Stop World Kitchen! Four U-shaped steel tracks loop around miniature dioramas of México, Italia, Ireland, and China as steaming brass locomotives deliver domed dishes from the central open kitchen—while Dessert World's tiered chocolate fountain and the Drinks Self-Serve bar gleam in the back-right archway!",
            exitLabel = "Follow Crumbs to Secret Lab",
            puzzleType = PuzzleType.TRAIN_CHIMES,
            hotspots = listOf(
                Hotspot(
                    id = "train_pasta_cars",
                    label = "Italia Toy-Train Counter (Kids)",
                    normX = 0.365f,
                    normY = 0.78f,
                    normWidth = 0.18f,
                    normHeight = 0.22f,
                    kind = HotspotKind.GravyTrainAction(GravyTrainActionType.SELECT_KIDS_TRAIN_FOOD)
                ),
                Hotspot(
                    id = "train_pickup_ends",
                    label = "Dessert World, Drinks & Global Pickup",
                    normX = 0.84f,
                    normY = 0.40f,
                    normWidth = 0.22f,
                    normHeight = 0.20f,
                    kind = HotspotKind.GravyTrainAction(GravyTrainActionType.SELECT_FINN_END_FOOD)
                ),
                Hotspot(
                    id = "train_shelves",
                    label = "México Express Brass Locomotive",
                    normX = 0.14f,
                    normY = 0.78f,
                    normWidth = 0.18f,
                    normHeight = 0.22f,
                    kind = HotspotKind.FindItem(
                        itemId = ItemId.CONDUCTOR_KEY,
                        discoveryTitle = "Found: Walt's Conductor Key!",
                        discoveryStory = "Tucked neatly behind the brass steam dome of the steaming México Express locomotive on the left U-track is Walt Bellwether's gleaming Brass Conductor Key!",
                        afterFoundMessage = "The polished brass México locomotive chugs past brightly patterned booths along its steel track with cheerful puffs of steam."
                    )
                ),
                Hotspot(
                    id = "train_diorama",
                    label = "Miniature Ireland Castle & Cottage Diorama",
                    normX = 0.635f,
                    normY = 0.78f,
                    normWidth = 0.18f,
                    normHeight = 0.22f,
                    kind = HotspotKind.FindItem(
                        itemId = ItemId.TRAIN_SCHEDULE,
                        discoveryTitle = "Found: Sylvie's Route Schedule!",
                        discoveryStory = "Nestled beside the miniature stone castle, arched river bridge, and thatched Ireland cottage is Sylvie's route card! It lists the 4-chime dispatch sequence: Tuscan Red, Dessert Gold, Irish Pine, then Frost Blue!",
                        afterFoundMessage = "Miniature landmarks from México, Italia, Ireland, and China glow warmly inside every track island. Tap Sylvie's Route Schedule in your satchel anytime!"
                    )
                ),
                Hotspot(
                    id = "train_walt_zoey",
                    label = "Central Open Kitchen & Brass Clock",
                    normX = 0.505f,
                    normY = 0.37f,
                    normWidth = 0.18f,
                    normHeight = 0.22f,
                    kind = HotspotKind.StoryCharacter(
                        choiceId = ChoiceId.GRAVY_TRAIN_TEST,
                        afterChoiceMessage = "Walt waves from the gleaming central kitchen arch beneath the brass gear clock—Fluff's gentle purr has all four international train loops gliding in sync!"
                    )
                ),
                Hotspot(
                    id = "train_chime_box",
                    label = "China Loop & Track Chime Switchboard",
                    normX = 0.86f,
                    normY = 0.78f,
                    normWidth = 0.18f,
                    normHeight = 0.22f,
                    kind = HotspotKind.UseItemOrPuzzle(
                        requiredItems = listOf(ItemId.CONDUCTOR_KEY),
                        missingItemPrompt = "Four gleaming railway signal bells sit mounted along the China pagoda loop rail, locked tight! Check the steaming México brass locomotive on the left for Walt's Conductor Key.",
                        onItemPlacedMessage = "Click-whir! Walt's Conductor Key unlocks the track switchboard—now chime the 4 regional bells in Sylvie's route order!",
                        puzzleType = PuzzleType.TRAIN_CHIMES,
                        solvedMessage = "DING-DING! Every global locomotive glides smoothly past Dessert World's chocolate fountain and Drinks Self-Serve! Walt hands you a Copper Coupling Lead for Finn—just as you remember Fluff's midnight cracker-crumb trail back home!"
                    )
                ),
                Hotspot(
                    id = "track_mexico",
                    label = "México Counter Train Track",
                    normX = 0.16f,
                    normY = 0.57f,
                    normWidth = 0.15f,
                    normHeight = 0.14f,
                    kind = HotspotKind.GravyTrainAction(GravyTrainActionType.LAUNCH_EXPRESS)
                ),
                Hotspot(
                    id = "track_italia",
                    label = "Italia Counter Train Track",
                    normX = 0.365f,
                    normY = 0.57f,
                    normWidth = 0.15f,
                    normHeight = 0.14f,
                    kind = HotspotKind.GravyTrainAction(GravyTrainActionType.LAUNCH_EXPRESS)
                ),
                Hotspot(
                    id = "track_ireland",
                    label = "Ireland Counter Train Track",
                    normX = 0.635f,
                    normY = 0.57f,
                    normWidth = 0.15f,
                    normHeight = 0.14f,
                    kind = HotspotKind.GravyTrainAction(GravyTrainActionType.LAUNCH_EXPRESS)
                ),
                Hotspot(
                    id = "track_china",
                    label = "China Counter Train Track",
                    normX = 0.855f,
                    normY = 0.57f,
                    normWidth = 0.15f,
                    normHeight = 0.14f,
                    kind = HotspotKind.GravyTrainAction(GravyTrainActionType.LAUNCH_EXPRESS)
                )
            ),
            exteriorView = BuildingExteriorDefinition(
                imageRes = R.drawable.img_ext_whistle_stop,
                imageAspectRatio = 1376f / 768f,
                title = "Whistle-Stop World Kitchen — Exterior",
                subtitle = "Climb the porch steps and tap the glowing entrance to step inside",
                introStory = "Steam puffs merrily from the brick chimneys and brass-geared locomotive sign of The Whistle-Stop World Kitchen! Warm amber lanterns line the garland-draped timber porch as neighbors step up the stairs—tap the glowing double doorway to head inside for toy-train dinner!",
                doorHotspotId = "ext_whistle_stop_door",
                hotspots = listOf(
                    Hotspot(
                        id = "ext_whistle_stop_door",
                        label = "Whistle-Stop Front Entrance",
                        normX = 0.50f,
                        normY = 0.65f,
                        normWidth = 0.14f,
                        normHeight = 0.28f,
                        kind = HotspotKind.EnterBuildingInterior(
                            transitionHint = "Climb the porch steps and enter The Whistle-Stop World Kitchen!"
                        )
                    ),
                    Hotspot(
                        id = "ext_whistle_stop_sign",
                        label = "Steaming Brass Locomotive Sign",
                        normX = 0.51f,
                        normY = 0.46f,
                        normWidth = 0.22f,
                        normHeight = 0.16f,
                        kind = HotspotKind.InspectLore(
                            title = "Walt & Sylvie's Famous Sign",
                            story = "Flanked by interlocking brass gears and crowned with a miniature steaming locomotive, the carved timber sign welcomes hungry travelers from all over the valley—and even puffs a real curl of warm steam into the twilight!"
                        )
                    ),
                    Hotspot(
                        id = "ext_whistle_stop_porch",
                        label = "Garland-Lit Dining Porch",
                        normX = 0.28f,
                        normY = 0.61f,
                        normWidth = 0.24f,
                        normHeight = 0.24f,
                        kind = HotspotKind.InspectLore(
                            title = "Glowing Dining Windows",
                            story = "Through the warm brick-framed windows you can hear tiny brass train whistles and laughter as miniature locomotives glide past cushioned swivel stools carrying domed bowls of pasta and global dishes!"
                        )
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.APOTHECARY,
            number = 9,
            title = "The Pebble & Pestle",
            subtitle = "Faraday Falls Apothecary & Glowing Minerals",
            imageRes = R.drawable.img_room_apothecary_cellar,
            imageAspectRatio = 1448f / 1086f,
            introStory = "Chapter 11: Welcome to Faraday Falls Apothecary! Trailing ivy and apothecary jars line the warm oak shelves, a glowing copper-and-amber alembic still bubbles beneath the brick arch, a stained-glass counter holds Tom's mortar and pestle—and on the right, luminous quartz, amethyst, and labradorite crystals pulse whenever Fluff peeks out!",
            exitLabel = "Step Out to Main Street",
            puzzleType = null,
            hotspots = listOf(
                Hotspot(
                    id = "apothecary_glowing_cellar",
                    label = "Glowing Crystal & Geode Cabinet",
                    normX = 0.87f,
                    normY = 0.56f,
                    normWidth = 0.24f,
                    normHeight = 0.34f,
                    kind = HotspotKind.ApothecaryAction(ApothecaryActionType.INSPECT_GLOWING_CELLAR)
                ),
                Hotspot(
                    id = "apothecary_herb_shelves",
                    label = "Herb, Mineral & Tincture Shelves",
                    normX = 0.35f,
                    normY = 0.27f,
                    normWidth = 0.18f,
                    normHeight = 0.28f,
                    kind = HotspotKind.InspectLore(
                        title = "Greenhouse Meets Pharmacy",
                        story = "Trailing ivy, citrine geodes, botanical herbariums, and rows of amber tincture bottles fill Tom's oak cabinets. 'Now this feels like home,' Lyra murmurs as Fluff's snowy nose twitches eagerly from her deep coat pocket!"
                    )
                ),
                Hotspot(
                    id = "apothecary_tom_counter",
                    label = "Copper Alembic Still & Brick Arch",
                    normX = 0.515f,
                    normY = 0.31f,
                    normWidth = 0.17f,
                    normHeight = 0.26f,
                    kind = HotspotKind.StoryCharacter(
                        choiceId = ChoiceId.APOTHECARY_REMEDY,
                        afterChoiceMessage = "Tom grins warmly beside his bubbling copper-and-glass distillation still, promising to keep studying how his glowing Upper Ridge Stone resonates with Fluff!"
                    )
                ),
                Hotspot(
                    id = "apothecary_salve_bench",
                    label = "Mortar-and-Pestle Stained-Glass Counter",
                    normX = 0.34f,
                    normY = 0.60f,
                    normWidth = 0.34f,
                    normHeight = 0.28f,
                    kind = HotspotKind.ApothecaryAction(ApothecaryActionType.MIX_TWO_ROCK_SALVE)
                )
            ),
            exteriorView = BuildingExteriorDefinition(
                imageRes = R.drawable.img_ext_pebble_pestle,
                imageAspectRatio = 1376f / 768f,
                title = "The Pebble & Pestle — Storefront",
                subtitle = "Tap the wreath-hung wooden door to step inside Tom's apothecary",
                introStory = "Warm golden light glows through the stone-and-timber windows of The Pebble & Pestle, revealing hanging dried herbs, rows of amber apothecary jars, and sparkling crystal specimens! Tap the wreath-hung wooden doorway beneath the hanging sign to step inside!",
                doorHotspotId = "ext_pebble_pestle_door",
                hotspots = listOf(
                    Hotspot(
                        id = "ext_pebble_pestle_door",
                        label = "The Pebble & Pestle Front Door",
                        normX = 0.50f,
                        normY = 0.64f,
                        normWidth = 0.14f,
                        normHeight = 0.44f,
                        kind = HotspotKind.EnterBuildingInterior(
                            transitionHint = "Open the wreath-hung oak door into Tom's apothecary!"
                        )
                    ),
                    Hotspot(
                        id = "ext_pebble_pestle_herbs",
                        label = "Herb & Crystal Display Window",
                        normX = 0.25f,
                        normY = 0.56f,
                        normWidth = 0.30f,
                        normHeight = 0.56f,
                        kind = HotspotKind.InspectLore(
                            title = "Hanging Herbs & Glowing Minerals",
                            story = "Bundles of fragrant rosemary and lavender hang above glass mortar-and-pestle displays and glowing quartz geodes—a botanical greenhouse and old-world pharmacy tucked right onto snowy Main Street!"
                        )
                    ),
                    Hotspot(
                        id = "ext_pebble_pestle_sign",
                        label = "Hanging Pebble & Pestle Sign",
                        normX = 0.64f,
                        normY = 0.25f,
                        normWidth = 0.16f,
                        normHeight = 0.22f,
                        kind = HotspotKind.InspectLore(
                            title = "Salves, Tinctures & Minerals",
                            story = "Hand-painted with a mortar, pestle, and smooth mountain stones, Tom's wrought-iron sign creaks gently in the winter breeze above his chalkboard A-frame reading 'Apothecary'."
                        )
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.CLOCKWORK_MERCANTILE,
            number = 10,
            title = "The Clockwork Mercantile",
            subtitle = "Faraday Falls General Grocery & Rotating Aisle",
            imageRes = R.drawable.img_mercantile_cereal,
            imageAspectRatio = 1672f / 941f,
            introStory = "Chapter 10: Welcome to Faraday Falls General Grocery — Mabel & Jasper's Clockwork Mercantile! Fresh potatoes, carrots, and onions pile high on the central produce island, warm knit sweaters and hardware line the left shelves, and at the heart of the store hums Jasper's brass-geared Rotating Aisle System with its push-button Aisle Control console!",
            exitLabel = "Step Out to Downtown",
            puzzleType = null,
            hotspots = listOf(
                Hotspot(
                    id = "mercantile_gear_carousel",
                    label = "Rotating Aisle & Brass Control Console",
                    normX = 0.594f,
                    normY = 0.449f,
                    normWidth = 0.24f,
                    normHeight = 0.42f,
                    kind = HotspotKind.MercantileAction(MercantileActionType.SPIN_CAROUSEL)
                ),
                Hotspot(
                    id = "mercantile_produce_island",
                    label = "Central Timber Produce Island",
                    normX = 0.31f,
                    normY = 0.74f,
                    normWidth = 0.32f,
                    normHeight = 0.34f,
                    kind = HotspotKind.InspectLore(
                        title = "Mabel's Winter Harvest Island",
                        story = "Heaped crates of russet potatoes, crisp carrots, golden onions, and sunflowers anchor the heart of the mercantile. Mabel insists that even in a town full of brass gears and smart houses, dinner still starts with honest roots and good butter!"
                    )
                ),
                Hotspot(
                    id = "mercantile_dry_goods",
                    label = "Groceries, Hardware & Wool Sweaters",
                    normX = 0.14f,
                    normY = 0.40f,
                    normWidth = 0.24f,
                    normHeight = 0.36f,
                    kind = HotspotKind.InspectLore(
                        title = "Provisions, Hardware & Knitwear",
                        story = "Cozy Fair Isle sweaters, iron lanterns, hand tools, cold cases, and mason jars fill the oak wall. Fluff sniffs eagerly at a cereal box spinning past on the rotating carousel!"
                    )
                ),
                Hotspot(
                    id = "mercantile_storefront_window",
                    label = "Snowy Main Street Door & Bell",
                    normX = 0.94f,
                    normY = 0.52f,
                    normWidth = 0.12f,
                    normHeight = 0.54f,
                    kind = HotspotKind.InspectLore(
                        title = "Snowy Downtown Promenade",
                        story = "Through the sunlit glass door beneath the brass shop bell you can glimpse lantern-lit Downtown Faraday Falls across the snowy street—right opposite Tilly's Rising Spoon!"
                    )
                )
            ),
            exteriorView = BuildingExteriorDefinition(
                imageRes = R.drawable.img_ext_clockwork_mercantile,
                imageAspectRatio = 1376f / 768f,
                title = "The Clockwork Mercantile — Storefront",
                subtitle = "Tap the wreath-trimmed double doors to step inside",
                introStory = "Interlocking brass clockwork gears gleam in the left display window while burlap provision sacks and vintage balance scales fill the right! Snow dusts the gabled brick awning of Mabel & Jasper's Clockwork Mercantile—tap the warm double wooden doors to step inside!",
                doorHotspotId = "ext_clockwork_mercantile_door",
                hotspots = listOf(
                    Hotspot(
                        id = "ext_clockwork_mercantile_door",
                        label = "Clockwork Mercantile Double Doors",
                        normX = 0.50f,
                        normY = 0.64f,
                        normWidth = 0.18f,
                        normHeight = 0.38f,
                        kind = HotspotKind.EnterBuildingInterior(
                            transitionHint = "Push open the double oak doors into The Clockwork Mercantile!"
                        )
                    ),
                    Hotspot(
                        id = "ext_clockwork_gears_window",
                        label = "Brass Clockwork Gear Window",
                        normX = 0.28f,
                        normY = 0.58f,
                        normWidth = 0.20f,
                        normHeight = 0.34f,
                        kind = HotspotKind.InspectLore(
                            title = "Jasper's Window Clockwork",
                            story = "Slowly turning brass cogs and an antique Roman-numeral clock face tick serenely behind frosted glass—hinting at the towering motorized carousel shelves humming inside!"
                        )
                    ),
                    Hotspot(
                        id = "ext_clockwork_provisions_window",
                        label = "Provisions & Scales Window",
                        normX = 0.72f,
                        normY = 0.58f,
                        normWidth = 0.20f,
                        normHeight = 0.34f,
                        kind = HotspotKind.InspectLore(
                            title = "Mabel's Winter Provisions",
                            story = "Wooden produce crates, tied flour sacks, glass pantry jars, and a polished vintage counter scale glow softly beneath evergreen garlands and fairy lights."
                        )
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.LITTLE_SPROUTS_DEPOT,
            number = 11,
            title = "The Little Sprouts Depot",
            subtitle = "Tree-Canopy Daycare, Sensory Garden & Train Table",
            imageRes = R.drawable.img_room_little_sprouts_depot,
            imageAspectRatio = 1672f / 941f,
            introStory = "Welcome inside The Little Sprouts Depot! Giant leafy indoor branches arch above storybook cottages—Discovery Lodge, Creative Cottage, Builders' Barn, and Storybook Room—while a bubbling stone Sensory Garden, a rainbow Music Wall, a starry Nap Loft, and a mountain wooden train table invite curious little explorers!",
            exitLabel = "Step Out to Main Street",
            puzzleType = null,
            hotspots = listOf(
                Hotspot(
                    id = "sprouts_sensory_garden",
                    label = "Sensory Garden Waterfall",
                    normX = 0.55f,
                    normY = 0.62f,
                    normWidth = 0.22f,
                    normHeight = 0.24f,
                    kind = HotspotKind.InspectLore(
                        title = "Mossy Sensory Garden & Mini Waterfall",
                        story = "Cool mountain water trickles over smooth river pebbles surrounded by fragrant lavender, ferns, and tree-stump stools. Ayla loves dipping her fingertips into the gentle waterfall while telling her friends all about Faraday Falls' glowing valley!"
                    )
                ),
                Hotspot(
                    id = "sprouts_train_table",
                    label = "Mountain Wooden Train Table",
                    normX = 0.82f,
                    normY = 0.72f,
                    normWidth = 0.26f,
                    normHeight = 0.24f,
                    kind = HotspotKind.InspectLore(
                        title = "Faraday Falls Miniature Train Table",
                        story = "A bright red-and-yellow wooden locomotive winds through twin stone mountain tunnels past tiny pine trees and a station house—modeled right after Walt & Sylvie's Whistle-Stop World Kitchen downtown!"
                    )
                ),
                Hotspot(
                    id = "sprouts_music_wall",
                    label = "Rainbow Xylophone & Music Wall",
                    normX = 0.80f,
                    normY = 0.48f,
                    normWidth = 0.16f,
                    normHeight = 0.24f,
                    kind = HotspotKind.InspectLore(
                        title = "Acoustic Chime & Rhythm Wall",
                        story = "Rainbow xylophone bars, copper wind chimes, bongo drums, and a gleaming brass gong fill the wooden arch—and whenever a clear musical note rings out, Fluff's tiny ears twitch in rhythm from Lyra's pocket!"
                    )
                ),
                Hotspot(
                    id = "sprouts_village_cottages",
                    label = "Discovery Lodge & Creative Cottages",
                    normX = 0.44f,
                    normY = 0.40f,
                    normWidth = 0.34f,
                    normHeight = 0.24f,
                    kind = HotspotKind.InspectLore(
                        title = "Four Storybook Learning Cottages",
                        story = "Tucked beneath the giant lantern-lit canopy tree stand Discovery Lodge, Creative Cottage with its sunflower painting easel, Builders' Barn stacked with wooden castles, and the cozy Storybook Room!"
                    )
                ),
                Hotspot(
                    id = "sprouts_nap_loft",
                    label = "Starry Cloud Nap Loft",
                    normX = 0.88f,
                    normY = 0.22f,
                    normWidth = 0.22f,
                    normHeight = 0.20f,
                    kind = HotspotKind.InspectLore(
                        title = "Glowing Cloud Canopy Nap Loft",
                        story = "Up a sturdy timber rail floats a peaceful twilight balcony painted with golden stars and soft glowing clouds—the coziest afternoon snooze perch in all of Faraday Falls!"
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.FARADAY_ACADEMY,
            number = 12,
            title = "Faraday Academy",
            subtitle = "Timber Main Hall, Moon Lab & Planetarium Dome",
            imageRes = R.drawable.img_room_faraday_academy,
            imageAspectRatio = 1448f / 1086f,
            introStory = "Golden twilight illuminates Faraday Academy beneath the roaring cliffs of Faraday Falls! A gleaming brass orrery hangs inside the timber Main Hall, the Moon Lab's glass planetarium dome and radio dish crown the science wing, and wildflower beds frame the flagstone courtyard!",
            exitLabel = "Step Out to Downtown",
            puzzleType = null,
            hotspots = listOf(
                Hotspot(
                    id = "academy_main_hall",
                    label = "Faraday Academy Main Hall",
                    normX = 0.425f,
                    normY = 0.46f,
                    normWidth = 0.26f,
                    normHeight = 0.36f,
                    kind = HotspotKind.InspectLore(
                        title = "Faraday Academy Main Hall & Orrery",
                        story = "Behind the carved timber archway and glass atrium rise towering library shelves and a suspended brass solar-system orrery—the warm hub where Zoey, Rose, and Lily trade lab notes between classes!"
                    )
                ),
                Hotspot(
                    id = "academy_moon_lab",
                    label = "Moon Lab & Planetarium Dome",
                    normX = 0.74f,
                    normY = 0.45f,
                    normWidth = 0.25f,
                    normHeight = 0.32f,
                    kind = HotspotKind.InspectLore(
                        title = "The Moon Lab & Geodesic Dome",
                        story = "Beneath the starry glass planetarium dome sits Faraday Academy's famous Moon Lab! Through the glowing ground-floor windows you can spot a student-built lunar rover, brass refractor telescope, and illuminated crater maps."
                    )
                ),
                Hotspot(
                    id = "academy_water_tower",
                    label = "Faraday Falls Water Tower & Dish",
                    normX = 0.915f,
                    normY = 0.25f,
                    normWidth = 0.16f,
                    normHeight = 0.26f,
                    kind = HotspotKind.InspectLore(
                        title = "Campus Radio Dish & Water Tower",
                        story = "Beside the timber Faraday Falls water tower, the Academy's rooftop radio dish listens for deep-space murmurs—and occasionally picks up the harmonic hum of the valley's Battery Bedrock!"
                    )
                ),
                Hotspot(
                    id = "academy_waterfall_ridge",
                    label = "Faraday Falls Cliff & Waterfall",
                    normX = 0.65f,
                    normY = 0.19f,
                    normWidth = 0.19f,
                    normHeight = 0.14f,
                    kind = HotspotKind.InspectLore(
                        title = "Sunlit Faraday Falls Cataract",
                        story = "High above the evergreen ridge, Faraday Falls plunges down sun-gilded basalt cliffs into the mist-veiled gorge that powers the town's legends and mineral springs."
                    )
                ),
                Hotspot(
                    id = "academy_flag_bikes",
                    label = "Academy Banner & Student Bike Rack",
                    normX = 0.18f,
                    normY = 0.52f,
                    normWidth = 0.17f,
                    normHeight = 0.36f,
                    kind = HotspotKind.InspectLore(
                        title = "Purple 'FA' Banner & Mountain Mural",
                        story = "Beneath the fluttering purple-and-gold Faraday Academy flag and painted mountain peak mural, student bicycles line the iron rack beside glowing timber path lanterns."
                    )
                ),
                Hotspot(
                    id = "academy_courtyard_garden",
                    label = "Wildflower Courtyard & Benches",
                    normX = 0.80f,
                    normY = 0.74f,
                    normWidth = 0.32f,
                    normHeight = 0.22f,
                    kind = HotspotKind.InspectLore(
                        title = "Lantern-Lit Wildflower Courtyard",
                        story = "Stone-edged garden beds overflowing with purple lupines, pink blossoms, and blue hydrangeas border the winding flagstone plaza—just a short stroll from Little Sprouts Depot next door!"
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.SLEDDING_HILL,
            number = 12,
            title = "Sterling Sledding Hill",
            subtitle = "Back Porch, Vintage Runner Sled & Frozen Lake View",
            imageRes = R.drawable.img_room_sledding_hill,
            imageAspectRatio = 1672f / 941f,
            introStory = "Chapter 4: Step out onto the Sterling family's fairy-lit timber back porch! Fresh twin runner tracks swoop straight down the sunlit snowy hillside toward Faraday Falls' frozen lake and towering alpine peaks, while a vintage wooden sled rests beside a cheerful knitted-hat snowman!",
            exitLabel = "Step Back Inside Smart House",
            puzzleType = null,
            hotspots = listOf(
                Hotspot(
                    id = "sledding_runner_sled",
                    label = "Vintage Wooden Runner Sled",
                    normX = 0.20f,
                    normY = 0.80f,
                    normWidth = 0.28f,
                    normHeight = 0.24f,
                    kind = HotspotKind.InspectLore(
                        title = "The Previous Owner's Vintage Sled",
                        story = "Polished varnished wood slats, curved steel runners, and a braided steering rope sit ready on the snowy deck! Zoey and Ayla claimed it on their very first afternoon in Faraday Falls, zooming down the slope in shrieks of laughter!"
                    )
                ),
                Hotspot(
                    id = "sledding_snowman",
                    label = "Knitted-Hat Porch Snowman",
                    normX = 0.84f,
                    normY = 0.64f,
                    normWidth = 0.20f,
                    normHeight = 0.34f,
                    kind = HotspotKind.InspectLore(
                        title = "Ayla & Zoey's Pinecone Snowman",
                        story = "Crowned with a cozy pom-pom beanie, red knit scarf, carrot nose, and three pinecone buttons, this cheerful snowman guards the top of the sled run—and Fluff once mistook its scarf tassel for a new winter toy!"
                    )
                ),
                Hotspot(
                    id = "sledding_tracks_valley",
                    label = "Sled Tracks & Frozen Alpine Lake",
                    normX = 0.54f,
                    normY = 0.56f,
                    normWidth = 0.32f,
                    normHeight = 0.30f,
                    kind = HotspotKind.InspectLore(
                        title = "Sweeping Hillside & Valley View",
                        story = "Fresh sled tracks curve gracefully between snow-laden evergreens down toward the gleaming frozen lake and jagged winter peaks of Faraday Falls Valley—one long exhilarating ride from porch to pine line!"
                    )
                ),
                Hotspot(
                    id = "sledding_porch_chair",
                    label = "Lantern-Lit Porch & Plaid Blanket",
                    normX = 0.09f,
                    normY = 0.46f,
                    normWidth = 0.18f,
                    normHeight = 0.38f,
                    kind = HotspotKind.InspectLore(
                        title = "Lyra's Hot-Cocoa Cheering Perch",
                        story = "Beneath twinkling icicle fairy lights and a warm wrought-iron porch lantern, a wooden Adirondack chair draped in a red tartan blanket makes the perfect lookout spot for hot cocoa while cheering on sledders!"
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.SECRET_LAB,
            number = 13,
            title = "The Secret Basement Lab",
            subtitle = "Stone-Arched Vault & Battery Bedrock Vein",
            imageRes = R.drawable.img_room_secret_basement_lab,
            imageAspectRatio = 1672f / 941f,
            introStory = "Following Fluff's midnight sweater nest and stolen cracker crumbs behind the living-room oak bookcase, the Sterlings descended into a stone-arched subterranean lab—where a luminous sapphire vein of Battery Bedrock splits the cavern wall beside copper stills, a brass gauge switchboard, specimen cabinets, and Finn's blueprint bench!",
            exitLabel = "Step Out to Main Street",
            puzzleType = PuzzleType.BEDROCK_SWITCHBOARD,
            hotspots = listOf(
                Hotspot(
                    id = "lab_crystal_vein",
                    label = "Glowing Battery Bedrock Vein",
                    normX = 0.26f,
                    normY = 0.38f,
                    normWidth = 0.18f,
                    normHeight = 0.32f,
                    kind = HotspotKind.FindItem(
                        itemId = ItemId.RIDGE_CRYSTAL,
                        discoveryTitle = "Found: Battery Bedrock Crystal!",
                        discoveryStory = "Pulsing with electric sapphire radiance inside the rocky cavern wall, the Battery Bedrock vein makes Fluff's fur puff twice as bright! You gently lift a loose pale translucent Battery Bedrock Crystal glowing with the exact rhythm as Tom's upper ridge stone!",
                        afterFoundMessage = "The sapphire Battery Bedrock fissure hums calmly inside the stone cavern wall, powering the entire Smart House above."
                    )
                ),
                Hotspot(
                    id = "lab_bookcase_stairs",
                    label = "Copper Distillation Column",
                    normX = 0.12f,
                    normY = 0.56f,
                    normWidth = 0.16f,
                    normHeight = 0.34f,
                    kind = HotspotKind.InspectLore(
                        title = "Subterranean Copper Stills & Conduits",
                        story = "Burnished copper pipes and glass boiling flasks tap steady geothermal warmth from the bedrock seam—feeding Finn's fractional-distillation coffee experiments and the hidden bookcase passage upstairs!"
                    )
                ),
                Hotspot(
                    id = "lab_smart_house_pipes",
                    label = "Brass Telescope & Specimen Cabinets",
                    normX = 0.58f,
                    normY = 0.52f,
                    normWidth = 0.18f,
                    normHeight = 0.28f,
                    kind = HotspotKind.InspectLore(
                        title = "Benevolent Overlord Instruments & Crystals",
                        story = "A gleaming brass telescope, test-tube racks, glowing Edison filaments beneath the copper exhaust hood, and glass-front cabinets of amethyst and quartz geodes fill the arched stone vault—the true nerve center of the Sterling Smart House!"
                    )
                ),
                Hotspot(
                    id = "lab_finn_choice",
                    label = "Finn's Blueprint Drafting Table",
                    normX = 0.84f,
                    normY = 0.82f,
                    normWidth = 0.28f,
                    normHeight = 0.26f,
                    kind = HotspotKind.StoryCharacter(
                        choiceId = ChoiceId.THINK_TANK_SECRET,
                        afterChoiceMessage = "Finn grins beside his hand-drawn schematic scrolls and brass gear wheel—still laughing about the time Fluff poked out its tiny pink tongue at his unplugged coffee maker!"
                    )
                ),
                Hotspot(
                    id = "lab_bedrock_panel",
                    label = "Bedrock Coupling Switchboard",
                    normX = 0.43f,
                    normY = 0.54f,
                    normWidth = 0.11f,
                    normHeight = 0.22f,
                    kind = HotspotKind.UseItemOrPuzzle(
                        requiredItems = listOf(ItemId.COPPER_LEAD),
                        missingItemPrompt = "The vintage brass 3-dial switchboard against the stone wall needs a Copper Coupling Lead to link the bedrock energy to the smart house's Christmas lights! Use the Copper Lead from your satchel (earned at The Whistle-Stop World Kitchen).",
                        onItemPlacedMessage = "Sparkle-hum! The Copper Lead locks into place! Now flip the four smart-house switches until all 6 holiday bulbs shine steadily!",
                        puzzleType = PuzzleType.BEDROCK_SWITCHBOARD,
                        solvedMessage = "WOOHOO! All six bulbs blaze without a single flicker! The Benevolent Overlord purrs warmly, and Main Street's holiday lights beckon outside!"
                    )
                )
            )
        ),
        RoomDefinition(
            id = RoomId.MAIN_STREET,
            number = 15,
            title = "Downtown Faraday Falls",
            subtitle = "Main Street Plaza & Grand Holiday Tree",
            imageRes = R.drawable.img_room_main_street_faraday,
            imageAspectRatio = 1672f / 941f,
            introStory = "Snowflakes drift across Downtown Faraday Falls' lantern-lit brick plaza! Warm storefronts glow beneath red-striped awnings on the left, the carved Downtown Faraday Falls stone sign welcomes neighbors on the right, and the Grand Holiday Tree towers before the snowy waterfall ridge!",
            exitLabel = "Read Your Faraday Falls Finale!",
            puzzleType = PuzzleType.RESONANT_RINGS,
            hotspots = listOf(
                Hotspot(
                    id = "square_valley_ridge",
                    label = "Faraday Falls Ridge & Waterfall",
                    normX = 0.81f,
                    normY = 0.23f,
                    normWidth = 0.18f,
                    normHeight = 0.19f,
                    kind = HotspotKind.InspectLore(
                        title = "The Glowing Valley Ridge",
                        story = "High above the snow-blanketed roofs, the waterfall and upper ridge where Tom found his glowing mineral rock ten years ago shimmer under the winter stars—a town where science and wonder walk hand in hand!"
                    )
                ),
                Hotspot(
                    id = "square_apothecary_store",
                    label = "Tom's Apothecary & General Store",
                    normX = 0.175f,
                    normY = 0.51f,
                    normWidth = 0.28f,
                    normHeight = 0.30f,
                    kind = HotspotKind.FindItem(
                        itemId = ItemId.MINERAL_CHARM,
                        discoveryTitle = "Found: Tom's Two-Rock Charm!",
                        discoveryStory = "Tom steps out of The Greenhouse Apothecary laughing about 'Fly Me to the Moon,' while Mabel & Jasper spin the General Store shelves to hand you hot cocoa plus Tom's crimson-ribboned Two-Rock Charm for the Grand Tree!",
                        afterFoundMessage = "Jasper grins over his morning coffee beside the Faraday General Store while Tom waves from his glowing greenhouse doorway."
                    )
                ),
                Hotspot(
                    id = "square_neighbors",
                    label = "Downtown Plaza & Friends",
                    normX = 0.865f,
                    normY = 0.75f,
                    normWidth = 0.24f,
                    normHeight = 0.28f,
                    kind = HotspotKind.StoryCharacter(
                        choiceId = ChoiceId.MAIN_STREET_TOAST,
                        afterChoiceMessage = "Rose and Lily cheer beside Zoey by the Downtown Faraday Falls stone sign while Miss Winnie lifts giggling Ayla up to see the sparkling tree!"
                    )
                ),
                Hotspot(
                    id = "square_grand_tree",
                    label = "Grand Holiday Tree",
                    normX = 0.635f,
                    normY = 0.39f,
                    normWidth = 0.21f,
                    normHeight = 0.48f,
                    kind = HotspotKind.UseItemOrPuzzle(
                        requiredItems = listOf(ItemId.RIDGE_CRYSTAL, ItemId.MINERAL_CHARM),
                        missingItemPrompt = "To crown Faraday Falls' Grand Holiday Tree, you need both the Battery Bedrock Crystal (from the Secret Basement Lab) and Tom's Two-Rock Charm (from Tom's Apothecary & General Store on the left)!",
                        onItemPlacedMessage = "Fluff peeks over your coat pocket with a joyous purr as the Glow Stone and Two-Rock Charm nestle into the centerpiece! Align all 3 resonant rings to the North Star!",
                        puzzleType = PuzzleType.RESONANT_RINGS,
                        solvedMessage = "MAGNIFICENT! A warm, steady halo of Christmas starlight sweeps across every cottage, bakery oven, apothecary greenhouse, and toy-train track in Faraday Falls!"
                    )
                ),
                Hotspot(
                    id = "square_bakery_door",
                    label = "The Rising Spoon Bakery",
                    normX = 0.93f,
                    normY = 0.46f,
                    normWidth = 0.13f,
                    normHeight = 0.22f,
                    kind = HotspotKind.SceneTransition(
                        targetRoomId = RoomId.RISING_SPOON,
                        transitionHint = "Step back inside Tilly's warm bakery!"
                    )
                )
            )
        )
    )

    val ovenDialSymbols: List<Pair<String, String>> = listOf(
        "Snowflake" to "Snowbank rescue",
        "Candy Cane" to "Sparkling lemonade",
        "Cinnamon" to "Tilly's mini pastry",
        "Golden Star" to "Quantum harmony",
        "Brass Bell" to "Bakery door chime",
        "Pine Tree" to "Faraday winter pines"
    )

    // Solution: Snowflake (0), Candy Cane (1), Cinnamon (2), Golden Star (3)
    val ovenDialSolution: List<Int> = listOf(0, 1, 2, 3)

    // 5 Bells matching the artwork: 0=Tuscan Red, 1=Irish Pine, 2=Dessert Gold, 3=Frost Blue, 4=Silver Steam
    val trainBellNames: List<String> = listOf("Tuscan", "Irish", "Dessert", "Frost", "Silver")

    // Solution: Tuscan Red (0) -> Dessert Gold (2) -> Irish Pine (1) -> Frost Blue (3)
    val trainChimeSolution: List<Int> = listOf(0, 2, 1, 3)

    // Chapter 1 Smart House control labels & safe reset sequence (0 -> 1 -> 2 -> 3; index 4 is the rogue attic ladder!)
    val smartHouseControls: List<Pair<String, String>> = listOf(
        "Mudroom Wash" to "Clean boot wave",
        "Instant Hearth" to "Half-second blaze",
        "Stealth TV" to "Ceiling glider",
        "Rotating Pantry" to "Endless carousel",
        "Unlabeled Brass" to "Mystery hallway lever"
    )
    val smartHouseSolution: List<Int> = listOf(0, 1, 2, 3)

    // Smart-house / Bedrock circuit switches and which bulbs (0..5) each flips
    val bedrockSwitches: List<Pair<String, List<Int>>> = listOf(
        "Mudroom" to listOf(0, 1, 3),
        "Bubble Bath" to listOf(1, 2, 4),
        "Bedrock" to listOf(3, 4, 5),
        "Aurora" to listOf(0, 2, 5)
    )

    fun roomFor(roomId: RoomId): RoomDefinition = rooms.first { it.id == roomId }
}
