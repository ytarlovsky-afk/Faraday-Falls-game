package com.example.style

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.KidsWingSubRoom
import com.example.model.RoomId
import com.example.model.SmartHouseView

/**
 * Centralized visual style, canonical asset reference registry, and dynamic prompt assembler
 * for Faraday Falls Town. Keeps new scenes, zoomed-in contraption views, and Quark energy /
 * puzzle gate state variations visually consistent with the 10 canonical uploaded room assets.
 */
object StyleConfig {

    /**
     * Always prepended to any scene, contraption close-up, or state-variation prompt.
     */
    const val MASTER_STYLE_ANCHOR: String =
        "Richly detailed 2.5D Hidden Object Puzzle Adventure (HOPA) game background illustration, " +
            "wide-angle slightly elevated eye-level interior view, crisp painterly brushwork with " +
            "high-clarity interactive props, warm golden lantern and under-cabinet LED edge lighting, " +
            "snow-covered evergreen mountains and twilight blue sky visible through paned windows, " +
            "lush trailing indoor plants, cozy magical-tech realism, matching the exact visual style " +
            "of the existing Faraday Falls scenes, no UI text overlays or borders."

    enum class PaletteChip(
        val id: String,
        val displayName: String,
        val promptFragment: String,
        val primaryGlow: Color,
        val secondaryGlow: Color,
        val frameAccent: Color
    ) {
        TOWN_WARM(
            id = "TOWN_WARM",
            displayName = "Town Warm",
            promptFragment =
                "Warm honey-toned exposed timber beams, aged brick or stone archways, polished " +
                    "brass gears and copper pipes, glowing amber Edison bulbs, and hand-lettered " +
                    "dark-green and gold vintage signage.",
            primaryGlow = Color(0xFFFFCA68),
            secondaryGlow = Color(0xFFD98B3A),
            frameAccent = Color(0xFFE5B85B)
        ),
        SMART_TWILIGHT(
            id = "SMART_TWILIGHT",
            displayName = "Smart Twilight",
            promptFragment =
                "Deep twilight-purple wood cabinetry, warm amber cove and toe-kick LED strips, " +
                    "glowing cyan and violet constellation/biome runes, and sleek smart-home wall " +
                    "touchscreens.",
            primaryGlow = Color(0xFF42E8FF),
            secondaryGlow = Color(0xFFA77BFF),
            frameAccent = Color(0xFF66D9FF)
        )
    }

    enum class StateChip(
        val id: String,
        val displayName: String,
        val promptFragment: String
    ) {
        QUARK_CHARGED(
            id = "QUARK_CHARGED",
            displayName = "Quark Charged",
            promptFragment =
                "All magical crystal conduits, brass gauges, and rune inlays glow with bright, " +
                    "steady cyan-and-gold energy."
        ),
        QUARK_LOW_POWER(
            id = "QUARK_LOW_POWER",
            displayName = "Quark Low Power",
            promptFragment =
                "Magical crystal conduits and rune inlays are dimmed to faint embers, brass " +
                    "pressure gauges sit at zero, and shadows deepen around the central mechanism."
        ),
        GATE_SEALED(
            id = "GATE_SEALED",
            displayName = "Gate Sealed",
            promptFragment =
                "Central brass gear-lock and rune latch are tightly engaged in a closed resting " +
                    "position, blocking access until solved."
        ),
        GATE_OPEN(
            id = "GATE_OPEN",
            displayName = "Gate Open",
            promptFragment =
                "Central brass gear-lock has rotated open with glowing unlocked runes, revealing " +
                    "a clear, warmly lit pathway forward."
        )
    }

    data class CanonicalRoomReference(
        val assetId: String,
        val landmarkTitle: String,
        @DrawableRes val drawableRes: Int,
        val roomId: RoomId,
        val smartHouseView: SmartHouseView? = null,
        val kidsWingSubRoom: KidsWingSubRoom? = null,
        val paletteChip: PaletteChip,
        val contraptionTitle: String,
        val contraptionDescription: String,
        val focusNormX: Float,
        val focusNormY: Float
    )

