package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.HouseMiniGameType
import com.example.model.PuzzleType
import com.example.model.RoomId
import com.example.ui.theme.WinterLandingPalette

data class BookChapterEntry(
    val number: Int,
    val title: String,
    val tag: String,
    val roomId: RoomId,
    @DrawableRes val imageRes: Int,
    val excerpt: String
)

enum class CozyPuzzleMode { PUZZLE, EXPRESS, ROOM, HOUSE_MINIGAME }

data class CozyPuzzleEntry(
    val id: String,
    val title: String,
    val location: String,
    val description: String,
    val roomId: RoomId,
    val mode: CozyPuzzleMode,
    val puzzleType: PuzzleType? = null,
    val houseMiniGameType: HouseMiniGameType? = null
)

object TitleCatalog {
    val chapters: List<BookChapterEntry> = listOf(
        BookChapterEntry(
            number = 1,
            title = "Arrival at the Sterling Smart House",
            tag = "Home Exterior",
            roomId = RoomId.EXTERIOR,
            imageRes = R.drawable.img_scene_01_house_exterior,
            excerpt = "Fresh alpine snow swirls around the glowing gables of the Sterling Smart House while Quark's welcome beacon flickers with static."
        ),
        BookChapterEntry(
            number = 2,
            title = "A Knock on the Frosty Porch",
            tag = "Front Porch",
            roomId = RoomId.PORCH,
            imageRes = R.drawable.img_scene_02_porch_open_door,
            excerpt = "Brass carriage lanterns illuminate pawprints in the drift as Lyra unlatches the carved timber door and steps out of the mountain chill."
        ),
        BookChapterEntry(
            number = 3,
            title = "The Mudroom Meltdown",
            tag = "Mudroom Chaos",
            roomId = RoomId.MUDROOM,
            imageRes = R.drawable.img_scene_04_mudroom_clean,
            excerpt = "Automated boot-dryers rattle and hiss until every soggy mitten, scarf, and snow boot finds its proper drying cubby."
        ),
        BookChapterEntry(
            number = 4,
            title = "Great Room of Brass & Starlight",
            tag = "Smart House",
            roomId = RoomId.SMART_HOUSE,
            imageRes = R.drawable.img_room_smart_house_great_room,
            excerpt = "Copper chandeliers sway gently above the mezzanine while Quark's wall consoles blink in a cheerful holiday code."
        ),
        BookChapterEntry(
            number = 5,
            title = "Tea Kettles & Pantry Contraptions",
            tag = "Smart Kitchen",
            roomId = RoomId.SMART_HOUSE,
            imageRes = R.drawable.img_room_smart_house_kitchen_pantry,
            excerpt = "Self-stirring cocoa mugs and slide-out spice racks hide the Sterling family's handwritten troubleshooting manual."
        ),
        BookChapterEntry(
            number = 6,
            title = "Aurora Lab & the Starry Nest",
            tag = "Kids' Wing",
            roomId = RoomId.KIDS_WING,
            imageRes = R.drawable.img_room_kids_ayla_aurora,
            excerpt = "Upstairs, Ayla's northern-lights prism projector and Zoey's constellation canopy conceal a secret message from Fluff."
        ),
        BookChapterEntry(
            number = 7,
            title = "Lanterns of the Master Suite",
            tag = "Master Suite",
            roomId = RoomId.MASTER_SUITE,
            imageRes = R.drawable.img_room_master_suite,
            excerpt = "Velvet drapery and gilded blueprints trace the underground steam conduits connecting the Sterling home to Main Street."
        ),
        BookChapterEntry(
            number = 8,
            title = "Tilly's Smoking Steampunk Oven",
            tag = "The Rising Spoon",
            roomId = RoomId.RISING_SPOON,
            imageRes = R.drawable.img_room_rising_spoon,
            excerpt = "Clouds of cinnamon soot billow from Tilly's crooked oven door—she needs six baking essentials before the holiday rush begins."
        ),
        BookChapterEntry(
            number = 9,
            title = "All Aboard the Whistle-Stop Express",
            tag = "World Kitchen",
            roomId = RoomId.GRAVY_TRAIN,
            imageRes = R.drawable.img_room_gravy_train,
            excerpt = "Miniature brass locomotives zip across overhead wooden bridges carrying street tacos, shepherd's pie, ramen, and fresh pastries to hungry booths."
        ),
        BookChapterEntry(
            number = 10,
            title = "Elixirs at Pebble & Pestle",
            tag = "Apothecary Cellar",
            roomId = RoomId.APOTHECARY,
            imageRes = R.drawable.img_room_apothecary_cellar,
            excerpt = "Amber apothecary bottles gleam along stone arches as herbal steam reveals a shimmering alpine mineral salve."
        ),
        BookChapterEntry(
            number = 11,
            title = "The Rotating Aisle System",
            tag = "Clockwork Mercantile",
            roomId = RoomId.CLOCKWORK_MERCANTILE,
            imageRes = R.drawable.img_room_clockwork_mercantile,
            excerpt = "Pulling a brass register key spins an entire cylindrical tower of vintage cereal boxes, apothecary pasta jars, and beeswax lanterns."
        ),
        BookChapterEntry(
            number = 12,
            title = "Miniature Tracks at Little Sprouts",
            tag = "Toy Depot",
            roomId = RoomId.LITTLE_SPROUTS_DEPOT,
            imageRes = R.drawable.img_room_little_sprouts_depot,
            excerpt = "Painted wooden villages and clockwork sleds hold Sylvie's railway chime schedule for the mountain valley loop."
        ),
        BookChapterEntry(
            number = 13,
            title = "Moon Lab at Faraday Academy",
            tag = "Civic Campus",
            roomId = RoomId.FARADAY_ACADEMY,
            imageRes = R.drawable.img_room_faraday_academy,
            excerpt = "Beneath a glass geodesic planetarium dome and roaring canyon waterfall, students steer a lunar rover and tune the rooftop radio dish."
        ),
        BookChapterEntry(
            number = 14,
            title = "Lantern Run on Sledding Hill",
            tag = "Snowy Ridge",
            roomId = RoomId.SLEDDING_HILL,
            imageRes = R.drawable.img_room_sledding_hill,
            excerpt = "Starlight glints off a half-buried ridge crystal perched beside the winding toboggan trail overlooking the entire town."
        ),
        BookChapterEntry(
            number = 15,
            title = "The Secret Bedrock Laboratory",
            tag = "Underground Lab",
            roomId = RoomId.SECRET_LAB,
            imageRes = R.drawable.img_room_secret_basement_lab,
            excerpt = "Beneath the Sterling foundation, brass coils hum around a six-breaker switchboard powering Faraday Falls' festive grid."
        ),
        BookChapterEntry(
            number = 16,
            title = "Lighting Downtown Faraday Falls",
            tag = "Holiday Finale",
            roomId = RoomId.MAIN_STREET,
            imageRes = R.drawable.img_room_main_street_faraday,
            excerpt = "With three resonant brass rings aligned beneath the Grand Holiday Tree, every lantern in Downtown Faraday Falls blazes bright against the winter sky."
        )
    )

