package com.example.viewmodel

import com.example.data.ChapterOneData
import com.example.data.FaradayStoryData
import com.example.model.ActiveOverlay
import com.example.model.ChapterOneActionType
import com.example.model.ChapterOneStage
import com.example.model.ChapterOneState
import com.example.model.DialogueBeat
import com.example.model.GameUiState
import com.example.model.ItemId
import com.example.model.JournalEntry
import com.example.model.ManualEntryCategory
import com.example.model.MudroomItemId
import com.example.model.MudroomDropZone
import com.example.model.OrganizedManualEntry
import com.example.model.PuzzleType
import com.example.model.RoomId
import com.example.model.SmartHouseView
import com.example.model.SoundEffectType
import com.example.model.SoundEvent

/**
 * Pure state-transition engine for Story Mode Chapter 1 ("The House That Ate Dinner").
 * Keeps exact canonical manuscript dialogue, chronological gating, non-punitive curiosity,
 * and zero premature Fluff/Fuzz spoilers cleanly modularized from FaradayGameViewModel.
 */
object ChapterOneEngine {

    private fun ChapterOneState.withManualEntry(
        id: String,
        room: String,
        controlName: String,
        instruction: String,
        category: ManualEntryCategory = ManualEntryCategory.PRACTICAL
    ): ChapterOneState {
        if (organizedManual.any { it.id == id }) return this
        return copy(
            organizedManual = organizedManual + OrganizedManualEntry(
                id = id,
                room = room,
                controlName = controlName,
                instruction = instruction,
                category = category
            )
        )
    }

    private fun GameUiState.withJournalOnce(title: String, body: String, roomTitle: String): List<JournalEntry> {
        if (journal.any { it.title == title }) return journal
        return journal + JournalEntry(title = title, body = body, roomTitle = roomTitle)
    }

    private fun ChapterOneState.advanceAtLeast(target: ChapterOneStage): ChapterOneState {
        return if (stage.ordinal < target.ordinal) copy(stage = target) else this
    }

    private fun dialogueOverlay(vararg beats: DialogueBeat): ActiveOverlay.DialogueSequenceModal =
        ActiveOverlay.DialogueSequenceModal(beats = beats.toList(), currentIndex = 0)