    data class AssembledVisualSpec(
        val referenceAsset: CanonicalRoomReference,
        val paletteChip: PaletteChip,
        val activeStateChips: List<StateChip>,
        val sceneDescription: String,
        val fullPrompt: String,
        val isQuarkCharged: Boolean,
        val isGateOpen: Boolean
    )

    /**
     * The 10 canonical uploaded Faraday Falls room references.
     */
    val canonicalReferences: List<CanonicalRoomReference> = listOf(
        CanonicalRoomReference(
            assetId = "17601.png",
            landmarkTitle = "Whistle-Stop World Kitchen",
            drawableRes = R.drawable.img_room_gravy_train,
            roomId = RoomId.GRAVY_TRAIN,
            paletteChip = PaletteChip.TOWN_WARM,
            contraptionTitle = "Toy-Train Dispatch & Chime Track",
            contraptionDescription =
                "Close-up inspection of the brass railway track switchboard, steaming miniature " +
                    "locomotive coupling gears, and glowing international track loop indicators.",
            focusNormX = 0.50f,
            focusNormY = 0.64f
        ),
        CanonicalRoomReference(
            assetId = "17602.png",
            landmarkTitle = "Sterling Rock Lab",
            drawableRes = R.drawable.img_room_secret_basement_lab,
            roomId = RoomId.SECRET_LAB,
            paletteChip = PaletteChip.TOWN_WARM,
            contraptionTitle = "Battery Bedrock Vein & Coupling Switchboard",
            contraptionDescription =
                "Close-up inspection of the luminous sapphire Battery Bedrock crystal fissure " +
                    "wired through copper distillation conduits into the brass three-dial switchboard.",
            focusNormX = 0.34f,
            focusNormY = 0.48f
        ),
        CanonicalRoomReference(
            assetId = "17599.png",
            landmarkTitle = "The Little Sprouts Depot",
            drawableRes = R.drawable.img_room_little_sprouts_depot,
            roomId = RoomId.LITTLE_SPROUTS_DEPOT,
            paletteChip = PaletteChip.TOWN_WARM,
            contraptionTitle = "Sensory Waterfall & Acoustic Music Wall",
            contraptionDescription =
                "Close-up inspection of the pebble sensory waterfall, wooden mountain train table " +
                    "tracks, and harmonic rainbow xylophone chime arch beneath the indoor tree canopy.",
            focusNormX = 0.72f,
            focusNormY = 0.58f
        ),
        CanonicalRoomReference(
            assetId = "17598.png",
            landmarkTitle = "Faraday Falls General Grocery",
            drawableRes = R.drawable.img_room_clockwork_mercantile,
            roomId = RoomId.CLOCKWORK_MERCANTILE,
            paletteChip = PaletteChip.TOWN_WARM,
            contraptionTitle = "Rotating Aisle Brass Control Console",
            contraptionDescription =
                "Close-up inspection of Jasper's motorized brass gear carousel, interlocking " +
                    "overhead drive cogs, and illuminated push-button Aisle Control console.",
            focusNormX = 0.66f,
            focusNormY = 0.56f
        ),
        CanonicalRoomReference(
            assetId = "17597.png",
            landmarkTitle = "Faraday Falls Apothecary",
            drawableRes = R.drawable.img_room_apothecary_cellar,
            roomId = RoomId.APOTHECARY,
            paletteChip = PaletteChip.TOWN_WARM,
            contraptionTitle = "Copper Alembic Still & Mineral Specimen Case",
            contraptionDescription =
                "Close-up inspection of Tom's copper-and-glass glowing alembic still beneath the " +
                    "brick arch beside glowing quartz, amethyst, and labradorite geodes.",
            focusNormX = 0.51f,
            focusNormY = 0.34f
        ),
        CanonicalRoomReference(
            assetId = "17596.png",
            landmarkTitle = "The Rising Spoon",
            drawableRes = R.drawable.img_room_rising_spoon,
            roomId = RoomId.RISING_SPOON,
            paletteChip = PaletteChip.TOWN_WARM,
            contraptionTitle = "Frank's Brass-Geared Brick Oven",
            contraptionDescription =
                "Close-up inspection of Tilly's opinionated brick-and-brass steampunk oven " +
                    "dial clock, steam pressure pipes, and glowing hearth grate.",
            focusNormX = 0.515f,
            focusNormY = 0.39f
        ),
        CanonicalRoomReference(
            assetId = "17595.png",
            landmarkTitle = "Sterling Living Room",
            drawableRes = R.drawable.img_room_smart_house_living_hearth,
            roomId = RoomId.SMART_HOUSE,
            smartHouseView = SmartHouseView.LIVING_HEARTH,
            paletteChip = PaletteChip.TOWN_WARM,
            contraptionTitle = "Instant Stone Hearth & Smart Loft Console",
            contraptionDescription =
                "Close-up inspection of the double-height river-stone fireplace, brass ignition " +
                    "push-button, and glowing timber smart-home conduits.",
            focusNormX = 0.56f,
            focusNormY = 0.60f
        ),
        CanonicalRoomReference(
            assetId = "17594.png",
            landmarkTitle = "Sterling Kitchen",
            drawableRes = R.drawable.img_room_smart_house_kitchen_pantry,
            roomId = RoomId.SMART_HOUSE,
            smartHouseView = SmartHouseView.KITCHEN_PANTRY,
            paletteChip = PaletteChip.TOWN_WARM,
            contraptionTitle = "Glowing Rotating Pantry & Island Rune Panel",
            contraptionDescription =
                "Close-up inspection of the open amber-lit rotating wooden pantry shelves and " +
                    "the glowing cyan water-droplet smart control panel inlaid in the timber island.",
            focusNormX = 0.30f,
            focusNormY = 0.60f
        ),
        CanonicalRoomReference(
            assetId = "17588.png",
            landmarkTitle = "Sterling Mudroom",
            drawableRes = R.drawable.img_scene_04_mudroom_clean,
            roomId = RoomId.MUDROOM,
            paletteChip = PaletteChip.SMART_TWILIGHT,
            contraptionTitle = "Smart Mudroom Wall Touchscreen & Auto-Clean Grates",
            contraptionDescription =
                "Close-up inspection of the deep twilight-purple cabinetry, illuminated wall " +
                    "touchscreen console, glowing constellation inlays, and recessed brass floor grates.",
            focusNormX = 0.16f,
            focusNormY = 0.48f
        ),
        CanonicalRoomReference(
            assetId = "17587.png",
            landmarkTitle = "Sterling Bathroom",
            drawableRes = R.drawable.img_room_kids_ocean_bath,
            roomId = RoomId.KIDS_WING,
            kidsWingSubRoom = KidsWingSubRoom.OCEAN_BATHROOM,
            paletteChip = PaletteChip.SMART_TWILIGHT,
            contraptionTitle = "Bioluminescent Ocean Bubble Manifold",
            contraptionDescription =
                "Close-up inspection of the glowing twilight-purple and cyan ocean-biome vanity, " +
                    "floating rainbow bubble diffuser nozzles, and illuminated coral tile inlays.",
            focusNormX = 0.50f,
            focusNormY = 0.52f
        )
    )