    val puzzles: List<CozyPuzzleEntry> = listOf(
        CozyPuzzleEntry(
            id = "MUDROOM_SYSTEM",
            title = "Mudroom Drying System",
            location = "Sterling Mudroom",
            description = "Sort snowy boots, mittens, coats, and scarves into their brass drying bays.",
            roomId = RoomId.MUDROOM,
            mode = CozyPuzzleMode.PUZZLE,
            puzzleType = PuzzleType.MUDROOM_SYSTEM
        ),
        CozyPuzzleEntry(
            id = "SMART_HOUSE_PANEL",
            title = "Smart-House Control Panel",
            location = "Sterling Great Room",
            description = "Tap the 4 safe house controls in Lab Notebook order without tripping the alarm.",
            roomId = RoomId.SMART_HOUSE,
            mode = CozyPuzzleMode.PUZZLE,
            puzzleType = PuzzleType.SMART_HOUSE_PANEL
        ),
        CozyPuzzleEntry(
            id = "OVEN_DIAL_LOCK",
            title = "Tilly's Steampunk Oven",
            location = "The Rising Spoon",
            description = "Calibrate the four brass temperature dials to restore Tilly's smoking bakery oven.",
            roomId = RoomId.RISING_SPOON,
            mode = CozyPuzzleMode.PUZZLE,
            puzzleType = PuzzleType.OVEN_DIAL_LOCK
        ),
        CozyPuzzleEntry(
            id = "WHISTLE_STOP_EXPRESS",
            title = "Whistle-Stop Express Rush",
            location = "World Kitchen",
            description = "Serve Mexican, Irish, and world dishes off speeding toy trains and return empty plates.",
            roomId = RoomId.GRAVY_TRAIN,
            mode = CozyPuzzleMode.EXPRESS
        ),
        CozyPuzzleEntry(
            id = "TRAIN_CHIMES",
            title = "Railway Route Chimes",
            location = "Whistle-Stop Depot",
            description = "Ring the 4 regional brass bells in Sylvie's winter timetable sequence.",
            roomId = RoomId.GRAVY_TRAIN,
            mode = CozyPuzzleMode.PUZZLE,
            puzzleType = PuzzleType.TRAIN_CHIMES
        ),
        CozyPuzzleEntry(
            id = "MERCANTILE_CAROUSEL",
            title = "Rotating Aisle Carousel",
            location = "Clockwork Mercantile",
            description = "Spin the 6 cylindrical pantry shelves to inspect vintage goods and discover hidden clues.",
            roomId = RoomId.CLOCKWORK_MERCANTILE,
            mode = CozyPuzzleMode.ROOM
        ),
        CozyPuzzleEntry(
            id = "BEDROCK_SWITCHBOARD",
            title = "Bedrock Power Switchboard",
            location = "Secret Basement Lab",
            description = "Balance all 6 glowing breaker bulbs using linked copper circuit switches.",
            roomId = RoomId.SECRET_LAB,
            mode = CozyPuzzleMode.PUZZLE,
            puzzleType = PuzzleType.BEDROCK_SWITCHBOARD
        ),
        CozyPuzzleEntry(
            id = "RESONANT_RINGS",
            title = "Grand Tree Resonant Rings",
            location = "Main Street Square",
            description = "Rotate the concentric starlight rings to illuminate Faraday Falls for the holidays.",
            roomId = RoomId.MAIN_STREET,
            mode = CozyPuzzleMode.PUZZLE,
            puzzleType = PuzzleType.RESONANT_RINGS
        ),
        CozyPuzzleEntry(
            id = "HOUSE_PANTRY_DASH",
            title = "Rotating Pantry Ingredient Dash",
            location = "Sterling Kitchen & Pantry",
            description = "Step inside the Sterling rotating wooden pantry and search across 3 illustrated carousel bays to spot hidden recipe ingredients.",
            roomId = RoomId.SMART_HOUSE,
            mode = CozyPuzzleMode.HOUSE_MINIGAME,
            houseMiniGameType = HouseMiniGameType.PANTRY_DASH
        ),
        CozyPuzzleEntry(
            id = "HOUSE_SLEDDING_RUN",
            title = "Sledding Hill Downhill Run",
            location = "Sterling Sledding Hill",
            description = "Steer the vintage wooden runner sled down to the frozen lake while collecting snowflakes and hot cocoa.",
            roomId = RoomId.SLEDDING_HILL,
            mode = CozyPuzzleMode.HOUSE_MINIGAME,
            houseMiniGameType = HouseMiniGameType.SLEDDING_RUN
        ),
        CozyPuzzleEntry(
            id = "HOUSE_BUBBLE_POP",
            title = "Ocean Bath Rainbow Bubble Pop",
            location = "Kids' Ocean Bathroom",
            description = "Pop glowing coral, aqua, seafoam, and rainbow pearl bubble clusters rising from the coral tub.",
            roomId = RoomId.KIDS_WING,
            mode = CozyPuzzleMode.HOUSE_MINIGAME,
            houseMiniGameType = HouseMiniGameType.BUBBLE_POP
        ),
        CozyPuzzleEntry(
            id = "HOUSE_CONSTELLATION_CONNECT",
            title = "Starry Nest Constellation Connect",
            location = "Kids' Starry Nest",
            description = "Trace five glowing constellations across Ayla's fiber-optic planetarium dome at your own pace.",
            roomId = RoomId.KIDS_WING,
            mode = CozyPuzzleMode.HOUSE_MINIGAME,
            houseMiniGameType = HouseMiniGameType.CONSTELLATION_CONNECT
        ),
        CozyPuzzleEntry(
            id = "TOWN_APOTHECARY_BREW",
            title = "Apothecary Remedy Brewing",
            location = "Tom's Faraday Falls Apothecary",
            description = "Spot herbs, tinctures, and glowing crystals across Tom's shelves, then grind & distill 3 winter remedies.",
            roomId = RoomId.APOTHECARY,
            mode = CozyPuzzleMode.HOUSE_MINIGAME,
            houseMiniGameType = HouseMiniGameType.APOTHECARY_BREW
        ),
        CozyPuzzleEntry(
            id = "TOWN_QUANTUM_BAKERY",
            title = "Rising Spoon Quantum Bakery",
            location = "Tilly's Rising Spoon Bakery",
            description = "Pick pastries from Tilly's Quantum Menu, warm them in the steampunk brick oven, and ring the brass bell!",
            roomId = RoomId.RISING_SPOON,
            mode = CozyPuzzleMode.HOUSE_MINIGAME,
            houseMiniGameType = HouseMiniGameType.QUANTUM_BAKERY
        ),
        CozyPuzzleEntry(
            id = "TOWN_MOON_LAB",
            title = "Moon Lab Contraptions",
            location = "Faraday Academy • Moon Lab",
            description = "Align the Brass Orrery, tune the Moon Radio harmonic oscilloscope, and pilot the student Lunar Rover!",
            roomId = RoomId.FARADAY_ACADEMY,
            mode = CozyPuzzleMode.HOUSE_MINIGAME,
            houseMiniGameType = HouseMiniGameType.MOON_LAB_CONTRAPTIONS
        )
    )
}