    fun handleAction(
        state: GameUiState,
        actionType: ChapterOneActionType,
        sound: (SoundEffectType) -> SoundEvent
    ): GameUiState {
        val ch1 = state.chapterOneState

        return when (actionType) {
            ChapterOneActionType.ADMIRE_DRIVEWAY -> {
                val updatedCh1 = ch1.copy(admiredHouse = true).withManualEntry(
                    id = "m_driveway",
                    room = "Exterior",
                    controlName = "Heated Stone Driveway",
                    instruction = "Automatically melts snow off the main approach — no shoveling required."
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "Steam curls gently off the snow-free heated driveway beneath the towering turrets.",
                    journal = state.withJournalOnce(
                        title = "Arrival: The House on the Ridge",
                        body = "The Sterling family pulled onto a steaming, snow-free heated driveway in front of their quirky new Faraday Falls home.",
                        roomTitle = "Sterling House Exterior"
                    ),
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Narrator · Arrival",
                            badge = "Chapter 1 · Arrival",
                            text = "Snow blankets the pines and roofs of Faraday Falls, yet the wide stone driveway beneath your tires is completely bare and steaming gently in the winter air. Twin turrets and tall arched windows glow warmly ahead."
                        ),
                        DialogueBeat(
                            speaker = "Finn",
                            badge = "Arrival",
                            text = "A heated driveway in the mountains? Okay, whoever built this house was either a genius or had a personal vendetta against snow shovels."
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.MEET_REALTOR -> {
                val updatedCh1 = ch1.copy(admiredHouse = true, metRealtor = true).withManualEntry(
                    id = "m_realtor",
                    room = "Front Porch",
                    controlName = "Previous Owner's Systems",
                    instruction = "Built by an eccentric scientist. Check the living room coffee table for his chaotic lab notebook."
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "Zoey: \"Don't worry, everyone. I'll handle this. I'll just test every single switch and button.\"",
                    journal = state.withJournalOnce(
                        title = "Warning from the Realtor",
                        body = "The realtor explained that an eccentric scientist built the house full of mystery switches and left a chaotic lab notebook in the living room.",
                        roomTitle = "Front Approach"
                    ),
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Realtor",
                            badge = "Chapter 1 · Meeting the Realtor",
                            text = "Welcome to your new home in Faraday Falls! I should be upfront: the previous owner was a brilliant, rather eccentric scientist. He left a lab notebook in the living room, though I can't make heads or tails of his handwriting."
                        ),
                        DialogueBeat(
                            speaker = "Realtor",
                            badge = "Warning",
                            text = "\"The biggest issue is that the house is full of buttons, levers, and switches, and I'm not totally sure what they all do.\""
                        ),
                        DialogueBeat(
                            speaker = "Zoey",
                            badge = "Zoey's Vow",
                            text = "\"Don't worry, everyone. I'll handle this. I'll just test every single switch and button.\"",
                            ctaLabel = if (state.currentRoomId == RoomId.EXTERIOR) "Head to Front Porch →" else "Step Into the Mudroom →",
                            ctaAction = if (state.currentRoomId == RoomId.EXTERIOR) "GOTO_PORCH" else "ENTER_MUDROOM"
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.GOTO_PORCH -> {
                if (!ch1.metRealtor) {
                    return state.copy(
                        storyBannerText = "Talk to the Realtor by the front path before heading up to the porch!",
                        activeOverlay = dialogueOverlay(
                            DialogueBeat(
                                speaker = "Realtor",
                                badge = "Wait a Moment!",
                                text = "Hold on before you grab the doorknob — let me give you a quick rundown on the house's quirks first! Tap the Realtor by the front path on the left."
                            )
                        )
                    )
                }
                state.copy(
                    currentRoomId = RoomId.PORCH,
                    visitedRooms = state.visitedRooms + RoomId.PORCH,
                    viewingBuildingExterior = false,
                    hintTargetHotspotId = null,
                    storyBannerText = "You step onto the sheltered front porch. The warm mudroom doorway stands open ahead.",
                    activeOverlay = ActiveOverlay.None,
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.ENTER_MUDROOM -> {
                val updatedCh1 = ch1.copy(mudroomWarned = true).advanceAtLeast(ChapterOneStage.MUDROOM)
                state.copy(
                    chapterOneState = updatedCh1,
                    currentRoomId = RoomId.MUDROOM,
                    visitedRooms = state.visitedRooms + RoomId.MUDROOM,
                    viewingBuildingExterior = false,
                    hintTargetHotspotId = null,
                    storyBannerText = "Stow all 6 coats, mittens, scarf, and boots first—then press the Mudroom Floor Switch!",
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Realtor",
                            badge = "Chapter 1 · Mudless Mudroom",
                            text = "One tip before anyone touches that wall switch: hang up your jackets, tuck away gloves and scarves, and line up your snowy boots neatly first. The previous owner insisted on keeping the floor completely clear before activating it!"
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.ADMIRE_LIVING_WINDOWS -> {
                val updatedCh1 = ch1.copy(livingAdmired = true)
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "Lyra: \"This is the absolute perfect spot for a Christmas tree.\"",
                    journal = state.withJournalOnce(
                        title = "The Perfect Christmas Tree Spot",
                        body = "Lyra and Zoey immediately picked the towering snowy front windows as the spot for their Christmas tree.",
                        roomTitle = "Living Room"
                    ),
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Lyra",
                            badge = "Chapter 1 · Living Room",
                            text = "\"This is the absolute perfect spot for a Christmas tree.\""
                        ),
                        DialogueBeat(
                            speaker = "Zoey",
                            badge = "Living Room",
                            text = "\"I was just thinking that!\""
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.FIND_NOTEBOOK -> {
                if (ch1.notebookFound) {
                    return state.copy(
                        activeOverlay = ActiveOverlay.LabNotebookModal,
                        lastSoundEvent = sound(SoundEffectType.CHIME)
                    )
                }
                val updatedCh1 = ch1.copy(notebookFound = true).withManualEntry(
                    id = "m_notebook",
                    room = "Living Room",
                    controlName = "Scientist's Chaotic Lab Notebook",
                    instruction = "Found on the coffee table. Dense with equations, doodles, and buried clues — open anytime from your inventory!"
                )
                val updatedInventory = if (ItemId.SMART_HOUSE_MANUAL !in state.inventory) {
                    state.inventory + ItemId.SMART_HOUSE_MANUAL
                } else state.inventory
                state.copy(
                    chapterOneState = updatedCh1,
                    inventory = updatedInventory,
                    storyBannerText = "Found the previous owner's chaotic Lab Notebook! Open it anytime from your satchel or top bar.",
                    journal = state.withJournalOnce(
                        title = "Found: Chaotic Lab Notebook",
                        body = "A battered graph-paper notebook crammed with equations, crossed-out math, arrows, a torn warning, and buried household clues.",
                        roomTitle = "Living Room"
                    ),
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Lyra · Hidden Object Found",
                            badge = "Permanent Inventory Item",
                            text = "Tucked beneath a coaster on the coffee table is the previous owner's battered Lab Notebook! Pages overflow with frantic equations, crossed-out math, arrows, coffee rings, and a torn warning — nothing like an organized manual, so you'll also keep your own clean Player Journal as you test things.",
                            ctaLabel = "Open Lab Notebook",
                            ctaAction = "OPEN_NOTEBOOK"
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.VICTORY)
                )
            }

            ChapterOneActionType.TOGGLE_FIREPLACE -> {
                val firstFire = !ch1.fireplaceLit
                val nowBoth = true && ch1.overheadLightsOn
                val triggerFlicker = nowBoth && !ch1.flickerWitnessed
                val updatedCh1 = ch1.copy(
                    fireplaceLit = true,
                    flickerWitnessed = ch1.flickerWitnessed || triggerFlicker
                ).withManualEntry(
                    id = "m_fireplace",
                    room = "Living Room",
                    controlName = "Brass Fireplace Button",
                    instruction = "Ignites an instant, roaring stone-hearth fire with no matches or kindling. Causes a brief power flicker when paired with overhead lights."
                )
                val beats = buildList {
                    if (firstFire) {
                        add(
                            DialogueBeat(
                                speaker = "Narrator · Push-Button Hearth",
                                badge = "Living Room",
                                text = "CLICK—WHOOSH! With a single press of the brushed-brass button, a cozy golden fire leaps effortlessly to life inside the river-stone hearth."
                            )
                        )
                        add(
                            DialogueBeat(
                                speaker = "Finn",
                                badge = "Living Room",
                                text = "\"I take back half of what I said about the Benevolent Overlord. That is magnificent.\""
                            )
                        )
                    } else {
                        add(
                            DialogueBeat(
                                speaker = "Narrator · Hearth",
                                badge = "Living Room",
                                text = "The instant stone fireplace crackles warmly, throwing amber reflections across the floorboards."
                            )
                        )
                    }
                    if (triggerFlicker) {
                        add(
                            DialogueBeat(
                                speaker = "Narrator · Strange Flicker",
                                badge = "Mysterious Clue",
                                text = "For half a heartbeat, every overhead bulb dims and the fireplace flame dips sharply — as if something deep beneath the house drew a breath — before glowing right back to steady warmth."
                            )
                        )
                    }
                }
                state.copy(
                    chapterOneState = updatedCh1,
                    smartHouseState = state.smartHouseState.copy(
                        fireplaceLit = true,
                        fireplaceFlickerNonce = state.smartHouseState.fireplaceFlickerNonce + 1
                    ),
                    storyBannerText = if (triggerFlicker) {
                        "Did every light and flame in the Living Room just flicker for a split second?"
                    } else {
                        "Finn: \"I take back half of what I said about the Benevolent Overlord. That is magnificent.\""
                    },
                    journal = state.withJournalOnce(
                        title = "Instant Fireplace & Strange Flicker",
                        body = "The push-button fireplace roared to life instantly. Paired with the overhead lights, the whole room briefly dimmed and flickered.",
                        roomTitle = "Living Room"
                    ),
                    activeOverlay = ActiveOverlay.DialogueSequenceModal(beats = beats, currentIndex = 0),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.TOGGLE_OVERHEAD_LIGHTS -> {
                val nextOn = !ch1.overheadLightsOn
                val triggerFlicker = nextOn && ch1.fireplaceLit && !ch1.flickerWitnessed
                val updatedCh1 = ch1.copy(
                    overheadLightsOn = nextOn,
                    flickerWitnessed = ch1.flickerWitnessed || triggerFlicker
                ).withManualEntry(
                    id = "m_overhead_lights",
                    room = "Living Room",
                    controlName = "Living Room Overhead Lights",
                    instruction = "Floods the double-height loft in warm glow. Briefly dims and flickers when the fireplace is ignited simultaneously."
                )
                val beats = if (triggerFlicker) {
                    listOf(
                        DialogueBeat(
                            speaker = "Narrator · Overhead Lights",
                            badge = "Mysterious Flicker",
                            text = "Warm loft bulbs brighten overhead — and then, for one uncanny instant, the lights dim and the hearth flames dip in unison before snapping steadily back to full brightness."
                        ),
                        DialogueBeat(
                            speaker = "Finn",
                            badge = "Living Room",
                            text = "Whoa — did everyone else see the lights and the fireplace dip together? Definitely a quirky electrical load in this place."
                        )
                    )
                } else {
                    listOf(
                        DialogueBeat(
                            speaker = "Narrator · Overhead Lights",
                            badge = "Living Room",
                            text = if (nextOn) {
                                "Warm golden overhead fixtures illuminate the double-height timber beams. Try pairing them with the Fireplace Button if you haven't yet!"
                            } else {
                                "The overhead bulbs dim gently to cozy twilight."
                            }
                        )
                    )
                }
                state.copy(
                    chapterOneState = updatedCh1,
                    smartHouseState = if (triggerFlicker) {
                        state.smartHouseState.copy(
                            fireplaceFlickerNonce = state.smartHouseState.fireplaceFlickerNonce + 1
                        )
                    } else state.smartHouseState,
                    storyBannerText = if (triggerFlicker) {
                        "A mysterious brief dim & flame flicker rippled through the Living Room!"
                    } else {
                        "Overhead loft lights ${if (nextOn) "switched ON" else "dimmed"}."
                    },
                    activeOverlay = ActiveOverlay.DialogueSequenceModal(beats = beats, currentIndex = 0),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.INVESTIGATE_COUCH -> {
                val updatedCh1 = ch1.copy(couchInvestigated = true)
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "Zoey: \"My turn to test the couch!\" — Tap the couch armrest to press the hidden brass button!",
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Zoey",
                            badge = "Chapter 1 · Couch Investigation",
                            text = "\"My turn to test the couch!\""
                        ),
                        DialogueBeat(
                            speaker = "Narrator · Hidden Armrest Button",
                            badge = "Discovery",
                            text = "Zoey flops onto the plush sectional and immediately feels a tiny recessed brass button tucked inside the right armrest. Press it to see what happens!",
                            ctaLabel = "Press Hidden Armrest Button",
                            ctaAction = "PRESS_STEALTH_TV"
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.TOGGLE_STEALTH_TV -> {
                val nextDown = !ch1.stealthTvDown
                val firstReveal = nextDown && !ch1.isStageUnlocked(ChapterOneStage.KITCHEN)
                val updatedCh1 = ch1.copy(
                    couchInvestigated = true,
                    stealthTvDown = nextDown
                ).let { c ->
                    if (nextDown) c.advanceAtLeast(ChapterOneStage.KITCHEN) else c
                }.withManualEntry(
                    id = "m_stealth_tv",
                    room = "Living Room",
                    controlName = "Couch Armrest Button (Stealth TV)",
                    instruction = "Pressing the hidden button in the sectional armrest lowers and retracts a motorized Stealth TV from the ceiling beam."
                )
                val beats = if (firstReveal) {
                    listOf(
                        DialogueBeat(
                            speaker = "Narrator · Stealth TV",
                            badge = "Motorized Contraption",
                            text = "WHIRRR-CLICK! A hidden wooden panel above the hearth glides open and a gleaming widescreen television descends silently into place on twin brass rails!"
                        ),
                        DialogueBeat(
                            speaker = "Zoey",
                            badge = "Kitchen Unlocked!",
                            text = "\"Mom! Dad! Did you see that?! We have a stealth TV!\"",
                            ctaLabel = "Explore the Kitchen →",
                            ctaAction = "GOTO_KITCHEN"
                        )
                    )
                } else {
                    listOf(
                        DialogueBeat(
                            speaker = "Narrator · Stealth TV",
                            badge = "Living Room Contraption",
                            text = if (nextDown) {
                                "WHIRRR! The Stealth TV glides smoothly down into viewing position."
                            } else {
                                "WHIRRR-CLICK! The Stealth TV tucks seamlessly back into the ceiling recess."
                            }
                        )
                    )
                }
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = if (firstReveal) {
                        "Zoey: \"Mom! Dad! Did you see that?! We have a stealth TV!\" — The Kitchen is now open!"
                    } else {
                        if (nextDown) "Stealth TV lowered!" else "Stealth TV retracted into the ceiling!"
                    },
                    journal = state.withJournalOnce(
                        title = "Stealth TV Discovered!",
                        body = "Zoey pressed a hidden button in the couch armrest and lowered a motorized Stealth TV from the ceiling!",
                        roomTitle = "Living Room"
                    ),
                    activeOverlay = ActiveOverlay.DialogueSequenceModal(beats = beats, currentIndex = 0),
                    lastSoundEvent = sound(if (firstReveal) SoundEffectType.VICTORY else SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.OPT_TELESCOPE -> {
                val next = !ch1.telescopeUsed
                val updatedCh1 = ch1.copy(telescopeUsed = next).withManualEntry(
                    id = "m_opt_telescope",
                    room = "Living Room",
                    controlName = "Window Brass Telescope",
                    instruction = "Projects a cozy dome of glowing constellations across the timber ceiling beams (purely for fun!).",
                    category = ManualEntryCategory.OPTIONAL
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = if (next) {
                        "✨ The brass telescope projects swirling constellations across the Living Room ceiling!"
                    } else {
                        "The ceiling star-projector gently fades out."
                    },
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Optional Contraption · Star-Projector Telescope",
                            badge = "Just for Fun",
                            text = if (next) {
                                "CLICK-SHIMMER! Turning the brass eyepiece swings a prism lens into place and bathes the rafters in a drifting sky of glowing turquoise constellations! Ayla gasps and points up at the spinning stars."
                            } else {
                                "You twist the brass ring back and the indoor night sky softly fades away."
                            }
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.OPT_BOOKSHELF -> {
                val updatedCh1 = ch1.copy(bookshelfAlphabetized = true).withManualEntry(
                    id = "m_opt_bookshelf",
                    room = "Living Room",
                    controlName = "Bookshelf Brass Lever",
                    instruction = "Automatically shuffles and re-alphabetizes every hardcover on the shelf in two seconds flat.",
                    category = ManualEntryCategory.OPTIONAL
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "CLACK-SHUFFLE-PING! Every book on the shelf just alphabetized itself!",
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Optional Contraption · Self-Alphabetizing Bookshelf",
                            badge = "Just for Fun",
                            text = "CLACK-RATTLE-WHOOSH! Brass tabs pop out behind every volume, launching a dozen hardcovers two inches forward, shuffling them in mid-air like a deck of cards, and snapping them back strictly A-to-Z. Finn applauds slowly."
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.OPT_ARMCHAIR -> {
                val next = !ch1.armchairReclined
                val updatedCh1 = ch1.copy(armchairReclined = next).withManualEntry(
                    id = "m_opt_armchair",
                    room = "Living Room",
                    controlName = "Pneumatic Reading Chair",
                    instruction = "Pops out a velvet footrest and delivers a gentle heated-blanket puff. Zero puzzle required — just cozy.",
                    category = ManualEntryCategory.OPTIONAL
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = if (next) "PSSSHT-THWOMP! A velvet footrest springs out with warm cedar-scented air!" else "The reading chair folds neatly upright.",
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Optional Contraption · Pneumatic Reading Chair",
                            badge = "Just for Fun",
                            text = if (next) {
                                "PSSSHT-THWOMP! Tugging the tiny copper tassel launches a plush footrest outward with dramatic theatrical flair and plays three cheerful music-box notes. Zoey giggles: 'Okay, I call dibs on this chair forever.'"
                            } else {
                                "With a polite pneumatic sigh, the velvet footrest tucks smoothly back underneath the cushion."
                            }
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.TOGGLE_FAUCET -> {
                val next = !ch1.kitchenFaucetTested
                val updatedCh1 = ch1.copy(kitchenFaucetTested = true).withManualEntry(
                    id = "m_faucet",
                    room = "Kitchen",
                    controlName = "Kitchen Sink Faucet",
                    instruction = "Completely, disappointingly ordinary tap water. No lasers, no soda fountain — just water.",
                    category = ManualEntryCategory.OPTIONAL
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "Zoey: \"Oh, water. Well, that's disappointing.\"",
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Narrator · Kitchen Faucet",
                            badge = "Optional Discovery",
                            text = "Zoey eyes the shiny chrome tap with maximum scientific suspicion, braces for sparkling cider or anti-gravity foam, and twists the handle. A completely normal stream of clear cold tap water splashes into the sink."
                        ),
                        DialogueBeat(
                            speaker = "Zoey",
                            badge = "Anticlimax",
                            text = "\"Oh, water. Well, that's disappointing.\""
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.WATER_SPLASH)
                )
            }

            ChapterOneActionType.INSPECT_UPPER_CABINETS -> {
                val updatedCh1 = ch1.copy(kitchenCabinetsInspected = true).withManualEntry(
                    id = "m_cabinets",
                    room = "Kitchen",
                    controlName = "High Upper Kitchen Cabinets",
                    instruction = "Surprisingly normal — though Zoey had to be reminded to keep her feet on the floor while inspecting them."
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "Lyra: \"Feet on the floor, please. We've been here ten minutes; let's not test the gravity settings yet.\"",
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Narrator · Upper Cabinets",
                            badge = "Chapter 1 · Kitchen",
                            text = "Zoey hoists a foot onto the counter edge to peek inside the towering upper cabinets, hunting for secret trapdoors — and spots a narrow, softly glowing wooden pantry door along the left wall."
                        ),
                        DialogueBeat(
                            speaker = "Lyra",
                            badge = "Kitchen",
                            text = "\"Feet on the floor, please. We've been here ten minutes; let's not test the gravity settings yet.\""
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.TEST_MYSTERY_SWITCHES -> {
                val updatedCh1 = ch1.copy(kitchenSwitchesTested = true).withManualEntry(
                    id = "m_kitchen_switches",
                    room = "Kitchen",
                    controlName = "Countertop Appliance Switches",
                    instruction = "Activates a self-warming mug coaster and pops up a cheerful little brass toast-timer flag.",
                    category = ManualEntryCategory.OPTIONAL
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "PING! A brass mug-warmer lights up and a cheerful toast-timer flag pops out of the counter!",
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Optional Contraption · Kitchen Counter Bank",
                            badge = "Just for Fun",
                            text = "You flip three unmarked toggle switches beside the kettle. A recessed mug coaster glows soft amber, a tiny brass flag labeled 'TEA READY?' pops up, and the range hood plays a friendly two-note whistle."
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.OPEN_ENDLESS_PANTRY -> {
                val firstOpen = !ch1.pantryDiscovered
                val updatedCh1 = ch1.copy(pantryDiscovered = true).advanceAtLeast(ChapterOneStage.PANTRY)
                state.copy(
                    chapterOneState = updatedCh1,
                    smartHouseState = state.smartHouseState.copy(pantryOpen = true),
                    storyBannerText = if (firstOpen) {
                        "The narrow wooden pantry door opens onto impossibly deep, softly-lit rotating shelves!"
                    } else {
                        "Inside the Endless Pantry — rotate the shelves or explore the jars and spice carousel."
                    },
                    activeOverlay = ActiveOverlay.EndlessPantryModal,
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.ENTER_DINING_ROOM -> {
                state.copy(
                    smartHouseState = state.smartHouseState.copy(activeView = SmartHouseView.GREAT_ROOM),
                    storyBannerText = "You step into the Dining Room. Dinnerware sits set upon the round table — and a gleaming Large Red Button catches your eye!",
                    activeOverlay = ActiveOverlay.None,
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.PRESS_DINING_RED_BUTTON -> {
                if (ch1.tableVanished) {
                    return state.copy(
                        storyBannerText = if (ch1.dishesRetrieved) {
                            "Better leave the Large Red Button alone now that the plates are safely back!"
                        } else {
                            "The tabletop is sealed smooth! Tap the Seamless Tabletop to figure out how to retrieve dinner."
                        },
                        activeOverlay = dialogueOverlay(
                            DialogueBeat(
                                speaker = "Lyra",
                                badge = "Dining Table",
                                text = if (ch1.dishesRetrieved) {
                                    "Let's definitely NOT press the Large Red Button again while we still want to eat!"
                                } else {
                                    "The table already filed our plates away! Tap the seamless tabletop itself to inspect the pedestal and retrieve dinner."
                                }
                            )
                        )
                    )
                }
                val updatedCh1 = ch1.copy(
                    diningButtonPressed = true,
                    tableVanished = true
                ).withManualEntry(
                    id = "m_dining_red_btn",
                    room = "Dining Room",
                    controlName = "Large Red Dining Button",
                    instruction = "Immediately drops all plates, glasses, and silverware into the pedestal vault and slides a seamless tabletop shut!",
                    category = ManualEntryCategory.WARNING
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "Zoey: \"Uh... Mom? Where did everything go? Did the house just eat dinner?\"",
                    journal = state.withJournalOnce(
                        title = "The House That Ate Dinner!",
                        body = "Pressing the Large Red Button sent every plate, glass, and fork straight down into the table pedestal and sealed the tabletop flush!",
                        roomTitle = "Dining Room"
                    ),
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Narrator · Self-Cleaning Dining Table",
                            badge = "Chapter 1 · Dining Room",
                            text = "CLICK-WHIRRR-SHUNK! Before anyone can blink, the center of the dining table drops away, swallowing every plate, glass, and piece of silverware down into the pedestal as a seamless wooden lid slides completely flush!"
                        ),
                        DialogueBeat(
                            speaker = "Zoey",
                            badge = "The House That Ate Dinner",
                            text = "\"Uh... Mom? Where did everything go? Did the house just eat dinner?\""
                        ),
                        DialogueBeat(
                            speaker = "Lyra",
                            badge = "Retrieve the Dishes",
                            text = "\"It didn't eat it, sweetheart. It just... filed it away. We'll figure out how to get the plates back before we starve.\""
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.INVESTIGATE_DINING_TABLE -> {
                if (!ch1.tableVanished) {
                    return state.copy(
                        storyBannerText = "A beautifully set circular wooden dining table — and there's a tempting Large Red Button right beside it!",
                        activeOverlay = dialogueOverlay(
                            DialogueBeat(
                                speaker = "Narrator · Dining Table",
                                badge = "Dining Room",
                                text = "Plates, glasses, and silverware are neatly laid out on the circular wooden table. Right beside the rim sits a gleaming, unmistakable Large Red Button."
                            )
                        )
                    )
                }
                if (ch1.dishesRetrieved) {
                    return state.copy(
                        storyBannerText = "All plates, glasses, and silverware are safely back on the dining table! Climb the stairs to check out the Upstairs Hallway.",
                        activeOverlay = dialogueOverlay(
                            DialogueBeat(
                                speaker = "Finn",
                                badge = "Dinner Saved!",
                                text = "Every plate and fork is right back where it belongs. Ready to check out the Upstairs Hallway?",
                                ctaLabel = "Climb to Upstairs Hallway →",
                                ctaAction = "GOTO_UPSTAIRS"
                            )
                        )
                    )
                }
                val hasKey = ItemId.BRASS_OVERRIDE_KEY in state.inventory || ItemId.BRASS_OVERRIDE_KEY in state.usedItems
                val updatedCh1 = ch1.copy(tableInvestigated = true)
                if (!hasKey) {
                    return state.copy(
                        chapterOneState = updatedCh1,
                        storyBannerText = "The tabletop hides a brass retrieval keyhole! Check the Endless Pantry (Shelf Bay #3) for the Brass Override Key.",
                        activeOverlay = dialogueOverlay(
                            DialogueBeat(
                                speaker = "Narrator · Seamless Tabletop",
                                badge = "Clue Found",
                                text = "Running your fingers beneath the flush tabletop rim, you uncover a hidden brass keyhole and control panel! According to the Lab Notebook (p. 14 & p. 41), the Brass Override Key hangs inside the Endless Pantry on Shelf Bay #3.",
                                ctaLabel = "Open Endless Pantry",
                                ctaAction = "OPEN_PANTRY"
                            )
                        ),
                        lastSoundEvent = sound(SoundEffectType.CHIME)
                    )
                }
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "Brass Override Key inserted! Enter the 4-step retrieval sequence from the Lab Notebook (skip the unlabeled lever!).",
                    activeOverlay = ActiveOverlay.PuzzleModal(PuzzleType.SMART_HOUSE_PANEL),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.CLIMB_STAIRS -> {
                val updatedCh1 = ch1.copy(upstairsVisited = true).advanceAtLeast(ChapterOneStage.UPSTAIRS_HALLWAY)
                state.copy(
                    chapterOneState = updatedCh1,
                    smartHouseState = state.smartHouseState.copy(activeView = SmartHouseView.UPSTAIRS_HALLWAY),
                    hintTargetHotspotId = null,
                    storyBannerText = "Lyra: \"Have fun, just don't launch us into orbit!\"",
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Lyra",
                            badge = "Chapter 1 · Upstairs Hallway",
                            text = "\"Have fun, just don't launch us into orbit!\""
                        ),
                        DialogueBeat(
                            speaker = "Narrator · Upstairs Hallway",
                            badge = "Unlabeled Switches",
                            text = "You climb to the upper landing, where three mysterious wall switches sit beside the dark hallway ceiling hatch. Experiment freely — and try flipping the Hallway Light Switch."
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.UPSTAIRS_SWITCH_A -> {
                val updatedCh1 = ch1.copy(upstairsSwitchATested = true).withManualEntry(
                    id = "m_upstairs_a",
                    room = "Upstairs Hallway",
                    controlName = "Brass Toggle #1",
                    instruction = "Plays a cheerful three-note brass hallway chime from the banister rail.",
                    category = ManualEntryCategory.OPTIONAL
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "DING-DONG-DING! Brass Toggle #1 chimes a pleasant melody down the stairwell.",
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Optional Switch · Brass Toggle #1",
                            badge = "Upstairs Hallway",
                            text = "DING-DONG-DING! A cozy three-note brass chime echoes softly along the wooden banister. Harmless and charming!"
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.UPSTAIRS_SWITCH_B -> {
                val updatedCh1 = ch1.copy(upstairsSwitchBTested = true).withManualEntry(
                    id = "m_upstairs_b",
                    room = "Upstairs Hallway",
                    controlName = "Glowing Rocker #2",
                    instruction = "Illuminates soft amber baseboard nightlights along the upstairs runner.",
                    category = ManualEntryCategory.OPTIONAL
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "Warm amber baseboard nightlights glow softly along the upstairs hallway runner!",
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Optional Switch · Glowing Rocker #2",
                            badge = "Upstairs Hallway",
                            text = "CLICK! Tiny warm-amber baseboard nightlights flicker on all along the floor runner — still not the main overhead hallway light, though."
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.UPSTAIRS_HALLWAY_LIGHT -> {
                if (ch1.ladderAccidentTriggered) {
                    return state.copy(
                        storyBannerText = "Definitely NOT flipping that switch again! The ceiling ladder hatch is already down.",
                        activeOverlay = dialogueOverlay(
                            DialogueBeat(
                                speaker = "Lyra",
                                badge = "Switch on Timeout",
                                text = "We are putting bright red painter's tape over that switch immediately! " +
                                    if (!ch1.tissuesApplied) "Right now, let's get those travel tissues onto Zoey's forehead." else "Time to head to Dr. Arthur's Clinic!"
                            )
                        )
                    )
                }
                val updatedCh1 = ch1.copy(ladderAccidentTriggered = true).withManualEntry(
                    id = "m_upstairs_ladder",
                    room = "Upstairs Hallway",
                    controlName = "Hallway 'Light' Switch (ACTUALLY CEILING LADDER!)",
                    instruction = "DANGER: Releases the spring-loaded vintage wooden attic ladder instead of turning on the hallway light! Stand well clear!",
                    category = ManualEntryCategory.WARNING
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    smartHouseState = state.smartHouseState.copy(ladderTriggered = true),
                    storyBannerText = "Zoey: \"I was just trying to turn on the hallway light. The house... it hit me.\"",
                    journal = state.withJournalOnce(
                        title = "The Ceiling Ladder Incident!",
                        body = "Trying to turn on the upstairs hallway light triggered a spring-loaded vintage wooden ceiling ladder that bonked Zoey on the forehead!",
                        roomTitle = "Upstairs Hallway"
                    ),
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Narrator · CRASH-CLATTER!",
                            badge = "Ceiling Ladder Accident",
                            text = "CLICK—TWANG—CLATTER!! The hallway light does NOT come on. Instead, a spring-loaded hatch bursts open overhead and a vintage wooden ceiling ladder rockets straight down, clipping Zoey right across the forehead!"
                        ),
                        DialogueBeat(
                            speaker = "Zoey",
                            badge = "Upstairs Hallway",
                            text = "\"I was just trying to turn on the hallway light. The house... it hit me.\""
                        ),
                        DialogueBeat(
                            speaker = "Lyra",
                            badge = "Quick Action Needed",
                            text = "Oh honey! Grab the travel pack of tissues out of my coat pocket right there on the lower-right!"
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.WATER_SPLASH)
                )
            }

            ChapterOneActionType.FIND_TISSUES -> {
                val updatedCh1 = ch1.copy(tissuesFound = true)
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "Grabbed the travel pack of tissues from Lyra's coat pocket! Tap Zoey to press them gently to her forehead.",
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Narrator · Travel Pack of Tissues",
                            badge = "First Aid",
                            text = "You pull a clean travel pack of tissues from Lyra's winter coat pocket. Now tap Zoey to press them gently against her forehead."
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            ChapterOneActionType.APPLY_TISSUES -> {
                val updatedCh1 = ch1.copy(
                    tissuesApplied = true,
                    clinicUnlocked = true,
                    chapterCompleted = true,
                    stage = ChapterOneStage.COMPLETE
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "Lyra: \"The Benevolent Overlord is officially on timeout.\" — Dr. Arthur's Clinic is now unlocked!",
                    journal = state.withJournalOnce(
                        title = "Chapter 1 Complete — Head to Dr. Arthur's Clinic",
                        body = "After pressing travel tissues to Zoey's forehead, the realtor directed the family down the hill to Dr. Arthur's local clinic.",
                        roomTitle = "Upstairs Hallway"
                    ),
                    activeOverlay = dialogueOverlay(
                        DialogueBeat(
                            speaker = "Zoey",
                            badge = "Upstairs Hallway",
                            text = "\"Am I going to need stitches? Because if I get a scar, I'm telling everyone at my new school I fought a bear.\""
                        ),
                        DialogueBeat(
                            speaker = "Finn",
                            badge = "Upstairs Hallway",
                            text = "\"A ceiling ladder is practically a bear in Faraday Falls.\""
                        ),
                        DialogueBeat(
                            speaker = "Lyra",
                            badge = "Upstairs Hallway",
                            text = "\"The Benevolent Overlord is officially on timeout.\""
                        ),
                        DialogueBeat(
                            speaker = "Realtor · Local Clinic Unlocked",
                            badge = "Chapter 1 Complete!",
                            text = "Oh dear — let's get that bump checked right away! Dr. Arthur runs the local clinic just down the hill in Faraday Falls. I've marked Dr. Arthur's Clinic on your Valley Map as your next destination!",
                            ctaLabel = "Finish Chapter 1 →",
                            ctaAction = "FINISH_CHAPTER_1"
                        )
                    ),
                    lastSoundEvent = sound(SoundEffectType.VICTORY)
                )
            }
        }
    }

    fun handlePantryAction(
        state: GameUiState,
        action: String,
        sound: (SoundEffectType) -> SoundEvent
    ): GameUiState {
        val ch1 = state.chapterOneState
        return when (action) {
            "ROTATE" -> {
                val nextIdx = (ch1.pantryShelfIndex + 1) % ChapterOneData.pantryShelves.size
                val firstRotate = !ch1.pantryRotated
                val updatedCh1 = ch1.copy(
                    pantryShelfIndex = nextIdx,
                    pantryRotated = true
                ).advanceAtLeast(ChapterOneStage.DINING_ROOM).withManualEntry(
                    id = "m_pantry",
                    room = "Kitchen & Pantry",
                    controlName = "Endless Pantry Track Button",
                    instruction = "Rotates four impossibly deep, softly-lit shelving bays along a hidden track. Shelf Bay #3 holds the Dining Table Brass Override Key."
                )
                val shelf = ChapterOneData.pantryShelves[nextIdx]
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = if (firstRotate) {
                        "Finn: \"Okay, I officially need to see the blueprints for this place...\" — Dining Room unlocked!"
                    } else {
                        "WHIRRR! Rotated to ${shelf.name}."
                    },
                    journal = state.withJournalOnce(
                        title = "The Endless Pantry",
                        body = "Behind a narrow wooden kitchen door runs an impossibly deep, softly-lit motorized pantry carousel! Rotating the shelves unlocked the Dining Room.",
                        roomTitle = "Endless Pantry"
                    ),
                    activeOverlay = if (firstRotate) {
                        dialogueOverlay(
                            DialogueBeat(
                                speaker = "Narrator · Endless Pantry",
                                badge = "Dining Room Unlocked!",
                                text = "WHIRRR-CLACK! The softly-lit pantry shelves glide along an impossibly deep hidden track, rolling fresh rows of preserves, spices, and bulk tins right into reach!"
                            ),
                            DialogueBeat(
                                speaker = "Finn",
                                badge = "Chapter 1 · Endless Pantry",
                                text = "\"Okay, I officially need to see the blueprints for this place. Either the previous owner mastered spatial folding, or he stole half the neighbor's garage.\"",
                                ctaLabel = "Keep Exploring Pantry",
                                ctaAction = "OPEN_PANTRY"
                            )
                        )
                    } else {
                        ActiveOverlay.EndlessPantryModal
                    },
                    lastSoundEvent = sound(if (firstRotate) SoundEffectType.VICTORY else SoundEffectType.CHIME)
                )
            }

            "SPICES" -> {
                val updatedCh1 = ch1.copy(pantrySpicesSpun = true).withManualEntry(
                    id = "m_pantry_spices",
                    room = "Endless Pantry",
                    controlName = "Rotating Spice Carousel",
                    instruction = "Three-tier brass lazy-Susan that whistles a cheerful C-major chord when spun.",
                    category = ManualEntryCategory.OPTIONAL
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "ZING-HUMMM! The brass spice carousel spins effortlessly and whistles a warm C-major chord!",
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            "JARS" -> {
                val updatedCh1 = ch1.copy(pantryJarsExplored = true)
                state.copy(
                    chapterOneState = updatedCh1,
                    storyBannerText = "You inspect jars of pickled spruce tips, 1987 maple syrup, and a sealed hatch marked 'Future Pantry Wing'!",
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            "TAKE_KEY" -> {
                val alreadyHave = ItemId.BRASS_OVERRIDE_KEY in state.inventory || ItemId.BRASS_OVERRIDE_KEY in state.usedItems
                if (alreadyHave) return state
                val updatedCh1 = ch1.withManualEntry(
                    id = "m_brass_key",
                    room = "Endless Pantry",
                    controlName = "Brass Override Key (Bay #3)",
                    instruction = "Tagged 'DINING TABLE RETRIEVAL' — unlocks the seamless dining tabletop vault if dinner vanishes."
                )
                state.copy(
                    chapterOneState = updatedCh1,
                    inventory = state.inventory + ItemId.BRASS_OVERRIDE_KEY,
                    storyBannerText = "Picked up the Brass Override Key from Pantry Shelf Bay #3!",
                    lastSoundEvent = sound(SoundEffectType.VICTORY)
                )
            }

            "GOTO_DINING" -> {
                state.copy(
                    smartHouseState = state.smartHouseState.copy(activeView = SmartHouseView.GREAT_ROOM),
                    activeOverlay = ActiveOverlay.None,
                    storyBannerText = "You step into the Dining Room. Dinnerware sits set upon the round table — and a gleaming Large Red Button catches your eye!",
                    lastSoundEvent = sound(SoundEffectType.CHIME)
                )
            }

            else -> state
        }
    }

    /**
     * Spoiler-free Chapter 1 Story Mode hint & target hotspot (zero premature Fluff/Fuzz references!).
     */
    fun storyHintAndTarget(state: GameUiState): Pair<String, String?> {
        val ch1 = state.chapterOneState
        return when (state.currentRoomId) {
            RoomId.EXTERIOR -> when {
                !ch1.admiredHouse -> "Tap the steaming Heated Driveway in the center-foreground to admire your new home first!" to "ch1_driveway"
                !ch1.metRealtor -> "Greet the Realtor along the left path before heading up to the porch!" to "ch1_realtor"
                else -> "Walk up to the Front Porch Door in the center to head inside!" to "ch1_front_porch"
            }

            RoomId.PORCH -> when {
                !ch1.metRealtor -> "Chat with the Realtor on the left before stepping inside!" to "ch1_porch_realtor"
                else -> "Tap the open Mudroom doorway in the center to head inside!" to "ch1_porch_enter"
            }

            RoomId.MUDROOM -> {
                val mud = state.mudroomState
                val held = mud.trayItems.firstOrNull()
                val nextHidden = MudroomItemId.entries.firstOrNull { it !in mud.collectedItems && it !in mud.placedItems }
                when {
                    held != null -> {
                        val zoneId = when (held.targetZone) {
                            MudroomDropZone.COAT_HOOKS -> "mudroom_zone_hooks"
                            MudroomDropZone.CUBBY_BASKETS -> "mudroom_zone_cubbies"
                            MudroomDropZone.FLOOR_TILES -> "mudroom_zone_floor"
                        }
                        "Place ${held.displayName} onto the ${held.targetZone.label} so the floor is ready for the wash cycle!" to zoneId
                    }
                    nextHidden != null -> "Spot the ${nextHidden.displayName} ${nextHidden.spotHint} and tap to pick it up!" to "mudroom_item_${nextHidden.name.lowercase()}"
                    !mud.systemActivated -> "All 6 items are stowed! Press the Mudroom Floor Switch on the left wall to watch it wash and drain!" to "mudroom_system_button"
                    else -> "Tap the interior doorway on the right to step into the Living Room!" to "mudroom_interior_door"
                }
            }

            RoomId.SMART_HOUSE -> when (state.smartHouseState.activeView) {
                SmartHouseView.LIVING_HEARTH -> when {
                    !ch1.livingAdmired -> "Tap the tall snowy windows on the left to admire the Living Room!" to "ch1_living_windows"
                    !ch1.notebookFound -> "Look closely at the coffee table in the foreground to pick up the previous owner's chaotic Lab Notebook!" to "ch1_lab_notebook"
                    !ch1.fireplaceLit -> "Press the brass Fireplace Button beside the stone hearth!" to "ch1_fireplace_btn"
                    !ch1.overheadLightsOn -> "Flip the Overhead Lights Switch beside the fireplace pillar to test the lights with the hearth!" to "ch1_overhead_lights"
                    !ch1.stealthTvDown -> "Investigate the sectional couch and press its hidden armrest button!" to "ch1_couch"
                    else -> "Try the optional contraptions (telescope, bookshelf, armchair) or switch to the Kitchen!" to null
                }

                SmartHouseView.KITCHEN_PANTRY -> when {
                    !ch1.kitchenCabinetsInspected -> "Inspect the high Upper Cabinets (and try the kitchen faucet or switches for fun!)." to "ch1_upper_cabinets"
                    !ch1.pantryRotated -> "Open the narrow wooden Pantry Door on the left wall to explore the Endless Pantry!" to "ch1_pantry_door"
                    else -> "Switch to the Dining Room (and make sure you grabbed the Brass Key on Pantry Bay #3!)." to null
                }

                SmartHouseView.GREAT_ROOM -> when {
                    !ch1.tableVanished -> "Discover and press the gleaming Large Red Button tucked under the Dining Table rim!" to "ch1_dining_red_button"
                    !ch1.dishesRetrieved -> "Investigate the seamless tabletop (with the Brass Key from Pantry Bay #3) to retrieve dinner!" to "ch1_dining_table"
                    else -> "Climb the staircase on the right to explore the Upstairs Hallway!" to "ch1_staircase"
                }

                SmartHouseView.UPSTAIRS_HALLWAY -> when {
                    !ch1.ladderAccidentTriggered -> "Try the optional upstairs switches along the loft wall, then flip the Hallway Light Switch in the center!" to "ch1_upstairs_light"
                    !ch1.tissuesFound -> "Grab the travel pack of tissues from Lyra's coat pocket on the lower-right!" to "ch1_lyra_tissues"
                    !ch1.tissuesApplied -> "Tap Zoey to gently press the tissues to her forehead!" to "ch1_apply_tissues"
                    else -> "Chapter 1 is complete! Open the Valley Map to see Dr. Arthur's Clinic unlocked!" to null
                }
            }

            else -> "Chapter 1 takes place at the Sterling House! Tap 'Resume Story' on the map anytime to continue." to null
        }
    }
}