    private val byAssetId: Map<String, CanonicalRoomReference> =
        canonicalReferences.associateBy { it.assetId }

    fun referenceByAssetId(assetId: String): CanonicalRoomReference? = byAssetId[assetId]

    /**
     * Resolves the closest canonical uploaded asset reference for any room and active sub-view.
     */
    fun closestReferenceFor(
        roomId: RoomId,
        smartHouseView: SmartHouseView = SmartHouseView.GREAT_ROOM,
        kidsWingSubRoom: KidsWingSubRoom = KidsWingSubRoom.AURORA_LAB
    ): CanonicalRoomReference {
        return when (roomId) {
            RoomId.GRAVY_TRAIN -> byAssetId.getValue("17601.png")
            RoomId.SECRET_LAB -> byAssetId.getValue("17602.png")
            RoomId.LITTLE_SPROUTS_DEPOT, RoomId.FARADAY_ACADEMY -> byAssetId.getValue("17599.png")
            RoomId.CLOCKWORK_MERCANTILE -> byAssetId.getValue("17598.png")
            RoomId.APOTHECARY -> byAssetId.getValue("17597.png")
            RoomId.RISING_SPOON -> byAssetId.getValue("17596.png")
            RoomId.SMART_HOUSE -> when (smartHouseView) {
                SmartHouseView.KITCHEN_PANTRY -> byAssetId.getValue("17594.png")
                SmartHouseView.LIVING_HEARTH, SmartHouseView.GREAT_ROOM, SmartHouseView.UPSTAIRS_HALLWAY -> byAssetId.getValue("17595.png")
            }
            RoomId.MUDROOM -> byAssetId.getValue("17588.png")
            RoomId.KIDS_WING -> byAssetId.getValue("17587.png")
            RoomId.EXTERIOR, RoomId.PORCH, RoomId.SLEDDING_HILL -> byAssetId.getValue("17595.png")
            RoomId.MASTER_SUITE -> byAssetId.getValue("17595.png")
            RoomId.MAIN_STREET -> byAssetId.getValue("17596.png")
        }
    }