@Composable
fun BookScenesReaderDialog(
    onDismiss: () -> Unit,
    onVisitRoom: (RoomId) -> Unit
) {
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val chapters = TitleCatalog.chapters
    val activeChapter = chapters[selectedIndex.coerceIn(0, chapters.lastIndex)]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 600.dp)
                .heightIn(max = 680.dp)
                .testTag("book_scenes_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = WinterLandingPalette.SlateGlass,
            border = BorderStroke(1.5.dp, WinterLandingPalette.LanternAmber.copy(alpha = 0.55f)),
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                WinterLandingPalette.SlateGlass,
                                WinterLandingPalette.MidnightBg
                            )
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = WinterLandingPalette.LanternAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Book Scenes • Chapters 1–15",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = WinterLandingPalette.SnowWhite
                            )
                            Text(
                                text = "Browse illustrated chapters and step directly inside.",
                                style = MaterialTheme.typography.labelSmall,
                                color = WinterLandingPalette.FrostSubtle
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_book_reader_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Book Scenes",
                            tint = WinterLandingPalette.SnowWhite
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    chapters.forEachIndexed { idx, ch ->
                        val isSelected = idx == selectedIndex
                        Surface(
                            onClick = { selectedIndex = idx },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) WinterLandingPalette.LanternAmber else WinterLandingPalette.MidnightBg,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) WinterLandingPalette.LanternAmberSoft else WinterLandingPalette.SlateBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("chapter_chip_${ch.number}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Ch ${ch.number}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) WinterLandingPalette.MidnightBg else WinterLandingPalette.FrostMuted
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WinterLandingPalette.MidnightBg,
                    border = BorderStroke(1.dp, WinterLandingPalette.SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = activeChapter.imageRes),
                            contentDescription = "Chapter ${activeChapter.number}: ${activeChapter.title}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "CHAPTER ${activeChapter.number} • ${activeChapter.tag.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = WinterLandingPalette.LanternAmber
                            )
                            Text(
                                text = activeChapter.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = WinterLandingPalette.SnowWhite
                            )
                            Text(
                                text = activeChapter.excerpt,
                                style = MaterialTheme.typography.bodyMedium,
                                color = WinterLandingPalette.FrostMuted
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (selectedIndex > 0) selectedIndex -= 1 },
                        enabled = selectedIndex > 0,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WinterLandingPalette.SlateBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chapter_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Previous chapter",
                            tint = WinterLandingPalette.SnowWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onVisitRoom(activeChapter.roomId)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WinterLandingPalette.EvergreenPrimary,
                            contentColor = WinterLandingPalette.SnowWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("chapter_visit_scene_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Visit Scene",
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = { if (selectedIndex < chapters.lastIndex) selectedIndex += 1 },
                        enabled = selectedIndex < chapters.lastIndex,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WinterLandingPalette.SlateBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chapter_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Next chapter",
                            tint = WinterLandingPalette.SnowWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CozyPuzzleSelectorDialog(
    solvedPuzzles: Set<PuzzleType>,
    expressHighScore: Int,
    houseMiniGameBestScores: Map<HouseMiniGameType, Int> = emptyMap(),
    onDismiss: () -> Unit,
    onLaunchPuzzle: (CozyPuzzleEntry) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 600.dp)
                .heightIn(max = 680.dp)
                .testTag("cozy_puzzles_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = WinterLandingPalette.SlateGlass,
            border = BorderStroke(1.5.dp, WinterLandingPalette.LanternAmber.copy(alpha = 0.55f)),
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                WinterLandingPalette.SlateGlass,
                                WinterLandingPalette.MidnightBg
                            )
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Extension,
                            contentDescription = null,
                            tint = WinterLandingPalette.LanternAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Cozy Puzzles & Mini-Games",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = WinterLandingPalette.SnowWhite
                            )
                            Text(
                                text = "${solvedPuzzles.size}/6 core puzzles solved • Tap any to jump in",
                                style = MaterialTheme.typography.labelSmall,
                                color = WinterLandingPalette.FrostSubtle
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_puzzles_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Cozy Puzzles",
                            tint = WinterLandingPalette.SnowWhite
                        )
                    }
                }

                TitleCatalog.puzzles.forEach { entry ->
                    val isSolved = entry.puzzleType != null && entry.puzzleType in solvedPuzzles
                    val houseBest = entry.houseMiniGameType?.let { houseMiniGameBestScores[it] ?: 0 } ?: 0
                    val badgeLabel = when {
                        isSolved -> "Solved"
                        entry.mode == CozyPuzzleMode.HOUSE_MINIGAME && houseBest > 0 -> "Best $houseBest"
                        entry.mode == CozyPuzzleMode.HOUSE_MINIGAME -> "Cozy Game"
                        entry.mode == CozyPuzzleMode.EXPRESS && expressHighScore > 0 -> "Best $expressHighScore"
                        entry.mode == CozyPuzzleMode.EXPRESS -> "Arcade"
                        entry.mode == CozyPuzzleMode.ROOM -> "Explore"
                        else -> "Play"
                    }
                    Surface(
                        onClick = {
                            onDismiss()
                            onLaunchPuzzle(entry)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = WinterLandingPalette.MidnightBg,
                        border = BorderStroke(
                            1.dp,
                            if (isSolved) WinterLandingPalette.EvergreenPrimary.copy(alpha = 0.75f)
                            else WinterLandingPalette.SlateBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("puzzle_selector_${entry.id.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSolved) WinterLandingPalette.EvergreenPrimary.copy(alpha = 0.2f)
                                        else WinterLandingPalette.LanternAmber.copy(alpha = 0.15f)
                                    )
                            ) {
                                Icon(
                                    imageVector = when {
                                        isSolved -> Icons.Rounded.CheckCircle
                                        entry.mode == CozyPuzzleMode.EXPRESS -> Icons.Rounded.Train
                                        else -> Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = null,
                                    tint = if (isSolved) WinterLandingPalette.EvergreenPrimary else WinterLandingPalette.LanternAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = WinterLandingPalette.SnowWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isSolved) WinterLandingPalette.EvergreenPrimary.copy(alpha = 0.22f)
                                        else WinterLandingPalette.LanternAmber.copy(alpha = 0.16f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSolved) WinterLandingPalette.EvergreenPrimary else WinterLandingPalette.LanternAmber.copy(alpha = 0.5f)
                                        )
                                    ) {
                                        Text(
                                            text = badgeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSolved) WinterLandingPalette.EvergreenMintBorder else WinterLandingPalette.LanternAmberSoft,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = entry.location,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = WinterLandingPalette.LanternAmber
                                )
                                Text(
                                    text = entry.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WinterLandingPalette.FrostMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
