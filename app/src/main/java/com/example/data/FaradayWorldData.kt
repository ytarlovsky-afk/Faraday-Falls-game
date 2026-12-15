package com.example.data

import com.example.model.RoomId
import com.example.model.WorldDiscoverySpot
import com.example.model.WorldLocationPin

/**
 * Coordinates and book-accurate descriptions for the playable overworld map of Faraday Falls
 * aligned directly with the winter drone photograph in `img_world_faraday_map.jpg`.
 */
object FaradayWorldData {

    val locationPins: List<WorldLocationPin> = listOf(
        WorldLocationPin(
            id = "pin_main_street",
            title = "Downtown Faraday Falls",
            subtitle = "Holiday Tree Plaza & Left Bank Promenade",
            chapterBadge = "Ch. 1 & 15",
            roomId = RoomId.MAIN_STREET,
            normX = 0.34f,
            normY = 0.66f,
            accentHex = 0xFFE57373
        ),
        WorldLocationPin(
            id = "pin_rising_spoon",
            title = "The Rising Spoon",
            subtitle = "Tilly's Steampunk Bakery & Snowbank Fluff",
            chapterBadge = "Ch. 2 & 10",
            roomId = RoomId.RISING_SPOON,
            normX = 0.405f,
            normY = 0.61f,
            accentHex = 0xFFFFB74D
        ),
        WorldLocationPin(
            id = "pin_apothecary",
            title = "Faraday Falls Apothecary",
            subtitle = "The Pebble & Pestle • Herbs & Glowing Minerals",
            chapterBadge = "Ch. 11",
            roomId = RoomId.APOTHECARY,
            normX = 0.085f,
            normY = 0.81f,
            accentHex = 0xFF81C784
        ),
        WorldLocationPin(
            id = "pin_clockwork_mercantile",
            title = "Faraday Falls General Grocery",
            subtitle = "Clockwork Mercantile • Rotating Brass Aisle",
            chapterBadge = "Ch. 10",
            roomId = RoomId.CLOCKWORK_MERCANTILE,
            normX = 0.215f,
            normY = 0.70f,
            accentHex = 0xFFD4A74F
        ),
        WorldLocationPin(
            id = "pin_gravy_train",
            title = "Whistle-Stop World Kitchen",
            subtitle = "Walt & Sylvie's Toy-Train Restaurant",
            chapterBadge = "Ch. 5",
            roomId = RoomId.GRAVY_TRAIN,
            normX = 0.285f,
            normY = 0.56f,
            accentHex = 0xFFD96B43
        ),
        WorldLocationPin(
            id = "pin_sterling_house",
            title = "Sterling Smart House",
            subtitle = "Mudroom, Sterling Living Room & Sterling Kitchen",
            chapterBadge = "Ch. 1",
            roomId = RoomId.EXTERIOR,
            normX = 0.875f,
            normY = 0.42f,
            accentHex = 0xFF5FA8D3
        ),
        WorldLocationPin(
            id = "pin_kids_wing",
            title = "Upstairs Kids' Wing",
            subtitle = "Sterling Bathroom, Aurora Lab & Starry Nest",
            chapterBadge = "Ch. 3–4",
            roomId = RoomId.KIDS_WING,
            normX = 0.865f,
            normY = 0.34f,
            accentHex = 0xFF5AE4A7
        ),
        WorldLocationPin(
            id = "pin_master_suite",
            title = "Master Suite",
            subtitle = "Canopy Bed, Sunset Window & Copper Tub",
            chapterBadge = "Sterling Home",
            roomId = RoomId.MASTER_SUITE,
            normX = 0.725f,
            normY = 0.43f,
            accentHex = 0xFFE6A756
        ),
        WorldLocationPin(
            id = "pin_little_sprouts_depot",
            title = "The Little Sprouts Depot",
            subtitle = "Tree-Canopy Daycare, Sensory Garden & Train Table",
            chapterBadge = "Civic Campus",
            roomId = RoomId.LITTLE_SPROUTS_DEPOT,
            normX = 0.24f,
            normY = 0.44f,
            accentHex = 0xFF9CCC65
        ),
        WorldLocationPin(
            id = "pin_sledding_hill",
            title = "Sterling Sledding Hill",
            subtitle = "Back Porch, Vintage Runner Sled & Snowman",
            chapterBadge = "Ch. 4 • Hillside",
            roomId = RoomId.SLEDDING_HILL,
            normX = 0.88f,
            normY = 0.55f,
            accentHex = 0xFF81D4FA
        ),
        WorldLocationPin(
            id = "pin_secret_lab",
            title = "Sterling Rock Lab",
            subtitle = "Hidden Bookcase & Battery Bedrock Vein",
            chapterBadge = "Ch. 9",
            roomId = RoomId.SECRET_LAB,
            normX = 0.715f,
            normY = 0.62f,
            accentHex = 0xFF42C5FF
        )
    )

    val discoverySpots: List<WorldDiscoverySpot> = listOf(
        WorldDiscoverySpot(
            id = "disc_academy_sprouts",
            title = "Faraday Falls Academy",
            chapterBadge = "Civic Campus Edge",
            description = "Nestled along the snowy civic campus edge right behind downtown stand the red-brick bell tower of Faraday Falls Academy and its sunlit glass science commons where Zoey and Rose swap lab notes—just steps from The Little Sprouts Depot next door!",
            normX = 0.145f,
            normY = 0.42f
        ),
        WorldDiscoverySpot(
            id = "disc_waterfall_lake",
            title = "Faraday Falls & Skating Pond",
            chapterBadge = "Ch. 4 & 13 • Upper Bend",
            description = "At the dramatic upper waterfall bend, glistening winter water plunges down icy basalt cliffs into the frozen Skating Pond just above the arched stone bridge. Neighbors glide in figure-eights beneath warm lantern posts—while deep beneath the cataract hums Faraday Falls' resonant Battery Bedrock vein!",
            normX = 0.51f,
            normY = 0.47f
        ),
        WorldDiscoverySpot(
            id = "disc_think_tank",
            title = "The Think Tank & Observatory",
            chapterBadge = "Ch. 6 & 11 • Mountain Crest",
            description = "Crowning the snowy upper-right mountain crest stands the glowing glass-and-timber Think Tank & Observatory where Finn lands his mysterious 'thinking' job! Beneath its silver astronomical dome, eccentric engineers once stabilized an energy prototype after accidentally touching a lead with chocolate pudding—and now study the valley's strange acoustic resonance.",
            normX = 0.785f,
            normY = 0.175f
        ),
        WorldDiscoverySpot(
            id = "disc_dr_arthur_clinic",
            title = "Dr. Arthur's Cozy Clinic Cottage",
            chapterBadge = "Ch. 2 • Riverside Road",
            description = "Smelling faintly of antiseptic layered over gingerbread cookies and winter pine, Dr. Arthur's warm timber cottage sits along the snowy hillside lane. Here silver-haired Dr. Arthur patched up Zoey's forehead after she went three rounds with the rogue ceiling ladder ('The house hit me!')—and pointed the family toward Tilly's Rising Spoon!",
            normX = 0.855f,
            normY = 0.74f
        )
    )

    fun pinForRoom(roomId: RoomId): WorldLocationPin {
        val target = when (roomId) {
            RoomId.PORCH, RoomId.MUDROOM, RoomId.SMART_HOUSE -> RoomId.EXTERIOR
            else -> roomId
        }
        return locationPins.firstOrNull { it.roomId == target } ?: locationPins.first()
    }
}