    /**
     * Selects the appropriate PaletteChip based on location type (town warm timber/brass vs.
     * smart-home twilight purple cabinetry & glowing runes).
     */
    fun paletteFor(
        roomId: RoomId,
        smartHouseView: SmartHouseView = SmartHouseView.GREAT_ROOM,
        kidsWingSubRoom: KidsWingSubRoom = KidsWingSubRoom.AURORA_LAB
    ): PaletteChip = closestReferenceFor(roomId, smartHouseView, kidsWingSubRoom).paletteChip

    /**
     * Automatically assembles a visually consistent generation or close-up inspection prompt from:
     * MASTER_STYLE_ANCHOR + active PALETTE_CHIP + sceneDescription + active STATE_CHIPS.
     */
    fun assemblePrompt(
        roomId: RoomId,
        sceneDescription: String? = null,
        quarkCharged: Boolean,
        gateOpen: Boolean,
        smartHouseView: SmartHouseView = SmartHouseView.GREAT_ROOM,
        kidsWingSubRoom: KidsWingSubRoom = KidsWingSubRoom.AURORA_LAB,
        overridePalette: PaletteChip? = null
    ): AssembledVisualSpec {
        val reference = closestReferenceFor(roomId, smartHouseView, kidsWingSubRoom)
        val palette = overridePalette ?: reference.paletteChip
        val effectiveDescription = sceneDescription?.takeIf { it.isNotBlank() }
            ?: reference.contraptionDescription

        val stateChips = listOf(
            if (quarkCharged) StateChip.QUARK_CHARGED else StateChip.QUARK_LOW_POWER,
            if (gateOpen) StateChip.GATE_OPEN else StateChip.GATE_SEALED
        )

        val assembled = buildString {
            append(MASTER_STYLE_ANCHOR)
            append(" ")
            append(palette.promptFragment)
            append(" ")
            append(effectiveDescription.trim())
            stateChips.forEach { chip ->
                append(" ")
                append(chip.promptFragment)
            }
        }

        return AssembledVisualSpec(
            referenceAsset = reference,
            paletteChip = palette,
            activeStateChips = stateChips,
            sceneDescription = effectiveDescription,
            fullPrompt = assembled,
            isQuarkCharged = quarkCharged,
            isGateOpen = gateOpen
        )
    }
}
