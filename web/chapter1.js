(function (global) {
  const FW = (global.FaradayWeb = global.FaradayWeb || {});

  // Chronological Chapter 1 stages (strictly ordered; prerequisites unlock next stage)
  const CH1_STAGES = [
    'ARRIVAL',
    'MUDROOM',
    'LIVING_ROOM',
    'KITCHEN',
    'PANTRY',
    'DINING_ROOM',
    'UPSTAIRS_HALLWAY',
    'COMPLETE',
  ];

  function createInitialCh1State() {
    return {
      stage: 'ARRIVAL',
      // 1. Arrival
      admiredDriveway: false,
      metRealtor: false,
      // 2. Mudless Mudroom
      realtorMudroomWarned: false,
      mudroomCompleted: false,
      // 3. Living Room
      enteredLivingRoom: false,
      notebookFound: false,
      fireplaceActivated: false,
      overheadLightsOn: false,
      flickerTriggered: false,
      couchInvestigated: false,
      stealthTvDeployed: false,
      stealthTvDiscovered: false,
      optTelescopeUsed: false,
      optBookshelfUsed: false,
      optArmchairUsed: false,
      // 4. Kitchen
      enteredKitchen: false,
      faucetOn: false,
      faucetTested: false,
      upperCabinetsTested: false,
      mysterySwitchesTested: false,
      pantryDoorDiscovered: false,
      // 5. Endless Pantry
      pantryShelfIndex: 0,
      pantryRotated: false,
      pantrySpicesInspected: false,
      pantryJarsInspected: false,
      // 6. Dining Room
      enteredDiningRoom: false,
      diningRedButtonPressed: false,
      diningTableEaten: false,
      diningTableInvestigated: false,
      diningPlatesRetrieved: false,
      // 7. Upstairs Hallway
      climbedStairs: false,
      upstairsSwitchATested: false,
      upstairsSwitchBTested: false,
      ladderIncidentTriggered: false,
      tissuesFound: false,
      tissuesApplied: false,
      clinicUnlocked: false,
      chapterComplete: false,
      // Separate Organized Player Journal (practical instructions & discoveries)
      organizedManual: [], // [{ id, room, controlName, instruction, category: 'practical'|'optional'|'warning' }]
      notebookPage: 0,
    };
  }

  function mergeCh1State(saved) {
    const base = createInitialCh1State();
    if (!saved || typeof saved !== 'object') return base;
    return {
      ...base,
      ...saved,
      organizedManual: Array.isArray(saved.organizedManual) ? saved.organizedManual : [],
      notebookPage: Number.isInteger(saved.notebookPage) ? saved.notebookPage : 0,
    };
  }

  function stageIndex(stage) {
    const idx = CH1_STAGES.indexOf(stage);
    return idx >= 0 ? idx : 0;
  }

  function isStageUnlocked(ch1, targetStage) {
    return stageIndex(ch1.stage) >= stageIndex(targetStage);
  }

  function addOrganizedEntry(ch1, entry) {
    if (!ch1.organizedManual.some((e) => e.id === entry.id)) {
      ch1.organizedManual.push(entry);
    }
  }

  function getCh1Objective(ch1) {
    if (ch1.chapterComplete || ch1.stage === 'COMPLETE') {
      return {
        stepLabel: 'Chapter 1 Complete',
        text: "Dr. Arthur's Clinic is unlocked on the Valley Map! (Chapter 2 coming soon.)",
        locationHint: 'WORLD_MAP',
      };
    }
    switch (ch1.stage) {
      case 'ARRIVAL':
        if (!ch1.admiredDriveway) {
          return { stepLabel: '1 / 7 • Arrival', text: 'Admire the heated driveway and twin-turret house, then meet the realtor out front.' };
        }
        if (!ch1.metRealtor) {
          return { stepLabel: '1 / 7 • Arrival', text: 'Talk to the nervous realtor waiting by the front walkway.' };
        }
        return { stepLabel: '1 / 7 • Arrival', text: 'Head up the front porch and step inside the mudroom.' };

      case 'MUDROOM':
        return {
          stepLabel: '2 / 7 • Mudless Mudroom',
          text: 'Collect & put away all 6 winter items (coats, mittens/scarf, boots), then activate the self-cleaning floor panel.',
        };

      case 'LIVING_ROOM': {
        const remaining = [];
        if (!ch1.notebookFound) remaining.push('locate the Instruction Notebook');
        if (!ch1.flickerTriggered) {
          if (!ch1.fireplaceActivated && !ch1.overheadLightsOn) remaining.push('activate the fireplace & overhead lights');
          else if (!ch1.fireplaceActivated) remaining.push('activate the fireplace button');
          else remaining.push('activate the overhead lights');
        }
        if (!ch1.stealthTvDiscovered) {
          remaining.push(ch1.couchInvestigated ? 'press the hidden couch armrest button' : 'investigate the sectional couch');
        }
        return {
          stepLabel: '3 / 7 • Living Room',
          text: remaining.length
            ? `Living Room: ${remaining.join(', ')}. (Optional contraptions also await!)`
            : 'Living Room mastered! Head into the Kitchen.',
        };
      }

      case 'KITCHEN':
        if (!ch1.upperCabinetsTested) {
          return {
            stepLabel: '4 / 7 • Kitchen',
            text: 'Investigate the kitchen switches, upper cabinets, and faucet (optional), then find the pantry door.',
          };
        }
        return {
          stepLabel: '4 / 7 • Kitchen',
          text: 'Open the narrow wooden pantry door beside the refrigerator!',
        };

      case 'PANTRY':
        if (!ch1.pantryRotated) {
          return {
            stepLabel: '5 / 7 • Endless Pantry',
            text: 'Press the side button inside the impossibly deep pantry to rotate the shelves!',
          };
        }
        return {
          stepLabel: '5 / 7 • Endless Pantry',
          text: 'Explore the rotating jars & spice carousel (optional), then step into the Dining Room.',
        };

      case 'DINING_ROOM':
        if (!ch1.diningTableEaten) {
          return {
            stepLabel: '6 / 7 • Dining Room',
            text: 'Investigate the grand dining table and press the large red button.',
          };
        }
        if (!ch1.diningTableInvestigated) {
          return {
            stepLabel: '6 / 7 • Dining Room',
            text: 'Investigate the seamless dining table pedestal to figure out how to retrieve the dishes!',
          };
        }
        return {
          stepLabel: '6 / 7 • Dining Room',
          text: 'Head up the main staircase to explore the Upstairs Hallway!',
        };

      case 'UPSTAIRS_HALLWAY':
        if (!ch1.ladderIncidentTriggered) {
          return {
            stepLabel: '7 / 7 • Upstairs Hallway',
            text: 'Experiment with the upstairs landing switches and try turning on the hallway light.',
          };
        }
        if (!ch1.tissuesFound) {
          return {
            stepLabel: '7 / 7 • Upstairs Hallway',
            text: "Grab the travel pack of tissues from Lyra's coat pocket to help Zoey!",
          };
        }
        if (!ch1.tissuesApplied) {
          return {
            stepLabel: '7 / 7 • Upstairs Hallway',
            text: "Press the folded tissues gently against Zoey's forehead.",
          };
        }
        return {
          stepLabel: 'Chapter 1 Complete',
          text: "Dr. Arthur's Local Clinic is unlocked on the Valley Map!",
        };

      default:
        return { stepLabel: 'Chapter 1', text: 'Explore the Sterling Smart House!' };
    }
  }

  // ==================== STORY MODE HOTSPOTS PER ROOM/VIEW ====================
  function getStoryModeHotspots(roomId, smartHouseView, ch1, viewingExterior) {
    if (viewingExterior) return null;

    if (roomId === 'EXTERIOR') {
      const spots = [
        {
          id: 'ch1_heated_driveway',
          label: ch1.admiredDriveway ? 'Steaming Heated Driveway ✓' : 'Admire Heated Driveway',
          x: 0.58, y: 0.89, w: 0.40, h: 0.16,
          kind: 'CH1_ACTION', ch1Action: 'ADMIRE_DRIVEWAY',
        },
        {
          id: 'ch1_realtor_arrival',
          label: ch1.metRealtor ? 'Talk to Realtor Again' : 'Meet the Realtor',
          x: 0.25, y: 0.78, w: 0.18, h: 0.18,
          kind: 'CH1_ACTION', ch1Action: 'MEET_REALTOR',
          badgeType: ch1.metRealtor ? 'done' : 'required',
        },
        {
          id: 'ch1_exterior_porch',
          label: ch1.metRealtor ? 'Front Porch & Door' : 'Front Porch (Meet Realtor First)',
          x: 0.445, y: 0.635, w: 0.20, h: 0.25,
          kind: 'CH1_ACTION', ch1Action: 'GOTO_PORCH',
          isDoorLike: ch1.metRealtor,
        },
      ];
      return spots;
    }

    if (roomId === 'PORCH') {
      return [
        {
          id: 'ch1_porch_realtor',
          label: ch1.metRealtor ? 'Realtor by Porch Chair' : 'Meet the Realtor',
          x: 0.245, y: 0.69, w: 0.20, h: 0.34,
          kind: 'CH1_ACTION', ch1Action: 'MEET_REALTOR',
          badgeType: ch1.metRealtor ? 'done' : 'required',
        },
        {
          id: 'porch_open_doorway',
          label: 'Step Into Mudless Mudroom',
          x: 0.53, y: 0.50, w: 0.23, h: 0.68,
          kind: 'CH1_ACTION', ch1Action: 'ENTER_MUDROOM',
          isDoorLike: true,
        },
      ];
    }

    if (roomId === 'MUDROOM') {
      return null; // Reuse existing mudroom hotspots + items directly!
    }

    if (roomId === 'SMART_HOUSE') {
      if (smartHouseView === 'LIVING_HEARTH') {
        const spots = [
          {
            id: 'ch1_christmas_window',
            label: 'Towering Snowy Windows',
            x: 0.12, y: 0.40, w: 0.20, h: 0.44,
            kind: 'CH1_ACTION', ch1Action: 'ADMIRE_LIVING_WINDOWS',
          },
          {
            id: 'ch1_notebook_coffee_table',
            label: ch1.notebookFound ? 'Open Lab Notebook' : 'Tattered Lab Notebook',
            x: 0.56, y: 0.79, w: 0.16, h: 0.11,
            kind: 'CH1_ACTION', ch1Action: 'FIND_NOTEBOOK',
            badgeType: ch1.notebookFound ? 'done' : 'required',
          },
          {
            id: 'ch1_fireplace_btn',
            label: ch1.fireplaceActivated ? 'Fireplace Switch (On)' : 'Fireplace Button',
            x: 0.58, y: 0.62, w: 0.17, h: 0.18,
            kind: 'CH1_ACTION', ch1Action: 'TOGGLE_FIREPLACE',
            badgeType: ch1.fireplaceActivated ? 'done' : 'required',
          },
          {
            id: 'ch1_overhead_lights_btn',
            label: ch1.overheadLightsOn ? 'Overhead Lights Bank (On)' : 'Overhead Lights Switch',
            x: 0.382, y: 0.585, w: 0.09, h: 0.14,
            kind: 'CH1_ACTION', ch1Action: 'TOGGLE_OVERHEAD_LIGHTS',
            badgeType: ch1.overheadLightsOn ? 'done' : 'required',
          },
          {
            id: 'ch1_living_couch',
            label: ch1.couchInvestigated
              ? (ch1.stealthTvDeployed ? 'Retract Stealth TV (Armrest)' : 'Armrest Stealth TV Button')
              : 'Investigate Couch',
            x: 0.25, y: 0.80, w: 0.34, h: 0.18,
            kind: 'CH1_ACTION',
            ch1Action: ch1.couchInvestigated ? 'TOGGLE_STEALTH_TV' : 'INVESTIGATE_COUCH',
            badgeType: ch1.stealthTvDiscovered ? 'done' : 'required',
          },
          // 3 Optional Spectacular / Humorous Household Contraptions
          {
            id: 'ch1_opt_telescope',
            label: ch1.optTelescopeUsed ? 'Star-Projector Telescope ★' : 'Brass Window Telescope',
            x: 0.23, y: 0.65, w: 0.09, h: 0.11,
            kind: 'CH1_ACTION', ch1Action: 'OPT_TELESCOPE',
            badgeType: 'optional',
          },
          {
            id: 'ch1_opt_bookshelf',
            label: ch1.optBookshelfUsed ? 'Dewey-Decimal Lever ★' : 'Bookshelf Brass Lever',
            x: 0.74, y: 0.57, w: 0.14, h: 0.18,
            kind: 'CH1_ACTION', ch1Action: 'OPT_BOOKSHELF',
            badgeType: 'optional',
          },
          {
            id: 'ch1_opt_armchair',
            label: ch1.optArmchairUsed ? 'Pneumatic Cozy Chair ★' : 'Armchair Copper Stud',
            x: 0.74, y: 0.77, w: 0.15, h: 0.16,
            kind: 'CH1_ACTION', ch1Action: 'OPT_ARMCHAIR',
            badgeType: 'optional',
          },
        ];

        if (isStageUnlocked(ch1, 'UPSTAIRS_HALLWAY')) {
          spots.push({
            id: 'ch1_staircase_up',
            label: 'Climb Stairs to Upstairs Hallway',
            x: 0.935, y: 0.64, w: 0.12, h: 0.34,
            kind: 'CH1_ACTION', ch1Action: 'CLIMB_STAIRS',
            isDoorLike: true,
          });
        }
        return spots;
      }

      if (smartHouseView === 'KITCHEN_PANTRY') {
        const spots = [
          {
            id: 'ch1_kitchen_faucet',
            label: ch1.faucetOn ? 'Kitchen Faucet (Running)' : 'Test Kitchen Faucet',
            x: 0.735, y: 0.58, w: 0.11, h: 0.14,
            kind: 'CH1_ACTION', ch1Action: 'TOGGLE_FAUCET',
            badgeType: 'optional',
          },
          {
            id: 'ch1_kitchen_upper_cabinets',
            label: ch1.upperCabinetsTested ? 'Upper Cabinets ✓' : 'Inspect Upper Cabinets',
            x: 0.405, y: 0.42, w: 0.12, h: 0.18,
            kind: 'CH1_ACTION', ch1Action: 'INSPECT_UPPER_CABINETS',
            badgeType: ch1.upperCabinetsTested ? 'done' : 'required',
          },
          {
            id: 'ch1_kitchen_mystery_switches',
            label: ch1.mysterySwitchesTested ? 'Kitchen Island Smart Panel ★' : 'Kitchen Island Smart Panel',
            x: 0.395, y: 0.79, w: 0.10, h: 0.14,
            kind: 'CH1_ACTION', ch1Action: 'TEST_MYSTERY_SWITCHES',
            badgeType: 'optional',
          },
          {
            id: 'ch1_pantry_door',
            label: ch1.pantryDoorDiscovered ? 'Enter Endless Pantry' : 'Narrow Wooden Pantry Door',
            x: 0.17, y: 0.56, w: 0.14, h: 0.44,
            kind: 'CH1_ACTION', ch1Action: 'OPEN_ENDLESS_PANTRY',
            isDoorLike: true,
          },
        ];
        if (isStageUnlocked(ch1, 'DINING_ROOM')) {
          spots.push({
            id: 'ch1_to_dining_nook',
            label: 'Step into Dining Room',
            x: 0.92, y: 0.62, w: 0.14, h: 0.34,
            kind: 'CH1_ACTION', ch1Action: 'ENTER_DINING_ROOM',
            isDoorLike: true,
          });
        }
        return spots;
      }

      if (smartHouseView === 'GREAT_ROOM') {
        const spots = [
          {
            id: 'ch1_dining_red_button',
            label: ch1.diningTableEaten ? 'Large Red Button (Activated)' : 'Large Red Button',
            x: 0.55, y: 0.725, w: 0.12, h: 0.10,
            kind: 'CH1_ACTION', ch1Action: 'PRESS_DINING_RED_BUTTON',
            badgeType: ch1.diningTableEaten ? 'done' : 'required',
          },
          {
            id: 'ch1_dining_table_surface',
            label: ch1.diningPlatesRetrieved
              ? 'Dining Table (Plates Returned ✓)'
              : ch1.diningTableEaten
              ? 'Investigate Seamless Tabletop'
              : 'Set Dining Table',
            x: 0.55, y: 0.615, w: 0.22, h: 0.09,
            kind: 'CH1_ACTION', ch1Action: 'INVESTIGATE_DINING_TABLE',
            badgeType: ch1.diningTableEaten && !ch1.diningTableInvestigated ? 'required' : 'optional',
          },
        ];
        if (isStageUnlocked(ch1, 'UPSTAIRS_HALLWAY')) {
          spots.push({
            id: 'ch1_dining_staircase',
            label: 'Head to Upstairs Hallway →',
            x: 0.87, y: 0.74, w: 0.20, h: 0.28,
            kind: 'CH1_ACTION', ch1Action: 'CLIMB_STAIRS',
            isDoorLike: true,
          });
        }
        return spots;
      }

      if (smartHouseView === 'UPSTAIRS_HALLWAY') {
        const spots = [
          {
            id: 'ch1_upstairs_switch_a',
            label: ch1.upstairsSwitchATested ? 'Linen Closet Chime ★' : 'Brass Switch #1',
            x: 0.43, y: 0.33, w: 0.12, h: 0.14,
            kind: 'CH1_ACTION', ch1Action: 'UPSTAIRS_SWITCH_A',
            badgeType: 'optional',
          },
          {
            id: 'ch1_upstairs_switch_b',
            label: ch1.upstairsSwitchBTested ? 'Attic Breeze Fan ★' : 'Brass Switch #2',
            x: 0.74, y: 0.33, w: 0.12, h: 0.14,
            kind: 'CH1_ACTION', ch1Action: 'UPSTAIRS_SWITCH_B',
            badgeType: 'optional',
          },
          {
            id: 'ch1_upstairs_ladder_switch',
            label: ch1.ladderIncidentTriggered ? 'Unlabeled Switch (Ceiling Ladder!)' : 'Hallway Light Switch',
            x: 0.585, y: 0.33, w: 0.13, h: 0.14,
            kind: 'CH1_ACTION', ch1Action: 'UPSTAIRS_HALLWAY_LIGHT',
            badgeType: ch1.ladderIncidentTriggered ? 'done' : 'required',
          },
        ];

        if (ch1.ladderIncidentTriggered && !ch1.tissuesFound) {
          spots.push({
            id: 'ch1_travel_tissues',
            label: "Lyra's Coat Pocket (Travel Tissues)",
            x: 0.74, y: 0.76, w: 0.16, h: 0.16,
            kind: 'CH1_ACTION', ch1Action: 'FIND_TISSUES',
            badgeType: 'required',
          });
        }
        if (ch1.ladderIncidentTriggered && ch1.tissuesFound && !ch1.tissuesApplied) {
          spots.push({
            id: 'ch1_help_zoey',
            label: "Press Tissues to Zoey's Forehead",
            x: 0.54, y: 0.64, w: 0.20, h: 0.18,
            kind: 'CH1_ACTION', ch1Action: 'APPLY_TISSUES',
            badgeType: 'required',
          });
        }
        return spots;
      }
    }

    return null;
  }

  // ==================== CHAOTIC SCIENTIST'S LAB NOTEBOOK MODAL ====================
  const NOTEBOOK_PAGES = [
    {
      tab: 'p. 03 • Entry',
      heading: 'HYDRAULIC THRESHOLD & ENTRYWAY',
      formula: 'Q_wash = 4.2 L/s · ΔP(tile) − μ_mud²  [NO! too splashy → 1.8 L/s]',
      crossedOut: '<s>Sub-floor soap foam jets — DO NOT RUN WITH CATS</s>',
      numbers: '04 · 19 · 88.2 kPa · ??',
      diagramSvg: `
        <svg viewBox="0 0 260 110" class="lab-sketch-svg" aria-hidden="true">
          <rect x="14" y="18" width="90" height="62" rx="4" fill="none" stroke="#3b2615" stroke-width="1.6" stroke-dasharray="4 3"/>
          <text x="24" y="38" font-size="9" fill="#3b2615" font-family="monospace">MUDROOM BAY</text>
          <path d="M22 65 Q42 54 62 65 T98 65" fill="none" stroke="#1d6fa5" stroke-width="2"/>
          <path d="M108 48 L156 48" stroke="#8b2e1b" stroke-width="1.8" marker-end="url(#arr)"/>
          <circle cx="195" cy="48" r="24" fill="none" stroke="#3b2615" stroke-width="1.6"/>
          <text x="176" y="45" font-size="8" fill="#3b2615" font-family="monospace">GRATE #2</text>
          <text x="178" y="57" font-size="8" fill="#8b2e1b" font-family="monospace">4.2 → 1.8</text>
          <path d="M18 95 C 70 86, 150 105, 240 88" fill="none" stroke="#6b4a2b" stroke-width="1.2" stroke-dasharray="2 3"/>
          <text x="128" y="25" font-size="9" fill="#8b2e1b" font-style="italic">← stow boots FIRST!</text>
        </svg>`,
      doodle: 'Margin doodle: tiny rubber boot floating on a wave with "???" arrows.',
      buriedHint: 'Buried Note: Wall panel washes tiles automatically once coats, mittens, and boots are cleared onto hooks/cubbies/sensors.',
    },
    {
      tab: 'p. 11 • Hearth & TV',
      heading: 'IGNITION, LOAD DIP & STEALTH DISPLAY',
      formula: 'I_hearth(0.5s) + Σ(Lights) → ΔV_dip ≈ -14% (0.8s!)  // bedrock coupling??',
      crossedOut: '<s>Wire mantel winch to doorbell</s> → moved to COUCH SEAM MICRO-SWITCH!',
      numbers: '7.34 Hz · 120V · #4-B · (check basement later)',
      diagramSvg: `
        <svg viewBox="0 0 260 110" class="lab-sketch-svg" aria-hidden="true">
          <rect x="20" y="14" width="66" height="42" rx="3" fill="none" stroke="#3b2615" stroke-width="1.7"/>
          <text x="27" y="38" font-size="8.5" fill="#3b2615" font-family="monospace">CEILING TV</text>
          <path d="M53 56 L53 84" stroke="#8b2e1b" stroke-width="1.8" stroke-dasharray="3 2"/>
          <polygon points="48,80 58,80 53,89" fill="#8b2e1b"/>
          <path d="M88 35 C 122 20, 128 74, 162 66" fill="none" stroke="#3b2615" stroke-width="1.4"/>
          <rect x="164" y="52" width="76" height="32" rx="8" fill="none" stroke="#3b2615" stroke-width="1.6"/>
          <text x="172" y="71" font-size="8.5" fill="#3b2615" font-family="monospace">COUCH SEAM</text>
          <circle cx="226" cy="59" r="5" fill="#d97706" stroke="#3b2615" stroke-width="1.2"/>
          <text x="112" y="96" font-size="8.5" fill="#8b2e1b" font-style="italic">hearth + lights = brief dramatic flicker</text>
        </svg>`,
      doodle: 'Scribbled flame icon next to a tiny eyebrow-raising stick figure labeled "0.5s WHOOSH!"',
      buriedHint: 'Buried Note: Hearth switch + overhead bank ignite instantaneously (brief 1-beat dim is expected). Hidden TV actuator sits in the couch armrest seam!',
    },
    {
      tab: 'p. 17 • Pantry & Table',
      heading: 'SPATIAL RACK & DINING PEDESTAL',
      formula: 'L_pantry(ext) = 1.4m  ≠  L_pantry(int) = ∞??  [dry-cleaner gear ratio 14:3]',
      crossedOut: '<s>Label red dining button "CAUTION: TABLE EATS PLATES"</s> (ran out of brass tape)',
      numbers: '33.3 rpm · Shelf #3 · KEY · 9:15',
      diagramSvg: `
        <svg viewBox="0 0 260 110" class="lab-sketch-svg" aria-hidden="true">
          <ellipse cx="64" cy="48" rx="44" ry="20" fill="none" stroke="#3b2615" stroke-width="1.6" stroke-dasharray="4 2"/>
          <text x="34" y="51" font-size="8" fill="#3b2615" font-family="monospace">PANTRY LOOP</text>
          <path d="M110 48 L148 48" stroke="#3b2615" stroke-width="1.5"/>
          <rect x="152" y="26" width="88" height="14" rx="2" fill="none" stroke="#3b2615" stroke-width="1.7"/>
          <rect x="180" y="40" width="32" height="44" fill="none" stroke="#3b2615" stroke-width="1.7"/>
          <circle cx="196" cy="62" r="7" fill="#dc2626" stroke="#3b2615" stroke-width="1.2"/>
          <text x="155" y="100" font-size="8.5" fill="#8b2e1b" font-style="italic">RED BTN = files dishes into pedestal!</text>
        </svg>`,
      doodle: 'Sketch of a smiling dinner plate vanishing down a chute with arrows pointing back to Pantry Shelf #3.',
      buriedHint: 'Buried Note: Pantry side-button rotates the deep dry-cleaner rack (Brass Override Key rides on shelf #3). Dining table red button files dishes into the pedestal—retrieve via Smart-House Reset Order: 1. Mudroom Wash → 2. Instant Hearth → 3. Stealth TV → 4. Rotating Pantry.',
    },
    {
      tab: 'p. 29 • Back Margin',
      heading: 'UNLABELED HALLWAY & TORN WARNING',
      formula: 'τ_spring = 84 N·m  // attic hatch release wired NEXT TO upstairs lamp!!',
      crossedOut: '<s>Move hallway lamp switch 18 inches left BEFORE Tuesday</s>  (forgot!)',
      numbers: '!! DO NOT PULL !! · #00 · 15 min → Clinic',
      diagramSvg: `
        <svg viewBox="0 0 260 110" class="lab-sketch-svg" aria-hidden="true">
          <line x1="20" y1="22" x2="240" y2="22" stroke="#3b2615" stroke-width="2"/>
          <rect x="92" y="18" width="66" height="8" fill="#6b4a2b"/>
          <line x1="106" y1="26" x2="90" y2="96" stroke="#3b2615" stroke-width="2.2"/>
          <line x1="142" y1="26" x2="126" y2="96" stroke="#3b2615" stroke-width="2.2"/>
          <line x1="102" y1="42" x2="138" y2="42" stroke="#3b2615" stroke-width="1.8"/>
          <line x1="98" y1="60" x2="134" y2="60" stroke="#3b2615" stroke-width="1.8"/>
          <line x1="94" y1="78" x2="130" y2="78" stroke="#3b2615" stroke-width="1.8"/>
          <text x="154" y="54" font-size="9" fill="#991b1b" font-weight="bold">← HEAVY WOOD</text>
          <text x="154" y="68" font-size="8.5" fill="#991b1b">LADDER! (unlabeled!)</text>
        </svg>`,
      doodle: 'Triple-underlined torn margin note: "Never clean the ████████████" — scribbled out so hard the pen tore right through the page!',
      buriedHint: 'Buried Warning: The unlabeled brass switch on the upstairs hallway wall is NOT the light—it releases the spring-loaded vintage ceiling ladder!',
    },
  ];

  function renderLabNotebookModalHtml(ch1) {
    const idx = Math.max(0, Math.min(NOTEBOOK_PAGES.length - 1, ch1.notebookPage || 0));
    const page = NOTEBOOK_PAGES[idx];
    return `
      <div class="modal-header">
        <div>
          <h2 class="modal-title">📓 Tattered Scientist's Lab Notebook</h2>
          <p class="modal-subtitle">Erratic arrows, crossed-out math, and buried household clues left by the previous owner</p>
        </div>
        <button type="button" class="modal-close" data-action="close-modal" aria-label="Close">✕</button>
      </div>
      <div class="notebook-tab-strip" role="tablist">
        ${NOTEBOOK_PAGES.map(
          (p, i) => `
            <button type="button" class="notebook-tab-btn ${i === idx ? 'active' : ''}" data-ch1-notebook-page="${i}" role="tab" aria-selected="${i === idx}">
              ${p.tab}
            </button>`
        ).join('')}
      </div>
      <div class="lab-notebook-paper">
        <div class="lab-paper-margin-nums">${page.numbers}</div>
        <div class="lab-paper-heading">${page.heading}</div>
        <div class="lab-paper-formula">${page.formula}</div>
        <div class="lab-paper-crossed">${page.crossedOut}</div>
        <div class="lab-paper-diagram">${page.diagramSvg}</div>
        <div class="lab-paper-doodle">✏️ ${page.doodle}</div>
        <div class="lab-paper-hint">
          <strong>🔎 Buried Practical Clue:</strong> ${page.buriedHint}
        </div>
      </div>
      <div class="title-row">
        <button type="button" class="btn-secondary" data-ch1-open-journal="manual">📋 Open Organized Journal</button>
        <button type="button" class="btn-primary" data-action="close-modal">Close Notebook</button>
      </div>
    `;
  }

  // ==================== ENDLESS PANTRY INTERACTIVE MODAL ====================
  const PANTRY_SHELVES = [
    {
      name: 'Bay 1 • Alpine Preserves & Bulk Dry Goods',
      items: ['Wildflower Honey', 'Oatmeal Jars', 'Dried Cherries', 'Cinnamon Bark', 'Maple Tins'],
      desc: 'Warmly lit cedar shelves glide forward on a whisper-quiet overhead rail like an endless dry-cleaner’s rack.',
    },
    {
      name: 'Bay 2 • Rotating Spice Carousel',
      items: ['Star Anise', 'Cardamom', 'Smoked Paprika', 'Alpine Thyme', 'Vanilla Beans'],
      desc: 'A concentric brass spice turntable clicks neatly into reach—releasing the cozy scent of winter baking.',
    },
    {
      name: 'Bay 3 • Curiosities & Shelf #3 Hook',
      items: ['Pickled Pinecones?', 'Emergency Cocoa', 'Brass Override Key', 'Lab Labels', 'Tea Tins'],
      desc: 'Deep past where the kitchen wall should have ended, a gleaming Brass Override Key glints right beside the cocoa tins!',
    },
    {
      name: 'Bay 4 • Deep Spatial Annex (More Puzzles Later!)',
      items: ['Labeled "Do Not Shake"', 'Copper Funnel', 'Blueprints Tube (Locked)', 'Winter Jam', 'Apron'],
      desc: 'The shelves keep humming back into impossible depths—more mysterious pantry contraptions clearly await future chapters!',
    },
  ];

  function renderEndlessPantryModalHtml(state) {
    const ch1 = state.ch1;
    const shelfIdx = (ch1.pantryShelfIndex || 0) % PANTRY_SHELVES.length;
    const shelf = PANTRY_SHELVES[shelfIdx];
    const hasKey = state.inventory.includes('BRASS_OVERRIDE_KEY') || state.usedItems.includes('BRASS_OVERRIDE_KEY');
    return `
      <div class="modal-header">
        <div>
          <h2 class="modal-title">🚪 The Endless Rotating Pantry</h2>
          <p class="modal-subtitle">Impossibly deep softly-lit shelves humming on a dry-cleaner's track</p>
        </div>
        <button type="button" class="modal-close" data-action="close-modal" aria-label="Close">✕</button>
      </div>
      <div class="pantry-rack-card">
        <div class="pantry-bay-badge">Rack Position ${shelfIdx + 1} / ${PANTRY_SHELVES.length}</div>
        <div class="pantry-bay-title">${shelf.name}</div>
        <div class="pantry-jars-row">
          ${shelf.items.map((label) => `<span class="pantry-jar-chip">${label}</span>`).join('')}
        </div>
        <p class="pantry-bay-desc">${shelf.desc}</p>
      </div>
      <div class="pantry-actions-grid">
        <button type="button" class="btn-primary" data-ch1-pantry-action="rotate">
          ⚙️ Press Button to Rotate Shelves
        </button>
        <button type="button" class="btn-secondary" data-ch1-pantry-action="spices">
          🌿 Spin Rotating Spice Carousel ${ch1.pantrySpicesInspected ? '✓' : ''}
        </button>
        <button type="button" class="btn-secondary" data-ch1-pantry-action="jars">
          🫙 Inspect Jars & Ingredients ${ch1.pantryJarsInspected ? '✓' : ''}
        </button>
        ${
          shelfIdx === 2 && !hasKey
            ? `<button type="button" class="btn-accent-green" data-ch1-pantry-action="take-key">🗝️ Take Brass Override Key (Shelf #3)</button>`
            : `<button type="button" class="btn-accent-green" data-ch1-pantry-action="to-dining" ${
                !ch1.pantryRotated ? 'disabled style="opacity:0.5;cursor:not-allowed"' : ''
              }>🍽️ Head to Dining Room ▸</button>`
        }
      </div>
      ${
        !ch1.pantryRotated
          ? `<p class="modal-subtitle" style="text-align:center">Press the Rotate Shelves button to see how deep this pantry really goes!</p>`
          : `<p class="modal-subtitle" style="text-align:center">Optional: explore jars & spices, or head into the Dining Room! (Additional pantry puzzles will be developed later.)</p>`
      }
    `;
  }

  // ==================== CHAPTER 1 COMPLETE MODAL ====================
  function renderChapterOneCompleteModalHtml(ch1) {
    const optCount = [
      ch1.optTelescopeUsed,
      ch1.optBookshelfUsed,
      ch1.optArmchairUsed,
      ch1.faucetTested,
      ch1.mysterySwitchesTested,
      ch1.pantrySpicesInspected,
      ch1.upstairsSwitchATested,
      ch1.upstairsSwitchBTested,
    ].filter(Boolean).length;

    return `
      <div class="modal-header">
        <div>
          <h2 class="modal-title">✨ Chapter 1 Complete!</h2>
          <p class="modal-subtitle">Chapter 1: The House That Ate Dinner</p>
        </div>
        <button type="button" class="modal-close" data-action="close-modal" aria-label="Close">✕</button>
      </div>
      <div class="parchment-note">
        The Benevolent Overlord is officially on timeout! With a folded travel tissue pressed firmly to Zoey's brave forehead, the Sterlings follow the pale realtor's taillights fifteen minutes across town toward <strong>Dr. Arthur's Local Clinic</strong>.
        <br><br>
        <strong>Next Story Destination Unlocked:</strong> Dr. Arthur's Clinic Cottage (Chapter 2 will continue from here!)
      </div>
      <div class="ch1-complete-stats">
        <span>📋 Practical Notes Learned: <strong>${ch1.organizedManual.length}</strong></span>
        <span>🔬 Optional Contraptions Tested: <strong>${optCount} / 8</strong></span>
      </div>
      <div class="title-row">
        <button type="button" class="btn-primary" data-ch1-complete-action="map">🗺️ View Clinic on Map</button>
        <button type="button" class="btn-accent-green" data-ch1-complete-action="free-explore">🏘️ Free Exploration</button>
      </div>
      <button type="button" class="btn-secondary" data-action="close-modal">Keep Exploring the House</button>
    `;
  }

  // ==================== LIVING ROOM / DINING / HALLWAY OVERLAY VISUALS ====================
  function renderCh1ScenePropsOverlayHtml(state) {
    if (state.gameMode !== 'STORY' || state.screen !== 'PLAYING' || state.viewingExterior) return '';
    const ch1 = state.ch1;
    if (state.roomId !== 'SMART_HOUSE') return '';

    if (state.smartHouseView === 'LIVING_HEARTH') {
      const parts = [];
      // Subtle glowing open notebook glint on coffee table before pickup
      if (!ch1.notebookFound) {
        parts.push(`<div class="ch1-notebook-beacon" style="left:56%;top:79%" aria-hidden="true">📓</div>`);
      }
      // Animated Stealth TV gliding down over the stone fireplace mantel!
      if (ch1.stealthTvDeployed) {
        parts.push(`
          <div class="ch1-stealth-tv is-deployed" style="left:58%;top:40%" aria-hidden="true">
            <div class="ch1-stealth-tv-arm"></div>
            <div class="ch1-stealth-tv-screen">
              <div class="ch1-stealth-tv-glow">FARADAY FALLS • STEALTH TV</div>
              <div class="ch1-stealth-tv-sub">Motorized Mantel Actuator Engaged</div>
            </div>
          </div>
        `);
      }
      // Optional Constellation Telescope ceiling dome projection
      if (ch1.optTelescopeUsed) {
        parts.push(`<div class="ch1-constellation-dome" aria-hidden="true">✦  ★  ✧   ✦   ★  ✧</div>`);
      }
      return parts.join('');
    }

    if (state.smartHouseView === 'KITCHEN_PANTRY') {
      if (ch1.faucetOn) {
        return `<div class="ch1-faucet-stream" style="left:73.5%;top:57.5%" aria-hidden="true"></div>`;
      }
      return '';
    }

    if (state.smartHouseView === 'GREAT_ROOM') {
      const cls = ch1.diningPlatesRetrieved
        ? 'is-restored'
        : ch1.diningTableEaten
        ? 'is-eaten'
        : 'is-set';
      return `
        <div class="ch1-dining-stage ${cls}" style="left:55%;top:64.5%" aria-hidden="true">
          <div class="ch1-dining-plates">
            <span class="ch1-plate">🍽️</span>
            <span class="ch1-plate">🥛</span>
            <span class="ch1-plate">🍽️</span>
            <span class="ch1-plate">🍴</span>
          </div>
          <div class="ch1-dining-lid"></div>
          <div class="ch1-red-btn-visual ${ch1.diningTableEaten ? 'is-pressed' : ''}"></div>
        </div>
      `;
    }

    if (state.smartHouseView === 'UPSTAIRS_HALLWAY') {
      return `
        <div class="ch1-upstairs-banner" aria-hidden="true">Upstairs Landing &amp; Hallway Switches</div>
        <div class="ch1-switch-plate" style="left:43%;top:33%" aria-hidden="true"><span>1</span></div>
        <div class="ch1-switch-plate is-unlabeled" style="left:58.5%;top:33%" aria-hidden="true"><span>?</span></div>
        <div class="ch1-switch-plate" style="left:74%;top:33%" aria-hidden="true"><span>2</span></div>
        ${
          ch1.ladderIncidentTriggered
            ? `<div class="ch1-ceiling-ladder" style="left:58.5%" aria-hidden="true">
                 <div class="ch1-hatch-frame"></div>
                 <div class="ch1-ladder-rails">
                   <div class="ch1-ladder-rung"></div>
                   <div class="ch1-ladder-rung"></div>
                   <div class="ch1-ladder-rung"></div>
                   <div class="ch1-ladder-rung"></div>
                   <div class="ch1-ladder-rung"></div>
                   <div class="ch1-ladder-rung"></div>
                 </div>
               </div>`
            : ''
        }
        ${
          ch1.ladderIncidentTriggered && !ch1.tissuesFound
            ? `<div class="ch1-tissue-beacon" style="left:74%;top:76%" aria-hidden="true">🧻</div>`
            : ''
        }
      `;
    }

    return '';
  }

  FW.chapter1 = {
    CH1_STAGES,
    NOTEBOOK_PAGES,
    PANTRY_SHELVES,
    createInitialCh1State,
    mergeCh1State,
    stageIndex,
    isStageUnlocked,
    addOrganizedEntry,
    getCh1Objective,
    getStoryModeHotspots,
    renderLabNotebookModalHtml,
    renderEndlessPantryModalHtml,
    renderChapterOneCompleteModalHtml,
    renderCh1ScenePropsOverlayHtml,
  };
})(window);
