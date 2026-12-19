(function (global) {
  const FW = global.FaradayWeb;
  if (!FW || !FW.data || !FW.soundFx || !FW.effects || !FW.whistlestop || !FW.puzzles) {
    const root = document.getElementById('app');
    if (root) {
      root.innerHTML =
        '<div class="boot-splash"><p style="padding:20px;text-align:center">Could not load Faraday Falls scripts. Make sure the <code>web/</code> folder is kept next to <code>index.html</code>.</p></div>';
    }
    return;
  }

  const {
    BOOK_CHAPTERS,
    CHOICES,
    GROCERY_AISLES,
    ITEMS,
    MUDROOM_ITEMS,
    MUDROOM_ZONES,
    PASSPORT_BADGES,
    PASSPORT_STAMPS,
    PUZZLE_DIRECTORY,
    ROOMS,
    WORLD_DISCOVERIES,
    WORLD_PINS,
    IMG_FALLBACK_BASE,
    imgPath,
  } = FW.data;
  const soundFx = FW.soundFx;
  const isAudioMuted = () =>
    typeof soundFx?.isMuted === 'function' ? soundFx.isMuted() : Boolean(soundFx?.muted);
  const { drawSceneEffect } = FW.effects;
  const { getShelfPropById, renderMercantileOverlayHtml } = FW;
  const {
    DISH_BY_ID,
    renderDishSvg,
    regionById,
    loadExpressHighScore,
    saveExpressHighScore,
    createInitialExpressState,
    getCarPose,
    resetExpressRun,
    renderExpressTicketHtml,
    renderExpressTrayHtml,
    speedMultiplierFor,
    startNextExpressOrder,
    tapExpressCar,
  } = FW.whistlestop;
  const { handlePuzzleAction, renderPuzzleModalHtml } = FW.puzzles;
  const { HOUSE_MINI_GAMES, mountHouseMiniGame, unmountHouseMiniGame } = FW.houseGames || {};
  const ch1Mod = FW.chapter1 || {};
  const {
    createInitialCh1State,
    mergeCh1State,
    isStageUnlocked,
    addOrganizedEntry,
    getCh1Objective,
    getStoryModeHotspots,
    PANTRY_SHELVES,
    renderLabNotebookModalHtml,
    renderEndlessPantryModalHtml,
    renderChapterOneCompleteModalHtml,
    renderCh1ScenePropsOverlayHtml,
  } = ch1Mod;

  const SAVE_KEY = 'faraday_falls_web_save_v1';
  const appEl = document.getElementById('app');

  function createFreshState() {
    return {
      screen: 'TITLE', // TITLE | WORLD_MAP | PLAYING | FINALE
      gameMode: 'STORY', // 'STORY' | 'FREE_EXPLORE'
      roomId: 'EXTERIOR',
      unlockedBuildings: ['EXTERIOR', 'PORCH', 'MUDROOM'],
      visitedRooms: ['EXTERIOR'],
      viewingExterior: false,
      smartHouseView: 'LIVING_HEARTH',
      kidsWingView: 'AURORA_LAB',
      fluffRescued: false,
      ch1: createInitialCh1State ? createInitialCh1State() : {},
      inventory: [],
      usedItems: [],
      placedByHotspot: {},
      selectedItemId: null,
      solvedPuzzles: [],
      choicesMade: {},
      journal: [],
      quarkEnergy: 60,
      dessertWorldClueUnlocked: false,
      groceryAisle: 'CEREAL',
      bubblesActive: false,
      fireplaceLit: false,
      pantryOpen: false,
      apothecarySalveMixed: false,
      mudroom: {
        collected: [],
        placed: [],
        selected: null,
        systemActivated: false,
      },
      puzzles: {
        smartHouseSeq: [],
        smartHouseMsg:
          'Tap the 4 safe house controls in the Tattered Lab Notebook order—avoid the unlabeled brass lever!',
        ovenDials: [2, 0, 3, 1],
        trainSeq: [],
        trainMsg: "Tap the 4 regional route bells from Sylvie's schedule!",
        bedrockBulbs: [true, false, false, true, false, true],
        rings: [4, 3, 1],
      },
      hintTargetId: null,
      showHotspotLabels: false,
      storyTicker: ROOMS.EXTERIOR.introStory,
      dialogue: null,
      dialogueQueue: [],
      dialogueHistory: [],
      dialogueMinimized: false,
      journalTab: 'manual', // 'manual' | 'story' | 'dialogues'
      modal: null, // { type: 'PUZZLE'|'CHOICE'|'JOURNAL'|'CLUE'|'ROOMS'|'LAB_NOTEBOOK'|'ENDLESS_PANTRY'|'CH1_COMPLETE'|'HOUSE_MINIGAME', payload }
      toast: null,
      express: createInitialExpressState(),
      houseMiniGameBestScores: {},
      unlockedPassportStamps: [],
      unlockedPassportBadges: [],
    };
  }

  function loadSavedState() {
    try {
      const raw = localStorage.getItem(SAVE_KEY);
      if (!raw) return null;
      const parsed = JSON.parse(raw);
      const base = createFreshState();
      const mergedHigh = Math.max(
        base.express.highScore || 0,
        parsed.express?.highScore || 0,
        loadExpressHighScore()
      );
      return {
        ...base,
        ...parsed,
        gameMode: parsed.gameMode === 'FREE_EXPLORE' ? 'FREE_EXPLORE' : 'STORY',
        ch1: mergeCh1State ? mergeCh1State(parsed.ch1) : base.ch1,
        unlockedBuildings: Array.isArray(parsed.unlockedBuildings) && parsed.unlockedBuildings.length
          ? [...new Set(parsed.unlockedBuildings)]
          : base.unlockedBuildings,
        visitedRooms: Array.isArray(parsed.visitedRooms) && parsed.visitedRooms.length
          ? [...new Set(parsed.visitedRooms)]
          : [parsed.roomId || 'EXTERIOR'],
        screen: 'TITLE',
        dialogue: null,
        dialogueQueue: [],
        dialogueHistory: Array.isArray(parsed.dialogueHistory) ? parsed.dialogueHistory.slice(0, 50) : [],
        dialogueMinimized: false,
        modal: null,
        toast: null,
        express: {
          ...base.express,
          ...(parsed.express || {}),
          highScore: mergedHigh,
          isActive: false,
        },
        mudroom: { ...base.mudroom, ...(parsed.mudroom || {}) },
        puzzles: { ...base.puzzles, ...(parsed.puzzles || {}) },
        houseMiniGameBestScores: {
          ...base.houseMiniGameBestScores,
          ...(parsed.houseMiniGameBestScores && typeof parsed.houseMiniGameBestScores === 'object'
            ? parsed.houseMiniGameBestScores
            : {}),
        },
        unlockedPassportStamps: (() => {
          const s = new Set(Array.isArray(parsed.unlockedPassportStamps) ? parsed.unlockedPassportStamps : []);
          const scores = parsed.houseMiniGameBestScores || {};
          Object.entries(scores).forEach(([k, v]) => {
            if (Number(v) > 0) s.add(k);
          });
          if (mergedHigh > 0) s.add('WHISTLE_STOP_EXPRESS');
          return [...s];
        })(),
        unlockedPassportBadges: (() => {
          const s = new Set(Array.isArray(parsed.unlockedPassportStamps) ? parsed.unlockedPassportStamps : []);
          const scores = parsed.houseMiniGameBestScores || {};
          Object.entries(scores).forEach(([k, v]) => {
            if (Number(v) > 0) s.add(k);
          });
          if (mergedHigh > 0) s.add('WHISTLE_STOP_EXPRESS');
          return computePassportBadges([...s], Array.isArray(parsed.unlockedPassportBadges) ? parsed.unlockedPassportBadges : []);
        })(),
      };
    } catch (_) {
      return null;
    }
  }

  let state = loadSavedState() || createFreshState();
  let hasExistingSave = false;
  try {
    hasExistingSave = !!localStorage.getItem(SAVE_KEY);
  } catch (_) {
    hasExistingSave = false;
  }

  function persistState() {
    try {
      const mergedHigh = Math.max(state.express.highScore || 0, loadExpressHighScore());
      state.express.highScore = mergedHigh;
      saveExpressHighScore(mergedHigh);
      const snapshot = {
        gameMode: state.gameMode,
        ch1: state.ch1,
        roomId: state.roomId,
        unlockedBuildings: [...new Set(state.unlockedBuildings || ['EXTERIOR'])],
        visitedRooms: [...new Set(state.visitedRooms || [state.roomId])],
        viewingExterior: state.viewingExterior,
        smartHouseView: state.smartHouseView,
        kidsWingView: state.kidsWingView,
        fluffRescued: state.fluffRescued,
        inventory: state.inventory,
        usedItems: state.usedItems,
        placedByHotspot: state.placedByHotspot,
        solvedPuzzles: state.solvedPuzzles,
        choicesMade: state.choicesMade,
        journal: state.journal.slice(0, 40),
        dialogueHistory: (state.dialogueHistory || []).slice(0, 50),
        quarkEnergy: state.quarkEnergy,
        dessertWorldClueUnlocked: state.dessertWorldClueUnlocked,
        groceryAisle: state.groceryAisle,
        bubblesActive: state.bubblesActive,
        fireplaceLit: state.fireplaceLit,
        pantryOpen: state.pantryOpen,
        apothecarySalveMixed: state.apothecarySalveMixed,
        mudroom: state.mudroom,
        puzzles: state.puzzles,
        express: {
          highScore: mergedHigh,
          rewardClaimed: state.express.rewardClaimed,
        },
        houseMiniGameBestScores: { ...(state.houseMiniGameBestScores || {}) },
        unlockedPassportStamps: [...new Set(state.unlockedPassportStamps || [])],
        unlockedPassportBadges: [...new Set(state.unlockedPassportBadges || [])],
        savedAt: Date.now(),
      };
      localStorage.setItem(SAVE_KEY, JSON.stringify(snapshot));
      hasExistingSave = true;
    } catch (_) {}
  }

  function computePassportBadges(stampsList, existingList) {
    const stamps = new Set(stampsList || []);
    const badges = new Set(existingList || []);
    if (['PANTRY_DASH', 'SLEDDING_RUN', 'BUBBLE_POP', 'CONSTELLATION_CONNECT'].every((id) => stamps.has(id))) {
      badges.add('SMART_HOUSE_EXPLORER');
    }
    if (stamps.has('APOTHECARY_BREW')) badges.add('MASTER_APOTHECARY');
    if (stamps.has('QUANTUM_BAKERY')) badges.add('QUANTUM_PASTRY_CHEF');
    if (stamps.has('MOON_LAB_CONTRAPTIONS')) badges.add('MOON_LAB_SCHOLAR');
    if (stamps.has('WHISTLE_STOP_EXPRESS')) badges.add('EXPRESS_CONDUCTOR');
    const allIds = (PASSPORT_STAMPS || []).map((st) => st.id);
    if (allIds.length > 0 && allIds.every((id) => stamps.has(id))) {
      badges.add('GRAND_FARADAY_COLLECTOR');
    }
    return [...badges];
  }

  function awardPassportStamp(stampId) {
    if (!stampId) return;
    if (!Array.isArray(state.unlockedPassportStamps)) state.unlockedPassportStamps = [];
    if (!Array.isArray(state.unlockedPassportBadges)) state.unlockedPassportBadges = [];
    const hadStamp = state.unlockedPassportStamps.includes(stampId);
    const prevBadges = new Set(state.unlockedPassportBadges);
    if (!hadStamp) state.unlockedPassportStamps.push(stampId);
    const nextBadges = computePassportBadges(state.unlockedPassportStamps, state.unlockedPassportBadges);
    state.unlockedPassportBadges = nextBadges;
    const newBadgeId = nextBadges.find((b) => !prevBadges.has(b));
    if (newBadgeId) {
      const bMeta = (PASSPORT_BADGES || []).find((b) => b.id === newBadgeId);
      if (bMeta) showToast(`Passport Badge Unlocked: ${bMeta.icon} ${bMeta.title}!`);
    } else if (!hadStamp) {
      const sMeta = (PASSPORT_STAMPS || []).find((s) => s.id === stampId);
      if (sMeta) showToast(`Passport Stamp Earned: ${sMeta.icon} ${sMeta.title}!`);
    }
  }

  function recordHouseMiniGameScore(gameType, score) {
    if (!gameType || !Number.isFinite(score) || score <= 0) return;
    if (!state.houseMiniGameBestScores || typeof state.houseMiniGameBestScores !== 'object') {
      state.houseMiniGameBestScores = {};
    }
    const prev = state.houseMiniGameBestScores[gameType] || 0;
    const rounded = Math.round(score);
    if (rounded > prev) {
      state.houseMiniGameBestScores[gameType] = rounded;
    }
    awardPassportStamp(gameType);
    persistState();
  }

  const INLINE_SCENE_GAME_TYPES = new Set(['PANTRY_DASH', 'APOTHECARY_BREW', 'QUANTUM_BAKERY']);

  const INLINE_PANTRY_BAYS = [
    {
      id: 0,
      shortTab: 'Bay 1',
      title: 'Cocoa, Spices & Winter Treats',
      img: 'img_pantry_bay_cocoa_spices.jpg',
      items: [
        { id: 'Cocoa Powder', label: 'Cocoa Powder', emoji: '🍫', cx: 0.24, cy: 0.26, w: 0.20, h: 0.20, clue: 'Burgundy & brass cocoa tin on the upper-left shelf.' },
        { id: 'Marshmallows', label: 'Marshmallows', emoji: '☁️', cx: 0.79, cy: 0.25, w: 0.14, h: 0.19, clue: 'Clear glass jar packed with fluffy marshmallows on the upper-right shelf.' },
        { id: 'Cinnamon Stick', label: 'Cinnamon Stick', emoji: '🪵', cx: 0.50, cy: 0.50, w: 0.16, h: 0.14, clue: 'Twine-tied bundle of cinnamon sticks on the middle shelf.' },
        { id: 'Peppermint Tea', label: 'Peppermint Tea', emoji: '🍵', cx: 0.22, cy: 0.73, w: 0.14, h: 0.22, clue: 'Green-tinted apothecary jar with mint leaves on the lower-left shelf.' },
        { id: 'Ginger Snaps', label: 'Ginger Snaps', emoji: '🍪', cx: 0.84, cy: 0.76, w: 0.17, h: 0.24, clue: 'Holly cookie jar & star-shaped gingerbread cookies on the lower-right shelf.' },
      ],
    },
    {
      id: 1,
      shortTab: 'Bay 2',
      title: 'Honey, Syrups & Coffee Vault',
      img: 'img_pantry_bay_honey_coffee.jpg',
      items: [
        { id: 'Crystallized Honey', label: 'Crystallized Honey', emoji: '🍯', cx: 0.31, cy: 0.35, w: 0.15, h: 0.18, clue: 'Glowing golden beehive honey pot with wooden dipper on the upper-left shelf.' },
        { id: 'Coffee Beans', label: 'Coffee Beans', emoji: '☕', cx: 0.785, cy: 0.345, w: 0.22, h: 0.19, clue: 'Burlap pouch & copper canister spilling coffee beans on the upper-right shelf.' },
        { id: 'Maple Syrup', label: 'Maple Syrup', emoji: '🍁', cx: 0.295, cy: 0.635, w: 0.14, h: 0.25, clue: 'Amber glass jug with golden maple leaf tag on the middle-left shelf.' },
        { id: 'Mountain Cream', label: 'Mountain Cream', emoji: '🥛', cx: 0.55, cy: 0.77, w: 0.14, h: 0.17, clue: 'White-and-blue floral alpine ceramic pitcher on the lower-center shelf.' },
        { id: 'Vanilla Bean', label: 'Vanilla Bean', emoji: '🌿', cx: 0.82, cy: 0.69, w: 0.13, h: 0.31, clue: 'Tall glass vial holding dark vanilla pods & star anise on the lower-right shelf.' },
      ],
    },
    {
      id: 2,
      shortTab: 'Bay 3',
      title: 'Alpine Baking & Chilled Fruit',
      img: 'img_pantry_bay_alpine_baking.jpg',
      items: [
        { id: 'Wild Blueberries', label: 'Wild Blueberries', emoji: '🫐', cx: 0.24, cy: 0.31, w: 0.22, h: 0.30, clue: 'Woven wicker basket brimming with blueberries on the upper-left shelf.' },
        { id: 'Rolled Oats', label: 'Rolled Oats', emoji: '🌾', cx: 0.785, cy: 0.335, w: 0.15, h: 0.26, clue: 'Tall glass canister packed with golden rolled oats on the upper-right shelf.' },
        { id: 'Pancake Flour', label: 'Pancake Flour', emoji: '🥣', cx: 0.495, cy: 0.58, w: 0.19, h: 0.24, clue: 'Open canvas flour sack with a wooden scoop on the middle-center shelf.' },
        { id: 'Sweet Butter', label: 'Sweet Butter', emoji: '🧈', cx: 0.24, cy: 0.76, w: 0.22, h: 0.21, clue: 'Blue-and-white alpine ceramic butter dish on the lower-left shelf.' },
        { id: 'Brown Sugar', label: 'Brown Sugar', emoji: '🍯', cx: 0.79, cy: 0.74, w: 0.17, h: 0.28, clue: 'Dark glazed earthenware jar of brown sugar on the lower-right shelf.' },
      ],
    },
  ];

  const INLINE_PANTRY_RECIPES = [
    { title: 'Snow-Day Cinnamon Cocoa', ingredients: ['Cocoa Powder', 'Cinnamon Stick', 'Marshmallows'] },
    { title: "Finn's Fractional Coffee", ingredients: ['Coffee Beans', 'Crystallized Honey', 'Mountain Cream'] },
    { title: 'Starlight Blueberry Pancakes', ingredients: ['Pancake Flour', 'Wild Blueberries', 'Maple Syrup'] },
    { title: 'Fireside Vanilla Tea & Cookies', ingredients: ['Peppermint Tea', 'Vanilla Bean', 'Ginger Snaps'] },
  ];

  const INLINE_APOTH_SPECIMENS = [
    { id: 'arnica_tincture', label: 'Arnica Tincture', emoji: '🧴', cx: 0.295, cy: 0.49, w: 0.08, h: 0.15, clue: 'Amber bottle on the left of the stained-glass counter.' },
    { id: 'comfrey_extract', label: 'Comfrey Extract', emoji: '🌿', cx: 0.335, cy: 0.49, w: 0.07, h: 0.15, clue: 'Middle glass apothecary bottle beside Arnica.' },
    { id: 'willow_tonic', label: 'Willow Tonic', emoji: '🍃', cx: 0.365, cy: 0.49, w: 0.07, h: 0.15, clue: 'Greenish glass bottle just left of the stone mortar.' },
    { id: 'citrine_geode', label: 'Citrine Geode', emoji: '🧡', cx: 0.365, cy: 0.175, w: 0.12, h: 0.13, clue: 'Glowing orange crystal cluster on the upper wooden shelf.' },
    { id: 'malachite', label: 'Emerald Malachite', emoji: '💚', cx: 0.31, cy: 0.39, w: 0.10, h: 0.11, clue: 'Bright green mineral specimen on the middle-left shelf.' },
    { id: 'quartz_fluorite', label: 'Quartz & Fluorite', emoji: '💎', cx: 0.89, cy: 0.44, w: 0.15, h: 0.14, clue: 'Tall white quartz & blue fluorite on top shelf of the right crystal case.' },
    { id: 'amethyst_geode', label: 'Amethyst Geode', emoji: '🔮', cx: 0.84, cy: 0.55, w: 0.11, h: 0.12, clue: 'Deep purple geode inside the middle of the right glass display case.' },
    { id: 'labradorite', label: 'Blue Labradorite', emoji: '💙', cx: 0.92, cy: 0.635, w: 0.12, h: 0.13, clue: 'Iridescent glowing blue stone on the lower-right shelf of the crystal case.' },
    { id: 'fresh_fern', label: 'Potted Fern', emoji: '🪴', cx: 0.505, cy: 0.465, w: 0.12, h: 0.14, clue: 'Lush green fern sitting right beside Tom’s stone mortar.' },
    { id: 'ammonite_geode', label: 'Ammonite Fossil', emoji: '🐚', cx: 0.09, cy: 0.69, w: 0.17, h: 0.21, clue: 'Spiral fossil & sparkling geode under the glass dome on the front-left table.' },
  ];
  const INLINE_APOTH_MORTAR = { id: 'apothecary_mortar', label: 'Stone Mortar & Pestle', emoji: '🥣', cx: 0.438, cy: 0.488, w: 0.10, h: 0.13 };
  const INLINE_APOTH_ALEMBIC = { id: 'apothecary_alembic', label: 'Copper Alembic', emoji: '⚗️', cx: 0.495, cy: 0.315, w: 0.16, h: 0.26 };
  const INLINE_APOTH_REMEDIES = [
    { title: 'Snow-Trail Ankle Salve', recipient: "For Lyra's snowy walk home", ids: ['arnica_tincture', 'fresh_fern', 'malachite'], note: 'Cool sage-green mineral salve smelling of pine and mountain stone!' },
    { title: 'Wintergreen Crystal Elixir', recipient: "For Tilly's busy bakery morning", ids: ['willow_tonic', 'citrine_geode', 'amethyst_geode'], note: 'Warm amber tonic shimmering with citrine and amethyst light!' },
    { title: 'Aurora Resonance Tonic', recipient: "For Fluff & Faraday's bedrock crystals", ids: ['comfrey_extract', 'quartz_fluorite', 'labradorite', 'ammonite_geode'], note: 'Sapphire-tinted elixir humming softly like winter starlight!' },
  ];

  const INLINE_BAKERY_ITEMS = [
    { id: 'croissant', label: "Schrödinger's Croissant", emoji: '🥐', cx: 0.165, cy: 0.495, w: 0.16, h: 0.11, clue: 'Top shelf of the curved glass pastry case.' },
    { id: 'turnover', label: "Newton's Apple Turnover", emoji: '🥧', cx: 0.245, cy: 0.50, w: 0.11, h: 0.11, clue: 'Top-right shelf inside the curved glass case.' },
    { id: 'muffin', label: 'Heisenberg Muffin', emoji: '🧁', cx: 0.145, cy: 0.575, w: 0.13, h: 0.11, clue: 'Middle-left tier inside the pastry case.' },
    { id: 'berry_tart', label: 'Quantum Berry Tart', emoji: '🍓', cx: 0.23, cy: 0.585, w: 0.12, h: 0.11, clue: 'Middle-right berry tarts in the glass case.' },
    { id: 'quantum_club', label: 'Shortcake & Club', emoji: '🍰', cx: 0.18, cy: 0.655, w: 0.20, h: 0.11, clue: 'Bottom tier of the glowing glass pastry case.' },
    { id: 'cookie_cloche', label: 'Cookie Cloche', emoji: '🍪', cx: 0.175, cy: 0.355, w: 0.11, h: 0.13, clue: 'Tall glass cake dome perched on top of the pastry case.' },
    { id: 'counter_tart', label: 'Warm Counter Tart', emoji: '🍮', cx: 0.675, cy: 0.49, w: 0.12, h: 0.13, clue: 'Glass cloche sitting on the brass counter right of the oven.' },
  ];
  const INLINE_BAKERY_OVEN = { id: 'bakery_brick_oven', label: 'Steampunk Brick Oven', emoji: '🔥', cx: 0.52, cy: 0.44, w: 0.22, h: 0.20 };
  const INLINE_BAKERY_BELL = { id: 'bakery_brass_bell', label: "Tilly's Brass Service Bell", emoji: '🔔', cx: 0.468, cy: 0.542, w: 0.08, h: 0.10 };
  const INLINE_BAKERY_ORDERS = [
    { customer: 'Lyra & Fluff', emoji: '🦊', ids: ['croissant', 'cookie_cloche'] },
    { customer: 'Tom from the Apothecary', emoji: '🌿', ids: ['turnover', 'berry_tart'] },
    { customer: 'Finn Sterling', emoji: '🧣', ids: ['muffin', 'quantum_club', 'counter_tart'] },
    { customer: "Tilly's Solstice Rush", emoji: '✨', ids: ['croissant', 'turnover', 'muffin'] },
  ];

  let inlineGame = null;
  let inlineOvenRafId = 0;

  function stopInlineOvenGaugeLoop() {
    if (inlineOvenRafId) {
      cancelAnimationFrame(inlineOvenRafId);
      inlineOvenRafId = 0;
    }
  }

  function stopInlineGame({ commit = true } = {}) {
    stopInlineOvenGaugeLoop();
    if (inlineGame && commit && inlineGame.score > 0) {
      recordHouseMiniGameScore(inlineGame.type, inlineGame.score);
    }
    inlineGame = null;
  }

  function createInlineGameState(gameType) {
    const meta = HOUSE_MINI_GAMES?.[gameType];
    return {
      type: gameType,
      roomId: meta?.roomId || state.roomId,
      title: meta?.title || gameType,
      score: 0,
      best: state.houseMiniGameBestScores?.[gameType] || 0,
      complete: false,
      hintId: null,
      status:
        gameType === 'PANTRY_DASH'
          ? 'Zoom, pan & tap each ingredient directly on the wooden pantry shelves!'
          : gameType === 'APOTHECARY_BREW'
          ? "Zoom, pan & tap the requested herbs, tinctures & crystals on Tom's shelves!"
          : "Zoom, pan & tap the ordered pastries in Tilly's glass case or counter cloche!",
      // Pantry
      bayIdx: 0,
      recipeIdx: 0,
      pantryCollected: [],
      pantryStreak: 0,
      pantrySpins: 0,
      // Apothecary
      remIdx: 0,
      apothPhase: 0,
      apothFound: [],
      apothGrinds: 0,
      apothDistills: 0,
      apothUsedHint: false,
      // Bakery
      ordIdx: 0,
      bakeryStep: 0,
      bakeryPicked: [],
      bakeryGauge: 0.15,
      bakeryGaugeDir: 1,
    };
  }

  function focusCameraOnNormalized(nx, ny) {
    if (!Number.isFinite(nx) || !Number.isFinite(ny)) return;
    if (cam.scale <= 1.04) return;
    const scaledW = cam.baseW * cam.scale;
    const scaledH = cam.baseH * cam.scale;
    cam.tx = (0.5 - nx) * scaledW;
    cam.ty = (0.5 - ny) * scaledH;
    applyCameraTransform();
  }

  function syncInlineOvenGaugeLoop() {
    stopInlineOvenGaugeLoop();
    if (!inlineGame || inlineGame.type !== 'QUANTUM_BAKERY' || inlineGame.bakeryStep !== 1 || inlineGame.complete) {
      return;
    }
    let lastTs = 0;
    function tick(ts) {
      if (!inlineGame || inlineGame.type !== 'QUANTUM_BAKERY' || inlineGame.bakeryStep !== 1) return;
      const needle = document.getElementById('inline-bakery-needle');
      if (!needle) return;
      if (!lastTs) lastTs = ts;
      const dt = Math.min(0.05, (ts - lastTs) / 1000);
      lastTs = ts;
      inlineGame.bakeryGauge += inlineGame.bakeryGaugeDir * dt * 0.68;
      if (inlineGame.bakeryGauge >= 0.96) {
        inlineGame.bakeryGauge = 0.96;
        inlineGame.bakeryGaugeDir = -1;
      } else if (inlineGame.bakeryGauge <= 0.04) {
        inlineGame.bakeryGauge = 0.04;
        inlineGame.bakeryGaugeDir = 1;
      }
      needle.style.left = `${(inlineGame.bakeryGauge * 100).toFixed(1)}%`;
      inlineOvenRafId = requestAnimationFrame(tick);
    }
    inlineOvenRafId = requestAnimationFrame(tick);
  }

  function getActiveInlineGame() {
    if (!inlineGame || state.screen !== 'PLAYING' || state.viewingExterior) return null;
    if (inlineGame.roomId !== state.roomId) return null;
    return inlineGame;
  }

  function commitInlinePoints(ig, nextScore) {
    ig.score = nextScore;
    if (nextScore > ig.best) ig.best = nextScore;
    recordHouseMiniGameScore(ig.type, nextScore);
  }

  function handleInlineSpotClick(spotId) {
    const ig = getActiveInlineGame();
    if (!ig || ig.complete) return;

    if (ig.type === 'PANTRY_DASH') {
      const bay = INLINE_PANTRY_BAYS[ig.bayIdx] || INLINE_PANTRY_BAYS[0];
      const spot = bay.items.find((it) => it.id === spotId);
      if (!spot) return;
      const rec = INLINE_PANTRY_RECIPES[ig.recipeIdx];
      if (ig.pantryCollected.includes(spot.id)) {
        ig.status = `Already gathered ${spot.label} for ${rec.title}!`;
      } else if (rec.ingredients.includes(spot.id)) {
        ig.pantryCollected.push(spot.id);
        if (ig.hintId === spot.id) ig.hintId = null;
        ig.pantryStreak += 1;
        const gained = 50 + (ig.pantryStreak - 1) * 15;
        let nextScore = ig.score + gained;
        soundFx.playChime();
        if (ig.pantryCollected.length >= rec.ingredients.length) {
          const bonus = Math.max(25, 80 - ig.pantrySpins * 8);
          nextScore += bonus;
          soundFx.playVictory();
          if (ig.recipeIdx + 1 < INLINE_PANTRY_RECIPES.length) {
            ig.status = `Plated ${rec.title}! +${bonus} bonus — next recipe ready!`;
            ig.recipeIdx += 1;
            ig.pantryCollected = [];
            ig.pantrySpins = 0;
            ig.hintId = null;
          } else {
            ig.complete = true;
            ig.status = 'Every Sterling family recipe gathered straight from the rotating pantry!';
          }
        } else {
          ig.status = `Found ${spot.emoji} ${spot.label}! (+${gained} pts)`;
        }
        commitInlinePoints(ig, nextScore);
      } else {
        ig.pantryStreak = 0;
        ig.status = `Spotted ${spot.label} — save it for another recipe and check your list above!`;
      }
      render();
      return;
    }

    if (ig.type === 'APOTHECARY_BREW') {
      if (ig.apothPhase === 1) {
        if (spotId === INLINE_APOTH_MORTAR.id) handleInlineAction('apoth-grind');
        else if (spotId === INLINE_APOTH_ALEMBIC.id) handleInlineAction('apoth-distill');
        return;
      }
      if (ig.apothPhase !== 0) return;
      const spot = INLINE_APOTH_SPECIMENS.find((s) => s.id === spotId);
      if (!spot) return;
      const rem = INLINE_APOTH_REMEDIES[ig.remIdx];
      if (ig.apothFound.includes(spot.id)) {
        ig.status = `${spot.label} is already on Tom's workbench!`;
      } else if (rem.ids.includes(spot.id)) {
        ig.apothFound.push(spot.id);
        if (ig.hintId === spot.id) ig.hintId = null;
        soundFx.playChime();
        commitInlinePoints(ig, ig.score + 50);
        if (ig.apothFound.length >= rem.ids.length) {
          ig.apothPhase = 1;
          ig.apothGrinds = 0;
          ig.apothDistills = 0;
          ig.status = "All specimens gathered! Tap Tom's Stone Mortar (or Grind below) & Copper Alembic!";
          focusCameraOnNormalized(INLINE_APOTH_MORTAR.cx, INLINE_APOTH_MORTAR.cy);
        } else {
          ig.status = `Found ${spot.emoji} ${spot.label}! (+50 pts)`;
        }
      } else {
        ig.status = `That's ${spot.label} — not needed for ${rem.title}.`;
      }
      render();
      return;
    }

    if (ig.type === 'QUANTUM_BAKERY') {
      if (ig.bakeryStep === 1 && spotId === INLINE_BAKERY_OVEN.id) {
        handleInlineAction('bakery-pull');
        return;
      }
      if (ig.bakeryStep === 2 && spotId === INLINE_BAKERY_BELL.id) {
        handleInlineAction('bakery-bell');
        return;
      }
      if (ig.bakeryStep !== 0) return;
      const item = INLINE_BAKERY_ITEMS.find((m) => m.id === spotId);
      if (!item) return;
      const ord = INLINE_BAKERY_ORDERS[ig.ordIdx];
      if (ig.bakeryPicked.includes(item.id)) {
        ig.status = `${item.label} is already on the pastry tray!`;
      } else if (ord.ids.includes(item.id)) {
        ig.bakeryPicked.push(item.id);
        if (ig.hintId === item.id) ig.hintId = null;
        soundFx.playChime();
        commitInlinePoints(ig, ig.score + 40);
        if (ig.bakeryPicked.length >= ord.ids.length) {
          ig.bakeryStep = 1;
          ig.bakeryGauge = 0.14;
          ig.bakeryGaugeDir = 1;
          ig.status = 'Tray ready! Pull from the glowing Brick Oven in the green sweet spot!';
          focusCameraOnNormalized(INLINE_BAKERY_OVEN.cx, INLINE_BAKERY_OVEN.cy);
        } else {
          ig.status = `Plated ${item.emoji} ${item.label}! (+40 pts)`;
        }
      } else {
        ig.status = `Fresh ${item.label} — tasty, though ${ord.customer} ordered the items above!`;
      }
      render();
    }
  }

  function handleInlineAction(action, payload) {
    const ig = getActiveInlineGame();
    if (!ig) return;

    if (action === 'exit') {
      stopInlineGame({ commit: true });
      soundFx.playChime();
      render();
      resetCamera(getActiveSceneMeta().aspect);
      return;
    }
    if (action === 'replay') {
      const prevBest = Math.max(ig.best, ig.score);
      inlineGame = createInlineGameState(ig.type);
      inlineGame.best = prevBest;
      soundFx.playChime();
      render();
      return;
    }
    if (action === 'hint') {
      if (ig.type === 'PANTRY_DASH') {
        const rec = INLINE_PANTRY_RECIPES[ig.recipeIdx];
        const miss = rec.ingredients.find((name) => !ig.pantryCollected.includes(name));
        if (!miss) return;
        const bay = INLINE_PANTRY_BAYS.find((b) => b.items.some((it) => it.id === miss));
        if (!bay) return;
        const spot = bay.items.find((it) => it.id === miss);
        ig.hintId = miss;
        if (bay.id === ig.bayIdx) {
          ig.status = `Fluff's Hint: Spot ${miss} — ${spot.clue}`;
          focusCameraOnNormalized(spot.cx, spot.cy);
        } else {
          ig.status = `Fluff's Hint: Spin to ${bay.shortTab} (${bay.title}) to spot ${miss}!`;
        }
      } else if (ig.type === 'APOTHECARY_BREW') {
        if (ig.apothPhase === 0) {
          const rem = INLINE_APOTH_REMEDIES[ig.remIdx];
          const missId = rem.ids.find((id) => !ig.apothFound.includes(id));
          const spot = INLINE_APOTH_SPECIMENS.find((s) => s.id === missId);
          if (!spot) return;
          ig.apothUsedHint = true;
          ig.hintId = spot.id;
          ig.status = `Fluff sniffs toward ${spot.label}: ${spot.clue}`;
          focusCameraOnNormalized(spot.cx, spot.cy);
        } else if (ig.apothPhase === 1) {
          const target = ig.apothGrinds < 3 ? INLINE_APOTH_MORTAR : INLINE_APOTH_ALEMBIC;
          ig.status =
            ig.apothGrinds < 3
              ? "Tap Tom's Stone Mortar (or Grind below)!"
              : 'Tap the glowing Copper Alembic (or Distill below)!';
          focusCameraOnNormalized(target.cx, target.cy);
        }
      } else if (ig.type === 'QUANTUM_BAKERY') {
        if (ig.bakeryStep === 0) {
          const ord = INLINE_BAKERY_ORDERS[ig.ordIdx];
          const missId = ord.ids.find((id) => !ig.bakeryPicked.includes(id));
          const item = INLINE_BAKERY_ITEMS.find((m) => m.id === missId);
          if (!item) return;
          ig.hintId = item.id;
          ig.status = `Tilly points: ${item.label} — ${item.clue}`;
          focusCameraOnNormalized(item.cx, item.cy);
        } else if (ig.bakeryStep === 1) {
          focusCameraOnNormalized(INLINE_BAKERY_OVEN.cx, INLINE_BAKERY_OVEN.cy);
        } else if (ig.bakeryStep === 2) {
          focusCameraOnNormalized(INLINE_BAKERY_BELL.cx, INLINE_BAKERY_BELL.cy);
        }
      }
      soundFx.playChime();
      render();
      return;
    }
    if (action === 'pantry-spin') {
      const delta = parseInt(payload, 10) || 1;
      ig.bayIdx = (ig.bayIdx + delta + INLINE_PANTRY_BAYS.length) % INLINE_PANTRY_BAYS.length;
      ig.pantrySpins += 1;
      soundFx.playChime();
      render();
      triggerEdgePanMotion(delta >= 0 ? 'right' : 'left');
      return;
    }
    if (action === 'pantry-bay') {
      const targetIdx = parseInt(payload, 10);
      if (!Number.isNaN(targetIdx) && targetIdx !== ig.bayIdx) {
        const dir = targetIdx > ig.bayIdx ? 'right' : 'left';
        ig.bayIdx = Math.max(0, Math.min(INLINE_PANTRY_BAYS.length - 1, targetIdx));
        ig.pantrySpins += 1;
        soundFx.playChime();
        render();
        triggerEdgePanMotion(dir);
      }
      return;
    }
    if (action === 'apoth-grind') {
      if (ig.apothPhase !== 1 || ig.apothGrinds >= 3) return;
      ig.apothGrinds += 1;
      soundFx.playChime();
      commitInlinePoints(ig, ig.score + 15);
      if (ig.apothGrinds < 3) {
        ig.status = `Crunch! Grinding herbs & minerals (${ig.apothGrinds}/3)...`;
      } else {
        ig.status = 'Finely powdered! Now tap the Copper Alembic (or Distill below) twice!';
        focusCameraOnNormalized(INLINE_APOTH_ALEMBIC.cx, INLINE_APOTH_ALEMBIC.cy);
      }
      render();
      return;
    }
    if (action === 'apoth-distill') {
      if (ig.apothPhase !== 1 || ig.apothGrinds < 3 || ig.apothDistills >= 2) return;
      ig.apothDistills += 1;
      if (ig.apothDistills >= 2) {
        const bonus = ig.apothUsedHint ? 0 : 40;
        commitInlinePoints(ig, ig.score + 75 + bonus);
        soundFx.playVictory();
        const doneRem = INLINE_APOTH_REMEDIES[ig.remIdx];
        if (ig.remIdx + 1 < INLINE_APOTH_REMEDIES.length) {
          ig.remIdx += 1;
          ig.apothFound = [];
          ig.apothPhase = 0;
          ig.apothGrinds = 0;
          ig.apothDistills = 0;
          ig.apothUsedHint = false;
          ig.hintId = null;
          ig.status = `Bottled! ${doneRem.note} Next: ${INLINE_APOTH_REMEDIES[ig.remIdx].title}!`;
        } else {
          ig.apothPhase = 2;
          ig.complete = true;
          ig.status = 'All 3 winter remedies brewed and bottled! Tom beams with pride!';
        }
      } else {
        commitInlinePoints(ig, ig.score + 20);
        soundFx.playChime();
        ig.status = 'Bubble-glow! Copper alembic warming (1/2) — tap once more to bottle!';
      }
      render();
      return;
    }
    if (action === 'bakery-pick-chip' && payload) {
      handleInlineSpotClick(payload);
      return;
    }
    if (action === 'bakery-pull') {
      if (ig.bakeryStep !== 1) return;
      stopInlineOvenGaugeLoop();
      const perfect = ig.bakeryGauge >= 0.36 && ig.bakeryGauge <= 0.64;
      const bonus = perfect ? 90 : 45;
      commitInlinePoints(ig, ig.score + bonus);
      soundFx.playVictory();
      ig.bakeryStep = 2;
      ig.status = `${perfect ? 'Perfect Quantum Bake!' : 'Cozy Warm Bake!'} (+${bonus} pts) Tap Tilly's Brass Bell to serve!`;
      focusCameraOnNormalized(INLINE_BAKERY_BELL.cx, INLINE_BAKERY_BELL.cy);
      render();
      return;
    }
    if (action === 'bakery-bell') {
      if (ig.bakeryStep !== 2) return;
      commitInlinePoints(ig, ig.score + 60);
      soundFx.playVictory();
      if (ig.ordIdx + 1 < INLINE_BAKERY_ORDERS.length) {
        ig.ordIdx += 1;
        ig.bakeryPicked = [];
        ig.hintId = null;
        ig.bakeryStep = 0;
        ig.status = `Ding! Served! Next guest: ${INLINE_BAKERY_ORDERS[ig.ordIdx].customer}!`;
      } else {
        ig.bakeryStep = 3;
        ig.complete = true;
        ig.status = "Ding-ding! Every guest at Tilly's Rising Spoon left smiling!";
      }
      render();
    }
  }

  function renderInlineHotspotsHtml(ig) {
    if (!ig || ig.complete) return '';
    let spots = [];
    if (ig.type === 'PANTRY_DASH') {
      spots = (INLINE_PANTRY_BAYS[ig.bayIdx] || INLINE_PANTRY_BAYS[0]).items;
    } else if (ig.type === 'APOTHECARY_BREW') {
      spots = ig.apothPhase === 0 ? INLINE_APOTH_SPECIMENS : ig.apothPhase === 1 ? [INLINE_APOTH_MORTAR, INLINE_APOTH_ALEMBIC] : [];
    } else if (ig.type === 'QUANTUM_BAKERY') {
      spots = ig.bakeryStep === 0 ? INLINE_BAKERY_ITEMS : ig.bakeryStep === 1 ? [INLINE_BAKERY_OVEN] : ig.bakeryStep === 2 ? [INLINE_BAKERY_BELL] : [];
    }
    return spots
      .map((s) => {
        const isFound =
          (ig.type === 'PANTRY_DASH' && ig.pantryCollected.includes(s.id)) ||
          (ig.type === 'APOTHECARY_BREW' && ig.apothPhase === 0 && ig.apothFound.includes(s.id)) ||
          (ig.type === 'QUANTUM_BAKERY' && ig.bakeryStep === 0 && ig.bakeryPicked.includes(s.id));
        const isHint = ig.hintId === s.id && !isFound;
        const isBeacon =
          (ig.type === 'APOTHECARY_BREW' &&
            ig.apothPhase === 1 &&
            ((ig.apothGrinds < 3 && s.id === INLINE_APOTH_MORTAR.id) ||
              (ig.apothGrinds >= 3 && ig.apothDistills < 2 && s.id === INLINE_APOTH_ALEMBIC.id))) ||
          (ig.type === 'QUANTUM_BAKERY' &&
            ((ig.bakeryStep === 1 && s.id === INLINE_BAKERY_OVEN.id) ||
              (ig.bakeryStep === 2 && s.id === INLINE_BAKERY_BELL.id)));
        const cls = ['inline-scene-spot'];
        if (isFound) cls.push('is-found');
        if (isHint || isBeacon) cls.push('is-hint');
        return `
          <button type="button" class="${cls.join(' ')}" style="left:${s.cx * 100}%;top:${s.cy * 100}%;width:${s.w * 100}%;height:${s.h * 100}%" data-inline-spot="${s.id}" aria-label="${s.label}" title="${s.label}">
            ${isFound ? '<span class="inline-spot-badge is-found">✓</span>' : isHint || isBeacon ? `<span class="inline-spot-beacon" aria-hidden="true"></span>` : ''}
          </button>`;
      })
      .join('');
  }

  function renderInlineTopHudHtml(ig) {
    if (!ig) return '';
    let titleLine = ig.title;
    let chipsHtml = '';
    if (ig.type === 'PANTRY_DASH') {
      const rec = INLINE_PANTRY_RECIPES[ig.recipeIdx];
      titleLine = `Recipe ${ig.recipeIdx + 1}/${INLINE_PANTRY_RECIPES.length}: ${rec.title}`;
      chipsHtml = rec.ingredients
        .map((name) => {
          const got = ig.pantryCollected.includes(name);
          const hint = ig.hintId === name && !got;
          return `<span class="inline-chip ${got ? 'is-done' : ''} ${hint ? 'is-hint' : ''}">${got ? '✓ ' : ''}${name}</span>`;
        })
        .join('');
    } else if (ig.type === 'APOTHECARY_BREW') {
      const rem = INLINE_APOTH_REMEDIES[ig.remIdx];
      titleLine = `Remedy ${ig.remIdx + 1}/${INLINE_APOTH_REMEDIES.length}: ${rem.title}`;
      chipsHtml = rem.ids
        .map((id) => {
          const sp = INLINE_APOTH_SPECIMENS.find((s) => s.id === id);
          if (!sp) return '';
          const got = ig.apothFound.includes(id);
          const hint = ig.hintId === id && !got;
          return `<span class="inline-chip ${got ? 'is-done' : ''} ${hint ? 'is-hint' : ''}">${sp.emoji} ${sp.label}${got ? ' ✓' : ''}</span>`;
        })
        .join('');
    } else if (ig.type === 'QUANTUM_BAKERY') {
      const ord = INLINE_BAKERY_ORDERS[ig.ordIdx];
      titleLine = `Order ${ig.ordIdx + 1}/${INLINE_BAKERY_ORDERS.length}: ${ord.emoji} ${ord.customer}`;
      chipsHtml = ord.ids
        .map((id) => {
          const it = INLINE_BAKERY_ITEMS.find((m) => m.id === id);
          if (!it) return '';
          const got = ig.bakeryPicked.includes(id);
          const hint = ig.hintId === id && !got;
          return `<button type="button" class="inline-chip is-btn ${got ? 'is-done' : ''} ${hint ? 'is-hint' : ''}" data-inline-action="bakery-pick-chip" data-inline-payload="${id}">${it.emoji} ${it.label}${got ? ' ✓' : ''}</button>`;
        })
        .join('');
    }
    return `
      <div class="inline-top-hud" role="region" aria-label="${ig.title}">
        <div class="inline-top-row">
          <div class="inline-top-meta">
            <div class="inline-top-title">${titleLine}</div>
            <div class="inline-top-sub">Score <strong>${ig.score}</strong> • Best <strong>${ig.best}</strong> • Scroll, pinch, or +/− to zoom</div>
          </div>
          <div class="inline-top-actions">
            ${!ig.complete ? `<button type="button" class="inline-hud-btn is-hint" data-inline-action="hint">🔍 Hint</button>` : ''}
            <button type="button" class="inline-hud-btn is-exit" data-inline-action="exit" aria-label="Exit ${ig.title}">✕ Done</button>
          </div>
        </div>
        ${!ig.complete && chipsHtml ? `<div class="inline-chip-row">${chipsHtml}</div>` : ''}
      </div>
    `;
  }

  function renderInlineBottomControlsHtml(ig, zoomClusterHtml) {
    if (!ig) return '';
    if (ig.complete) {
      return `
        <div class="hud-bottom-bar">
          <div class="inline-complete-dock">
            <div class="inline-complete-text">
              <strong>★ ${ig.title} Complete!</strong> — ${ig.score} pts (Best: ${ig.best}) • ${ig.status}
            </div>
            <div class="inline-complete-btns">
              <button type="button" class="tray-cta-btn" data-inline-action="replay">↻ Play Again</button>
              <button type="button" class="tray-cta-btn gold" data-inline-action="exit">Back to Room</button>
              ${zoomClusterHtml}
            </div>
          </div>
        </div>
      `;
    }

    let actionRowHtml = '';
    if (ig.type === 'PANTRY_DASH') {
      const hintBay = ig.hintId ? INLINE_PANTRY_BAYS.find((b) => b.items.some((it) => it.id === ig.hintId)) : null;
      actionRowHtml = `
        <div class="inline-dock-controls">
          <button type="button" class="inline-dock-btn" data-inline-action="pantry-spin" data-inline-payload="-1" aria-label="Spin Pantry Left">◀</button>
          ${INLINE_PANTRY_BAYS.map((b) => {
            const sel = b.id === ig.bayIdx;
            const isHintBay = hintBay && hintBay.id === b.id && !sel;
            return `<button type="button" class="inline-dock-btn ${sel ? 'is-active' : ''} ${isHintBay ? 'is-hint' : ''}" data-inline-action="pantry-bay" data-inline-payload="${b.id}">${isHintBay ? '★ ' : ''}${b.shortTab}</button>`;
          }).join('')}
          <button type="button" class="inline-dock-btn" data-inline-action="pantry-spin" data-inline-payload="1" aria-label="Spin Pantry Right">▶</button>
        </div>
      `;
    } else if (ig.type === 'APOTHECARY_BREW' && ig.apothPhase === 1) {
      actionRowHtml = `
        <div class="inline-dock-controls">
          <button type="button" class="inline-dock-btn is-gold" data-inline-action="apoth-grind" ${ig.apothGrinds >= 3 ? 'disabled' : ''}>
            ${ig.apothGrinds < 3 ? `🥣 Grind in Mortar (${ig.apothGrinds}/3)` : '✓ Finely Ground'}
          </button>
          <button type="button" class="inline-dock-btn is-green" data-inline-action="apoth-distill" ${ig.apothGrinds < 3 || ig.apothDistills >= 2 ? 'disabled' : ''}>
            ⚗️ Distill in Alembic (${ig.apothDistills}/2)
          </button>
        </div>
      `;
    } else if (ig.type === 'QUANTUM_BAKERY' && ig.bakeryStep === 1) {
      actionRowHtml = `
        <div class="inline-dock-controls is-oven">
          <div class="town-oven-gauge inline-oven-gauge">
            <div class="town-oven-sweet"></div>
            <div class="town-oven-needle" id="inline-bakery-needle" style="left:${(ig.bakeryGauge * 100).toFixed(1)}%"></div>
          </div>
          <button type="button" class="inline-dock-btn is-gold" data-inline-action="bakery-pull">🔥 Pull from Oven</button>
        </div>
      `;
    } else if (ig.type === 'QUANTUM_BAKERY' && ig.bakeryStep === 2) {
      actionRowHtml = `
        <div class="inline-dock-controls">
          <button type="button" class="inline-dock-btn is-green" data-inline-action="bakery-bell">🔔 Ring Tilly's Brass Service Bell!</button>
        </div>
      `;
    }

    return `
      <div class="hud-bottom-bar">
        <div class="story-ticker">
          <div class="story-ticker-text">${ig.status}</div>
          ${zoomClusterHtml}
        </div>
        ${actionRowHtml}
      </div>
    `;
  }

  function openHouseMiniGame(gameType) {
    const meta = HOUSE_MINI_GAMES?.[gameType];
    if (!meta) return;
    titleModal = null;
    state.dialogue = null;
    state.dialogueQueue = [];
    state.dialogueMinimized = false;
    if (meta.smartHouseView) state.smartHouseView = meta.smartHouseView;
    if (meta.kidsWingView) state.kidsWingView = meta.kidsWingView;
    if (state.screen !== 'PLAYING' || state.roomId !== meta.roomId || state.viewingExterior) {
      goToRoom(meta.roomId, { showExterior: false });
    }
    if (INLINE_SCENE_GAME_TYPES.has(gameType)) {
      state.modal = null;
      inlineGame = createInlineGameState(gameType);
      soundFx.playChime();
      render();
      resetCamera(getActiveSceneMeta().aspect);
      return;
    }
    stopInlineGame({ commit: true });
    houseGameModalSeq += 1;
    state.modal = { type: 'HOUSE_MINIGAME', payload: { gameType, seq: houseGameModalSeq } };
    soundFx.playChime();
    render();
  }

  // ==================== PERSISTENT STAGE & REALTIME ANIMATION ====================
  let mountedScreenMode = null; // 'TITLE' | 'FINALE' | 'STAGE'
  let lastSceneImageSrc = '';
  let lastExpressCarKey = '';
  let lastMercantileKey = '';
  let mountedHouseGameKey = null;
  let houseGameModalSeq = 0;
  let titleModal = null; // null | { type: 'BOOK_READER', chapterIndex: 0 } | { type: 'PUZZLE_HUB' }

  const anim = {
    phase: 0,
    trainPhase: 0,
    lastTs: 0,
    grocerySpinStart: 0,
    grocerySpinPrevAisle: null,
    grocerySpinDir: 1,
    grocerySpinSeq: 0,
    grocerySpinTimer: null,
    mudroomFloodStart: 0,
    livingRoomFlickerStart: 0,
    flyingDish: null,
    steamPuff: null,
  };

  function isWideDesktopViewport() {
    return window.innerWidth >= 768 || window.innerWidth >= window.innerHeight;
  }

  function getCrispPixelRatio(zoomScale = 1) {
    const nativeDpr = Math.max(1, window.devicePixelRatio || 1);
    return Math.min(nativeDpr * Math.max(1, zoomScale), 4);
  }

  const cam = {
    scale: 1,
    minScale: 0.78,
    maxScale: 3.2,
    tx: 0,
    ty: 0,
    baseW: 1200,
    baseH: 675,
    activeAspect: 16 / 9,
    fitMode: 'fit', // 'fit' shows the entire illustration cleanly inside the black frame; users can zoom out to 78% or zoom in/fill anytime
    userChoseFitMode: false,
    pointers: new Map(),
    pointerStart: null,
    pointerStartedOnInteractive: false,
    pinchStartDist: 0,
    pinchStartScale: 1,
    dragMoved: false,
    lastCenter: null,
    lastTapTs: 0,
    lastTapPos: null,
    lastExpressCarHandledTs: 0,
    resizeObserver: null,
  };

  let toastTimer = null;
  function showToast(msg) {
    state.toast = msg;
    renderToastSlot();
    if (toastTimer) clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
      state.toast = null;
      renderToastSlot();
    }, 2600);
  }

  function renderToastSlot() {
    const slot = document.getElementById('toast-slot');
    if (slot) {
      slot.innerHTML = state.toast ? `<div id="floating-toast" class="floating-toast">${state.toast}</div>` : '';
    }
  }

  function archiveDialogueEntry(d) {
    if (!d || !d.text) return;
    if (!Array.isArray(state.dialogueHistory)) state.dialogueHistory = [];
    const latest = state.dialogueHistory[0];
    if (latest && latest.speaker === d.speaker && latest.text === d.text) return;
    const roomTitle =
      state.screen === 'WORLD_MAP'
        ? 'Faraday Falls Valley'
        : (ROOMS[state.roomId]?.title || 'Faraday Falls');
    state.dialogueHistory.unshift({
      id: `dlg_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
      roomTitle,
      speaker: d.speaker || 'Narrator',
      text: d.text,
      timestamp: Date.now(),
    });
    if (state.dialogueHistory.length > 50) {
      state.dialogueHistory = state.dialogueHistory.slice(0, 50);
    }
  }

  function archiveCurrentDialogue() {
    if (state.dialogue) {
      archiveDialogueEntry(state.dialogue);
    }
  }

  function showDialogue(speaker, text, extra = {}) {
    archiveCurrentDialogue();
    state.dialogueQueue = [];
    state.dialogueMinimized = false;
    state.dialogue = { speaker, text, ...extra };
    state.storyTicker = text;
  }

  function showDialogueSequence(steps) {
    if (!Array.isArray(steps) || !steps.length) return;
    archiveCurrentDialogue();
    const [first, ...rest] = steps;
    state.dialogueMinimized = false;
    state.dialogue = { ...first };
    state.dialogueQueue = rest.map((s) => ({ ...s }));
    state.storyTicker = first.text;
  }

  function advanceOrDismissDialogue() {
    archiveCurrentDialogue();
    if (Array.isArray(state.dialogueQueue) && state.dialogueQueue.length > 0) {
      const next = state.dialogueQueue.shift();
      state.dialogue = next;
      state.dialogueMinimized = false;
      state.storyTicker = next.text;
      soundFx.playChime();
    } else {
      state.dialogue = null;
      state.dialogueMinimized = false;
    }
    persistState();
    render();
  }

  function dismissDialogue() {
    archiveCurrentDialogue();
    state.dialogue = null;
    state.dialogueQueue = [];
    state.dialogueMinimized = false;
    persistState();
    render();
  }

  function reopenDialogueById(entryId) {
    const entry = (state.dialogueHistory || []).find((e) => e.id === entryId);
    if (!entry) return;
    state.modal = null;
    state.dialogueQueue = [];
    state.dialogueMinimized = false;
    state.dialogue = { speaker: entry.speaker, text: entry.text };
    state.storyTicker = entry.text;
    soundFx.playChime();
    render();
  }

  function addJournal(roomTitle, title, body) {
    if (state.journal.some((e) => e.title === title)) return;
    state.journal.unshift({ roomTitle, title, body });
  }

  function auditHotspots(hotspots, maxOverlapRatio = 0.38) {
    const list = Array.isArray(hotspots) ? hotspots : [];
    const issues = [];
    const rects = list.map((h) => ({
      h,
      left: h.x - h.w * 0.5,
      top: h.y - h.h * 0.5,
      right: h.x + h.w * 0.5,
      bottom: h.y + h.h * 0.5,
      area: Math.max(0.0001, h.w * h.h),
    }));
    const tol = 0.015;
    rects.forEach((r) => {
      if (r.left < -tol || r.top < -tol || r.right > 1 + tol || r.bottom > 1 + tol) {
        issues.push({
          hotspotId: r.h.id,
          otherHotspotId: null,
          reason: `Out of bounds (${Math.round(r.left * 100)}..${Math.round(r.right * 100)}%, ${Math.round(r.top * 100)}..${Math.round(r.bottom * 100)}%)`,
        });
      }
      if (r.h.w < 0.04 || r.h.h < 0.04) {
        issues.push({
          hotspotId: r.h.id,
          otherHotspotId: null,
          reason: `Hitbox too small (${Math.round(r.h.w * 100)}x${Math.round(r.h.h * 100)}%)`,
        });
      }
    });
    for (let i = 0; i < rects.length; i += 1) {
      for (let j = i + 1; j < rects.length; j += 1) {
        const a = rects[i];
        const b = rects[j];
        const ix = Math.min(a.right, b.right) - Math.max(a.left, b.left);
        const iy = Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top);
        if (ix <= 0 || iy <= 0) continue;
        const inter = ix * iy;
        const ratio = inter / Math.min(a.area, b.area);
        if (ratio > maxOverlapRatio) {
          issues.push({
            hotspotId: a.h.id,
            otherHotspotId: b.h.id,
            reason: `Overlaps ${b.h.id} by ${Math.round(ratio * 100)}%`,
          });
        }
      }
    }
    return issues;
  }

  function projectHotspotToViewport(h) {
    const { vw, vh } = getStageViewportSize();
    const scaledW = cam.baseW * cam.scale;
    const scaledH = cam.baseH * cam.scale;
    const originX = (vw - scaledW) * 0.5 + cam.tx;
    const originY = (vh - scaledH) * 0.5 + cam.ty;
    const left = originX + (h.x - h.w * 0.5) * scaledW;
    const top = originY + (h.y - h.h * 0.5) * scaledH;
    const right = originX + (h.x + h.w * 0.5) * scaledW;
    const bottom = originY + (h.y + h.h * 0.5) * scaledH;
    return { left, top, right, bottom, area: Math.max(1, (right - left) * (bottom - top)) };
  }

  function rectIntersectionArea(a, b) {
    const ix = Math.min(a.right, b.right) - Math.max(a.left, b.left);
    const iy = Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top);
    return ix > 0 && iy > 0 ? ix * iy : 0;
  }

  function computeDialogueDockZone(meta) {
    const { vw, vh } = getStageViewportSize();
    if (vw <= 0 || vh <= 0) return 'bottom';
    const hotspots = Array.isArray(meta?.hotspots) ? meta.hotspots : [];
    let protectedSpots = [];
    if (state.hintTargetId) {
      const hinted = hotspots.find((h) => h.id === state.hintTargetId);
      if (hinted) protectedSpots = [hinted];
    }
    if (!protectedSpots.length) {
      protectedSpots = hotspots.filter(
        (h) =>
          h.badgeType === 'required' ||
          h.isDoorLike ||
          h.kind === 'TRANSITION' ||
          h.kind === 'ENTER_INTERIOR' ||
          h.kind === 'MUDROOM_SYSTEM' ||
          (h.kind === 'MUDROOM_DROP' && !!state.mudroom.selected)
      );
    }
    if (!protectedSpots.length) protectedSpots = hotspots;
    if (!protectedSpots.length) return 'bottom';

    const cardW = Math.min(vw * 0.92, 620);
    const cardH = Math.max(106, Math.min(188, vh * 0.24));
    const cardLeft = (vw - cardW) * 0.5;
    const cardRight = cardLeft + cardW;
    const topReserve = 12;
    const bottomTrayReserve = state.screen === 'WORLD_MAP' ? 64 : 112;

    const topCand = { left: cardLeft, top: topReserve, right: cardRight, bottom: Math.min(vh, topReserve + cardH) };
    const botCand = {
      left: cardLeft,
      top: Math.max(0, vh - bottomTrayReserve - cardH),
      right: cardRight,
      bottom: Math.max(0, vh - bottomTrayReserve),
    };

    const projected = protectedSpots.map((h) => projectHotspotToViewport(h));
    const botOverlap = projected.reduce((acc, r) => acc + rectIntersectionArea(r, botCand), 0);
    const topOverlap = projected.reduce((acc, r) => acc + rectIntersectionArea(r, topCand), 0);

    if (botOverlap <= 1) return 'bottom';
    if (topOverlap <= 1) return 'top';

    const totalArea = Math.max(1, projected.reduce((acc, r) => acc + r.area, 0));
    const bestOverlap = Math.min(botOverlap, topOverlap);
    if (bestOverlap / totalArea > 0.45 && vh < 440) {
      return 'corner';
    }
    return topOverlap < botOverlap ? 'top' : 'bottom';
  }

  function updateFloatingDialogueDockPosition() {
    // Dialogue is docked cleanly inside the dedicated black bottom console below the image,
    // so it never overlaps any room artwork or interactive hotspot.
    const slot = document.getElementById('dialogue-float-slot');
    if (!slot) return;
    slot.classList.remove('is-dock-top');
    slot.classList.add('is-dock-bottom');
  }

  function getEdgePanTargets() {
    if (state.screen !== 'PLAYING' || state.viewingExterior || state.express.isActive) {
      return { left: null, right: null };
    }
    const activeInline = getActiveInlineGame();
    if (activeInline) {
      if (activeInline.type === 'PANTRY_DASH' && !activeInline.complete) {
        return {
          left: { kind: 'pantry-spin', target: '-1', label: 'Prev Bay' },
          right: { kind: 'pantry-spin', target: '1', label: 'Next Bay' },
        };
      }
      return { left: null, right: null };
    }
    if (state.roomId === 'SMART_HOUSE') {
      const isStory = state.gameMode === 'STORY' && typeof isStageUnlocked === 'function';
      const view = state.smartHouseView || 'LIVING_HEARTH';
      if (view === 'KITCHEN_PANTRY') {
        const rightTarget =
          isStory && !isStageUnlocked(state.ch1, 'DINING_ROOM')
            ? { kind: 'smart', target: 'LIVING_HEARTH', label: 'Living Room' }
            : { kind: 'smart', target: 'GREAT_ROOM', label: 'Great Room' };
        return { left: null, right: rightTarget };
      }
      if (view === 'GREAT_ROOM') {
        return {
          left: { kind: 'smart', target: 'KITCHEN_PANTRY', label: 'Kitchen' },
          right: { kind: 'smart', target: 'LIVING_HEARTH', label: 'Living Room' },
        };
      }
      if (view === 'LIVING_HEARTH') {
        let left = null;
        if (!isStory) {
          left = { kind: 'smart', target: 'GREAT_ROOM', label: 'Great Room' };
        } else if (isStageUnlocked(state.ch1, 'DINING_ROOM')) {
          left = { kind: 'smart', target: 'GREAT_ROOM', label: 'Dining Room' };
        } else if (isStageUnlocked(state.ch1, 'KITCHEN')) {
          left = { kind: 'smart', target: 'KITCHEN_PANTRY', label: 'Kitchen' };
        }
        const right =
          !isStory || isStageUnlocked(state.ch1, 'UPSTAIRS_HALLWAY')
            ? { kind: 'smart', target: 'UPSTAIRS_HALLWAY', label: 'Upstairs' }
            : null;
        return { left, right };
      }
      if (view === 'UPSTAIRS_HALLWAY') {
        return {
          left: { kind: 'smart', target: 'LIVING_HEARTH', label: 'Living Room' },
          right: null,
        };
      }
    }
    if (state.roomId === 'KIDS_WING') {
      const view = state.kidsWingView || 'AURORA_LAB';
      if (view === 'AURORA_LAB') {
        return {
          left: null,
          right: { kind: 'kids', target: 'OCEAN_BATHROOM', label: 'Ocean Bath' },
        };
      }
      if (view === 'OCEAN_BATHROOM') {
        return {
          left: { kind: 'kids', target: 'AURORA_LAB', label: 'Aurora Lab' },
          right: { kind: 'kids', target: 'STARRY_NEST', label: 'Starry Nest' },
        };
      }
      if (view === 'STARRY_NEST') {
        return {
          left: { kind: 'kids', target: 'OCEAN_BATHROOM', label: 'Ocean Bath' },
          right: null,
        };
      }
    }
    return { left: null, right: null };
  }

  function triggerEdgePanAnimation(dir) {
    const worldEl = document.getElementById('scene-world');
    if (!worldEl) return;
    worldEl.classList.remove('is-pan-from-left', 'is-pan-from-right');
    void worldEl.offsetWidth;
    worldEl.classList.add(dir === 'left' ? 'is-pan-from-left' : 'is-pan-from-right');
    setTimeout(() => {
      const el = document.getElementById('scene-world');
      if (el) el.classList.remove('is-pan-from-left', 'is-pan-from-right');
    }, 280);
  }

  function getActiveSceneMeta() {
    if (state.screen === 'WORLD_MAP') {
      return {
        title: 'Faraday Falls Valley',
        subtitle: 'Tap any landmark pin to visit or explore',
        image: imgPath('img_world_faraday_map.jpg'),
        naturalW: 1920,
        naturalH: 1080,
        aspect: 1920 / 1080,
        effectId: 'OUTDOOR_SNOW',
        hotspots: [],
      };
    }
    const room = ROOMS[state.roomId] || ROOMS.EXTERIOR;
    if (state.viewingExterior && room.exterior) {
      return {
        title: room.exterior.title,
        subtitle: room.exterior.subtitle,
        image: room.exterior.image,
        naturalW: room.exterior.naturalW || 1376,
        naturalH: room.exterior.naturalH || 768,
        aspect: room.exterior.aspect || 1376 / 768,
        effectId: 'OUTDOOR_SNOW',
        hotspots: room.exterior.hotspots,
      };
    }
    const activeInline = getActiveInlineGame();
    if (activeInline && activeInline.type === 'PANTRY_DASH') {
      const bay = INLINE_PANTRY_BAYS[activeInline.bayIdx] || INLINE_PANTRY_BAYS[0];
      return {
        title: `Sterling Rotating Pantry — ${bay.shortTab}`,
        subtitle: bay.title,
        image: imgPath(bay.img),
        naturalW: 1200,
        naturalH: 896,
        aspect: 1200 / 896,
        effectId: 'NONE',
        hotspots: [],
      };
    }
    const storySpots =
      state.gameMode === 'STORY' && getStoryModeHotspots
        ? getStoryModeHotspots(room.id, state.smartHouseView, state.ch1, state.viewingExterior)
        : null;

    if (room.id === 'SMART_HOUSE') {
      const sv = room.subViews[state.smartHouseView] || room.subViews.LIVING_HEARTH;
      const scopedHotspots = (room.hotspots || []).filter(
        (h) => !h.subView || h.subView === state.smartHouseView
      );
      return {
        title: `${room.title} — ${sv.label}`,
        subtitle: state.gameMode === 'STORY' ? 'Chapter 1: The House That Ate Dinner' : room.subtitle,
        image: sv.image,
        naturalW: sv.naturalW || room.naturalW || 1448,
        naturalH: sv.naturalH || room.naturalH || 1086,
        aspect: sv.aspect || room.aspect || 1448 / 1086,
        effectId: sv.effectId,
        hotspots: storySpots || scopedHotspots,
      };
    }
    if (room.id === 'KIDS_WING') {
      const sv = room.subViews[state.kidsWingView] || room.subViews.AURORA_LAB;
      const scopedHotspots = (room.hotspots || []).filter(
        (h) => !h.subView || h.subView === state.kidsWingView
      );
      return {
        title: `${room.title} — ${sv.label}`,
        subtitle: room.subtitle,
        image: sv.image,
        naturalW: sv.naturalW || room.naturalW || 1670,
        naturalH: sv.naturalH || room.naturalH || 942,
        aspect: sv.aspect || room.aspect || 1670 / 942,
        effectId: sv.effectId,
        hotspots: scopedHotspots,
      };
    }
    if (room.id === 'CLOCKWORK_MERCANTILE') {
      const aisle = GROCERY_AISLES.find((a) => a.id === state.groceryAisle) || GROCERY_AISLES[0];
      return {
        title: room.title,
        subtitle: `${room.subtitle} — ${aisle ? aisle.label : 'Cereal'}`,
        image: (aisle && aisle.image) || room.image,
        naturalW: room.naturalW || 1672,
        naturalH: room.naturalH || 941,
        aspect: room.aspect || 1672 / 941,
        effectId: room.effectId || 'GENERAL_GROCERY',
        hotspots: room.hotspots,
      };
    }
    return {
      title: room.title,
      subtitle: state.gameMode === 'STORY' && ['EXTERIOR', 'PORCH', 'MUDROOM'].includes(room.id)
        ? 'Chapter 1: The House That Ate Dinner'
        : room.subtitle,
      image: room.image,
      naturalW: room.naturalW || 1672,
      naturalH: room.naturalH || 941,
      aspect: room.aspect || 1672 / 941,
      effectId: room.effectId || 'NONE',
      hotspots: storySpots || room.hotspots,
    };
  }

  function getStageViewportSize() {
    const vp = document.getElementById('scene-viewport');
    if (vp && vp.clientWidth > 0 && vp.clientHeight > 0) {
      return { vw: vp.clientWidth, vh: vp.clientHeight };
    }
    return { vw: window.innerWidth, vh: window.innerHeight };
  }

  function applyStageFrame(aspect) {
    const stageEl = document.getElementById('stage-screen');
    const worldEl = document.getElementById('scene-world');
    const safeAspect = Number.isFinite(aspect) && aspect > 0.3 && aspect < 4 ? aspect : 16 / 9;
    cam.activeAspect = safeAspect;
    if (stageEl) {
      stageEl.style.setProperty('--stage-aspect', `${safeAspect.toFixed(6)}`);
      stageEl.style.setProperty('--stage-aspect-num', `${safeAspect.toFixed(6)}`);
      stageEl.classList.toggle('is-contained-stage', cam.fitMode === 'fit');
    }
    if (worldEl) {
      worldEl.style.aspectRatio = `${safeAspect.toFixed(6)}`;
    }
  }

  function computeSceneDimensions(aspect) {
    const safeAspect = Number.isFinite(aspect) && aspect > 0.3 && aspect < 4 ? aspect : cam.activeAspect || 16 / 9;
    applyStageFrame(safeAspect);
    const { vw, vh } = getStageViewportSize();
    let w, h;
    if (cam.fitMode === 'fit') {
      if (vw / vh > safeAspect) {
        h = vh;
        w = h * safeAspect;
      } else {
        w = vw;
        h = w / safeAspect;
      }
    } else {
      if (vw / vh < safeAspect) {
        h = vh;
        w = h * safeAspect;
      } else {
        w = vw;
        h = w / safeAspect;
      }
    }
    cam.baseW = Math.max(1, Math.round(w));
    cam.baseH = Math.max(1, Math.round(h));
  }

  function isStagePannable() {
    const { vw, vh } = getStageViewportSize();
    return cam.baseW * cam.scale > vw + 1.5 || cam.baseH * cam.scale > vh + 1.5;
  }

  function clampCamera() {
    const { vw, vh } = getStageViewportSize();
    const scaledW = cam.baseW * cam.scale;
    const scaledH = cam.baseH * cam.scale;
    const maxTx = Math.max(0, (scaledW - vw) / 2);
    const maxTy = Math.max(0, (scaledH - vh) / 2);
    cam.tx = Math.max(-maxTx, Math.min(maxTx, cam.tx));
    cam.ty = Math.max(-maxTy, Math.min(maxTy, cam.ty));
  }

  function applyCameraTransform() {
    const worldEl = document.getElementById('scene-world');
    const vp = document.getElementById('scene-viewport');
    if (!worldEl) return;
    worldEl.style.width = `${cam.baseW}px`;
    worldEl.style.height = `${cam.baseH}px`;
    worldEl.style.aspectRatio = `${(cam.activeAspect || 16 / 9).toFixed(6)}`;
    clampCamera();
    const isIdentity = Math.abs(cam.scale - 1) < 0.001 && Math.abs(cam.tx) < 0.5 && Math.abs(cam.ty) < 0.5;
    if (isIdentity) {
      // Avoid GPU bitmap rasterization blur at 1x scale so high-DPI displays render native crispness
      worldEl.style.transform = 'none';
      worldEl.classList.remove('is-transformed');
    } else {
      worldEl.style.transform = `translate3d(${cam.tx}px, ${cam.ty}px, 0) scale(${cam.scale})`;
      worldEl.classList.add('is-transformed');
    }
    if (vp) {
      vp.classList.toggle('is-pannable', isStagePannable());
    }
    updateFloatingDialogueDockPosition();
    const debugZoom = document.getElementById('debug-zoom-readout');
    if (debugZoom) {
      debugZoom.textContent = `${Math.round(cam.scale * 100)}%`;
    }
    const zoomFitBtn = document.getElementById('bottom-zoom-fit-btn');
    if (zoomFitBtn) {
      const isAtFit = Math.abs(cam.scale - 1) <= 0.04;
      zoomFitBtn.textContent = isAtFit ? 'Wide' : `Fit ${Math.round(cam.scale * 100)}%`;
    }
  }

  function resetCamera(aspect) {
    computeSceneDimensions(aspect);
    cam.scale = 1;
    cam.tx = 0;
    cam.ty = 0;
    applyCameraTransform();
  }

  function goToRoom(roomId, { showExterior = false } = {}) {
    const room = ROOMS[roomId];
    if (!room) return;
    stopInlineGame({ commit: true });
    archiveCurrentDialogue();
    state.screen = 'PLAYING';
    state.roomId = roomId;
    if (!state.unlockedBuildings.includes(roomId)) state.unlockedBuildings.push(roomId);
    if (!state.visitedRooms.includes(roomId)) state.visitedRooms.push(roomId);
    state.viewingExterior = showExterior && !!room.exterior;
    state.selectedItemId = null;
    state.hintTargetId = null;
    state.dialogue = null;
    state.dialogueQueue = [];
    state.dialogueMinimized = false;
    state.modal = null;
    state.express.isActive = false;
    state.express.selectedPlate = false;
    state.storyTicker = state.viewingExterior
      ? room.exterior.introStory
      : state.gameMode === 'STORY' && getCh1Objective
      ? getCh1Objective(state.ch1).text
      : room.introStory;
    soundFx.playChime();
    persistState();
    render();
    resetCamera(getActiveSceneMeta().aspect);
  }

  function openWorldMap() {
    stopInlineGame({ commit: true });
    archiveCurrentDialogue();
    state.screen = 'WORLD_MAP';
    state.dialogue = null;
    state.dialogueQueue = [];
    state.dialogueMinimized = false;
    state.modal = null;
    state.express.isActive = false;
    soundFx.playChime();
    render();
    resetCamera(1920 / 1080);
  }

  function resumeChapterOneLocation() {
    state.gameMode = 'STORY';
    const st = state.ch1.stage;
    if (st === 'ARRIVAL') {
      goToRoom('EXTERIOR');
    } else if (st === 'MUDROOM') {
      goToRoom('MUDROOM');
    } else if (st === 'LIVING_ROOM') {
      state.smartHouseView = 'LIVING_HEARTH';
      goToRoom('SMART_HOUSE');
    } else if (st === 'KITCHEN' || st === 'PANTRY') {
      state.smartHouseView = 'KITCHEN_PANTRY';
      goToRoom('SMART_HOUSE');
    } else if (st === 'DINING_ROOM') {
      state.smartHouseView = 'GREAT_ROOM';
      goToRoom('SMART_HOUSE');
    } else {
      state.smartHouseView = 'UPSTAIRS_HALLWAY';
      goToRoom('SMART_HOUSE');
    }
  }

  // ==================== CHAPTER 1 STORY MODE HANDLERS ====================
  function enterStoryLivingRoom() {
    const ch1 = state.ch1;
    state.smartHouseView = 'LIVING_HEARTH';
    goToRoom('SMART_HOUSE');
    if (!ch1.enteredLivingRoom) {
      ch1.enteredLivingRoom = true;
      showDialogueSequence([
        {
          speaker: 'Lyra Sterling',
          text: '"This is the absolute perfect spot for a Christmas tree."',
        },
        {
          speaker: 'Zoey Sterling',
          text: '"I was just thinking that!"',
        },
      ]);
      addJournal(
        'Sterling Living Room',
        'A Perfect Spot for a Christmas Tree',
        'Cathedral windows frame the snowy waterfall outside—and the living room is packed with intriguing switches, a tattered lab notebook on the coffee table, and a very suspicious sectional couch.'
      );
      persistState();
      render();
    }
  }

  function checkLivingRoomComplete() {
    const ch1 = state.ch1;
    if (ch1.stage === 'LIVING_ROOM' && ch1.notebookFound && ch1.flickerTriggered && ch1.stealthTvDiscovered) {
      ch1.stage = 'KITCHEN';
      return true;
    }
    return false;
  }

  function handleCh1PantryAction(action) {
    const ch1 = state.ch1;
    if (action === 'rotate') {
      ch1.pantryShelfIndex = ((ch1.pantryShelfIndex || 0) + 1) % PANTRY_SHELVES.length;
      if (typeof soundFx.playGearCarouselSpin === 'function') soundFx.playGearCarouselSpin();
      else soundFx.playChime();

      if (!ch1.pantryRotated) {
        ch1.pantryRotated = true;
        if (ch1.stage === 'KITCHEN' || ch1.stage === 'PANTRY') {
          ch1.stage = 'DINING_ROOM';
        }
        addOrganizedEntry(ch1, {
          id: 'manual_pantry',
          room: 'Kitchen & Pantry',
          controlName: 'Endless Pantry Side Button',
          instruction: 'Press the brass button inside the narrow doorway to glide deep shelves forward like a dry-cleaner rack. Shelf #3 holds the Brass Override Key.',
          category: 'practical',
        });
        addJournal(
          'Endless Pantry',
          'Spatial Folding or Stolen Garage?',
          'The narrow pantry doorway opens onto an impossibly deep motorized track of softly lit shelves.'
        );
        state.modal = null;
        showDialogue(
          'Finn Sterling',
          '"Okay, I officially need to see the blueprints for this place. Either the previous owner mastered spatial folding, or he stole half the neighbor\'s garage."',
          {
            actionLabel: 'Step Into Dining Room ▸',
            actionType: 'CH1_GOTO_DINING',
          }
        );
      } else {
        showToast(`Rotated to ${PANTRY_SHELVES[ch1.pantryShelfIndex].name}`);
      }
      persistState();
      render();
      return;
    }

    if (action === 'spices') {
      ch1.pantrySpicesInspected = true;
      soundFx.playChime();
      addOrganizedEntry(ch1, {
        id: 'manual_spice_carousel',
        room: 'Endless Pantry',
        controlName: 'Rotating Spice Carousel',
        instruction: 'Optional kitchen delight: a concentric brass turntable that brings winter baking spices right to hand.',
        category: 'optional',
      });
      showToast('🌿 Spice carousel spun! Cinnamon, star anise, and cardamom smell wonderful.');
      persistState();
      render();
      return;
    }

    if (action === 'jars') {
      ch1.pantryJarsInspected = true;
      soundFx.playChime();
      showToast('🫙 Inspected jars & preserves! (More deep-pantry mysteries await in future chapters.)');
      persistState();
      render();
      return;
    }

    if (action === 'take-key') {
      if (!state.inventory.includes('BRASS_OVERRIDE_KEY') && !state.usedItems.includes('BRASS_OVERRIDE_KEY')) {
        state.inventory.push('BRASS_OVERRIDE_KEY');
        soundFx.playVictory();
        addJournal('Endless Pantry', 'Found: Brass Override Key!', ITEMS.BRASS_OVERRIDE_KEY.description);
        showToast('🗝️ Tucked Brass Override Key into your Coat Pocket!');
        persistState();
        render();
      }
      return;
    }

    if (action === 'to-dining') {
      state.modal = null;
      state.smartHouseView = 'GREAT_ROOM';
      ch1.enteredDiningRoom = true;
      soundFx.playChime();
      persistState();
      render();
      resetCamera(getActiveSceneMeta().aspect);
    }
  }

  function handleChapterOneAction(action) {
    const ch1 = state.ch1;
    switch (action) {
      case 'ADMIRE_DRIVEWAY':
        ch1.admiredDriveway = true;
        soundFx.playChime();
        addOrganizedEntry(ch1, {
          id: 'manual_driveway',
          room: 'Exterior',
          controlName: 'Heated Driveway',
          instruction: 'Automatically melts snow and ice under the gravel drive with gentle alpine steam.',
          category: 'practical',
        });
        showDialogue(
          'Heated Driveway & Twin Turrets',
          'Steam curls off the completely snow-free heated driveway while twin storybook turrets and light-blue siding gleam beneath the frozen waterfall. A nervous realtor waves from the front walkway!'
        );
        persistState();
        render();
        return;

      case 'MEET_REALTOR':
        ch1.admiredDriveway = true;
        ch1.metRealtor = true;
        soundFx.playChime();
        addJournal(
          'Arrival at Faraday Falls',
          'Meet the Realtor',
          'The previous owner was an eccentric scientist who wired the entire house with unlabeled buttons, levers, and switches—leaving a tattered lab notebook inside the living room.'
        );
        showDialogueSequence([
          {
            speaker: 'Realtor',
            text: 'Welcome to Faraday Falls! The previous owner was a brilliant—if deeply eccentric—scientist. He left his working lab notebook somewhere in the living room to help explain the house.',
          },
          {
            speaker: 'Realtor',
            text: '"The biggest issue is that the house is full of buttons, levers, and switches, and I\'m not totally sure what they all do."',
          },
          {
            speaker: 'Zoey Sterling',
            text: '"Don\'t worry, everyone. I\'ll handle this. I\'ll just test every single switch and button."',
            actionLabel: 'Head to Front Porch ▸',
            actionType: 'GOTO',
            actionPayload: 'PORCH',
          },
        ]);
        persistState();
        render();
        return;

      case 'GOTO_PORCH':
        if (!ch1.metRealtor) {
          soundFx.playSteamPuff();
          state.hintTargetId = 'ch1_realtor_arrival';
          showDialogue(
            'Realtor Waiting',
            'The realtor is waving from the left side of the heated driveway with the house keys and an important warning—talk to the realtor before heading inside!'
          );
          render();
          return;
        }
        goToRoom('PORCH');
        return;

      case 'ENTER_MUDROOM':
        if (ch1.stage === 'ARRIVAL') ch1.stage = 'MUDROOM';
        goToRoom('MUDROOM');
        if (!ch1.realtorMudroomWarned) {
          ch1.realtorMudroomWarned = true;
          showDialogue(
            'Realtor',
            'Quick warning before anyone touches that glowing wall panel! Put away EVERY coat, mitten, scarf, and snowy boot onto the hooks, upper cubbies, and floor tiles first—trust me on this one!'
          );
          persistState();
          render();
        }
        return;

      case 'ADMIRE_LIVING_WINDOWS':
        soundFx.playChime();
        showDialogueSequence([
          {
            speaker: 'Lyra Sterling',
            text: '"This is the absolute perfect spot for a Christmas tree."',
          },
          {
            speaker: 'Zoey Sterling',
            text: '"I was just thinking that!"',
          },
        ]);
        render();
        return;

      case 'FIND_NOTEBOOK':
        if (!ch1.notebookFound) {
          ch1.notebookFound = true;
          if (!state.inventory.includes('SMART_HOUSE_MANUAL') && !state.usedItems.includes('SMART_HOUSE_MANUAL')) {
            state.inventory.push('SMART_HOUSE_MANUAL');
          }
          addOrganizedEntry(ch1, {
            id: 'manual_notebook',
            room: 'Living Room',
            controlName: "Scientist's Lab Notebook",
            instruction: 'Found on the coffee table! Chaotic equations, doodles, and crossed-out math—but buried inside are real clues about the hearth, Stealth TV, pantry key, and unlabeled switches.',
            category: 'practical',
          });
          addJournal(
            'Sterling Living Room',
            'Located the Tattered Lab Notebook',
            'A chaotic working lab notebook full of equations, doodles, arrows, and a torn "Never clean the ████" warning—now permanently accessible in your coat pocket and top bar!'
          );
          const unlockedKitchen = checkLivingRoomComplete();
          soundFx.playVictory();
          showDialogue(
            'Found: Tattered Lab Notebook! 📓',
            unlockedKitchen
              ? 'You scoop up the scientist’s chaotic working lab notebook from the coffee table—crammed with equations, doodles, arrows, and buried clues! Living Room mastered—the Kitchen is now unlocked!'
              : 'You scoop up the scientist’s chaotic working lab notebook from the coffee table! Instead of a tidy manual, it is packed with equations, crossed-out math, doodles, arrows, and buried clues. Open it anytime from your Coat Pocket or top bar!',
            {
              actionLabel: 'Inspect Lab Notebook 📓',
              actionType: 'OPEN_NOTEBOOK',
            }
          );
          persistState();
          render();
        } else {
          state.modal = { type: 'LAB_NOTEBOOK' };
          soundFx.playChime();
          render();
        }
        return;

      case 'TOGGLE_FIREPLACE':
        ch1.fireplaceActivated = true;
        state.fireplaceLit = true;
        if (ch1.overheadLightsOn && !ch1.flickerTriggered) {
          ch1.flickerTriggered = true;
          anim.livingRoomFlickerStart = performance.now();
          soundFx.playVictory();
          addOrganizedEntry(ch1, {
            id: 'manual_hearth_lights',
            room: 'Living Room',
            controlName: 'Fireplace Button & Overhead Lights',
            instruction: 'Ignites a full hearth fire in half a second. Running fireplace + overhead lights triggers a brief 1-second dim and flame flicker before blazing steady.',
            category: 'practical',
          });
          addJournal(
            'Sterling Living Room',
            'Instant Hearth & Mysterious Flicker',
            'When the fireplace and overhead lights came on together, the room briefly dimmed and flickered before warming up to full brilliance.'
          );
          const unlockedKitchen = checkLivingRoomComplete();
          showDialogueSequence([
            {
              speaker: 'Living Room Hearth',
              text: 'WHOOSH! Golden fire leaps to life in half a second—then for one eerie heartbeat, the overhead lights dim and the flames flicker before blazing back warm and bright!',
            },
            {
              speaker: 'Finn Sterling',
              text: '"I take back half of what I said about the Benevolent Overlord. That is magnificent."',
              ...(unlockedKitchen
                ? { actionLabel: 'Explore Kitchen ▸', actionType: 'CH1_GOTO_KITCHEN' }
                : {}),
            },
          ]);
        } else {
          soundFx.playChime();
          showDialogue(
            'Instant Fireplace Button',
            ch1.flickerTriggered
              ? 'Crackling warmth radiates from the river-stone hearth at the flick of a switch!'
              : 'WHOOSH! A full golden fire leaps to life in half a second! Now try pressing the Overhead Lights Switch right below it.'
          );
        }
        persistState();
        render();
        return;

      case 'TOGGLE_OVERHEAD_LIGHTS':
        ch1.overheadLightsOn = true;
        if (ch1.fireplaceActivated && !ch1.flickerTriggered) {
          ch1.flickerTriggered = true;
          anim.livingRoomFlickerStart = performance.now();
          soundFx.playVictory();
          addOrganizedEntry(ch1, {
            id: 'manual_hearth_lights',
            room: 'Living Room',
            controlName: 'Fireplace Button & Overhead Lights',
            instruction: 'Ignites a full hearth fire in half a second. Running fireplace + overhead lights triggers a brief 1-second dim and flame flicker before blazing steady.',
            category: 'practical',
          });
          addJournal(
            'Sterling Living Room',
            'Instant Hearth & Mysterious Flicker',
            'When the fireplace and overhead lights came on together, the room briefly dimmed and flickered before warming up to full brilliance.'
          );
          const unlockedKitchen = checkLivingRoomComplete();
          showDialogueSequence([
            {
              speaker: 'Living Room Lighting',
              text: 'CLICK! Overhead cathedral beams flood the room—then for one mysterious heartbeat, every bulb dims and the hearth fire dips before flaring back even warmer!',
            },
            {
              speaker: 'Finn Sterling',
              text: '"I take back half of what I said about the Benevolent Overlord. That is magnificent."',
              ...(unlockedKitchen
                ? { actionLabel: 'Explore Kitchen ▸', actionType: 'CH1_GOTO_KITCHEN' }
                : {}),
            },
          ]);
        } else {
          soundFx.playChime();
          showDialogue(
            'Overhead Lights Bank',
            ch1.flickerTriggered
              ? 'Warm recessed beams illuminate every carved timber beam overhead.'
              : 'CLICK! Warm overhead beams light up the timber ceiling! Now test the Fireplace Button just above it.'
          );
        }
        persistState();
        render();
        return;

      case 'INVESTIGATE_COUCH':
        ch1.couchInvestigated = true;
        soundFx.playChime();
        showDialogue(
          'Zoey Sterling',
          '"My turn to test the couch!"\n\nZoey flops onto the plush sectional—and her elbow brushes a tiny hidden brass button tucked right inside the armrest seam!'
        );
        persistState();
        render();
        return;

      case 'TOGGLE_STEALTH_TV': {
        ch1.stealthTvDeployed = !ch1.stealthTvDeployed;
        soundFx.playVictory();
        if (!ch1.stealthTvDiscovered && ch1.stealthTvDeployed) {
          ch1.stealthTvDiscovered = true;
          addOrganizedEntry(ch1, {
            id: 'manual_stealth_tv',
            room: 'Living Room',
            controlName: 'Couch Armrest Hidden Button (Stealth TV)',
            instruction: 'Press the hidden brass button tucked in the sectional armrest to lower or retract the motorized ceiling Stealth TV above the fireplace.',
            category: 'practical',
          });
          addJournal(
            'Sterling Living Room',
            'Stealth TV Discovered!',
            'A hidden button in the couch armrest smoothly lowers a secret television right out of the ceiling beams above the hearth.'
          );
          const unlockedKitchen = checkLivingRoomComplete();
          showDialogue(
            'Zoey Sterling',
            '"Mom! Dad! Did you see that?! We have a stealth TV!"',
            unlockedKitchen
              ? { actionLabel: 'Head Into the Kitchen ▸', actionType: 'CH1_GOTO_KITCHEN' }
              : {}
          );
        } else {
          showDialogue(
            'Motorized Stealth TV',
            ch1.stealthTvDeployed
              ? 'WHIRRR! The Stealth TV glides smoothly down over the stone hearth!'
              : 'WHIRRR-CLICK! The Stealth TV folds neatly back up into the ceiling beams without leaving a seam.'
          );
        }
        persistState();
        render();
        return;
      }

      case 'OPT_TELESCOPE':
        ch1.optTelescopeUsed = !ch1.optTelescopeUsed;
        soundFx.playChime();
        addOrganizedEntry(ch1, {
          id: 'manual_opt_telescope',
          room: 'Living Room',
          controlName: 'Window Brass Telescope (Star-Projector)',
          instruction: 'Optional wonder: tapping the eyepiece flips a brass prism that projects shimmering alpine constellations onto the cathedral ceiling!',
          category: 'optional',
        });
        showDialogue(
          'Star-Projector Telescope ★',
          ch1.optTelescopeUsed
            ? 'CLICK-SHIMMER! Turning the brass focus ring projects a twinkling dome of winter constellations across the timber ceiling! Pure optional scientist flair.'
            : 'Click! The brass prism folds away and the constellations fade softly back into the beams.'
        );
        persistState();
        render();
        return;

      case 'OPT_BOOKSHELF':
        ch1.optBookshelfUsed = true;
        soundFx.playChime();
        addOrganizedEntry(ch1, {
          id: 'manual_opt_bookshelf',
          room: 'Living Room',
          controlName: 'Self-Alphabetizing Bookshelf Lever',
          instruction: 'Optional contraption: pulling the brass lever makes every hardcover rattle and march back into strict alphabetical order by author!',
          category: 'optional',
        });
        showDialogue(
          'Self-Alphabetizing Bookshelf ★',
          'CLACK-CLACK-SHUFFLE! Every leather-bound volume slides forward an inch, swaps places with military precision, and snaps neatly back into strict alphabetical order! Finn grins: "Okay, I actually want one of those in my office."'
        );
        persistState();
        render();
        return;

      case 'OPT_ARMCHAIR':
        ch1.optArmchairUsed = true;
        soundFx.playSteamPuff();
        addOrganizedEntry(ch1, {
          id: 'manual_opt_armchair',
          room: 'Living Room',
          controlName: 'Pneumatic Cozy-Chair Footrest',
          instruction: 'Optional contraption: pressing the copper armrest stud fires a delightfully over-engineered cushioned footrest with a dramatic hiss!',
          category: 'optional',
        });
        showDialogue(
          'Pneumatic Cozy-Chair Footrest ★',
          'PSSHHT-BOING! A plush velvet footrest springs out with enough pneumatic enthusiasm to launch a throw pillow three feet into the air before catching it neatly! Zoey giggles: "10 out of 10 footrest."'
        );
        persistState();
        render();
        return;

      case 'TOGGLE_FAUCET':
        ch1.faucetOn = !ch1.faucetOn;
        ch1.faucetTested = true;
        soundFx.playWaterSplash();
        addOrganizedEntry(ch1, {
          id: 'manual_kitchen_faucet',
          room: 'Kitchen',
          controlName: 'Kitchen Sink Faucet',
          instruction: 'Optional discovery: dispenses completely ordinary, un-magical tap water. No lasers, no soda fountain, no secret chute.',
          category: 'optional',
        });
        showDialogue(
          'Zoey Sterling',
          ch1.faucetOn
            ? '"Oh, water. Well, that\'s disappointing."'
            : 'Click! Zoey shuts off the disappointingly ordinary kitchen sink faucet.'
        );
        persistState();
        render();
        return;

      case 'TEST_MYSTERY_SWITCHES':
        ch1.mysterySwitchesTested = true;
        soundFx.playChime();
        addOrganizedEntry(ch1, {
          id: 'manual_kitchen_switches',
          room: 'Kitchen',
          controlName: 'Under-Cabinet Brass Switch Bank',
          instruction: 'Optional gadget: plays a tiny musical chime while warming the copper tea kettle and brightening the baking lamps.',
          category: 'optional',
        });
        showDialogue(
          'Kitchen Mystery Switches ★',
          'DING-WHIR! Flipping the wall switches triggers a cheerful brass spice-grinder hum and lights up the copper range hood like a tiny stage—still no clue what the fourth toggle does!'
        );
        persistState();
        render();
        return;

      case 'INSPECT_UPPER_CABINETS':
        ch1.upperCabinetsTested = true;
        ch1.pantryDoorDiscovered = true;
        soundFx.playChime();
        showDialogue(
          'Lyra Sterling',
          '"Feet on the floor, please. We\'ve been here ten minutes; let\'s not test the gravity settings yet."\n\nJust to the left of the stove, a narrow wooden pantry door catches everyone\'s eye!'
        );
        persistState();
        render();
        return;

      case 'OPEN_ENDLESS_PANTRY':
        ch1.pantryDoorDiscovered = true;
        if (ch1.stage === 'KITCHEN') ch1.stage = 'PANTRY';
        state.modal = { type: 'ENDLESS_PANTRY' };
        soundFx.playChime();
        persistState();
        render();
        return;

      case 'ENTER_DINING_ROOM':
        state.smartHouseView = 'GREAT_ROOM';
        ch1.enteredDiningRoom = true;
        soundFx.playChime();
        persistState();
        render();
        resetCamera(getActiveSceneMeta().aspect);
        return;

      case 'PRESS_DINING_RED_BUTTON':
        if (!ch1.diningTableEaten) {
          ch1.diningRedButtonPressed = true;
          ch1.diningTableEaten = true;
          soundFx.playGearCarouselSpin ? soundFx.playGearCarouselSpin() : soundFx.playSteamPuff();
          addOrganizedEntry(ch1, {
            id: 'manual_dining_red_btn',
            room: 'Dining Room',
            controlName: 'Dining Table Large Red Button',
            instruction: 'CAUTION: Opens the center of the dining table, drops every plate, glass, and fork down into the pedestal, and seals the wood flush!',
            category: 'warning',
          });
          addJournal(
            'Dining Room',
            'The House That Ate Dinner!',
            'Pressing the large red button sent every plate, cup, and fork straight down into the hollow pedestal while a spotless wooden tabletop slid seamlessly shut.'
          );
          showDialogueSequence([
            {
              speaker: 'Self-Cleaning Dining Table',
              text: 'WHIR-CLACK-SHHHK! The center panels glide apart, every plate, glass, and piece of silverware vanishes straight down into the pedestal, and a gleaming spotless tabletop seals shut without a seam!',
            },
            {
              speaker: 'Zoey Sterling',
              text: '"Uh... Mom? Where did everything go? Did the house just eat dinner?"',
            },
            {
              speaker: 'Lyra Sterling',
              text: '"It didn\'t eat it, sweetheart. It just... filed it away. We\'ll figure out how to get the plates back before we starve."',
            },
          ]);
          persistState();
          render();
        } else if (!ch1.diningPlatesRetrieved) {
          soundFx.playSteamPuff();
          showDialogue(
            'Large Red Button',
            'The dining tabletop is already sealed flush over the missing plates! Tap the seamless tabletop to investigate how to get the dishes back.'
          );
          render();
        } else {
          showDialogue(
            'Large Red Button (On Probation)',
            'The dishes are safely back on top of the table—better not press that big red button again until AFTER dessert!'
          );
          render();
        }
        return;

      case 'INVESTIGATE_DINING_TABLE':
        if (!ch1.diningTableEaten) {
          soundFx.playChime();
          showDialogue(
            'Grand Timber Dining Table',
            'A gleaming dining table set with plates, water glasses, and silverware sits beneath the bay window—and mounted right below the edge is an irresistibly large red button.'
          );
          render();
          return;
        }
        if (ch1.diningPlatesRetrieved) {
          soundFx.playChime();
          showDialogue(
            'Dining Table Restored ✓',
            'Every plate and glass is safely back on the dining table! Now head up the Living Room staircase to explore the Upstairs Hallway.',
            {
              actionLabel: 'Climb Stairs to Upstairs Hallway ▸',
              actionType: 'CH1_GOTO_UPSTAIRS',
            }
          );
          render();
          return;
        }
        ch1.diningTableInvestigated = true;
        const hasKey =
          state.inventory.includes('BRASS_OVERRIDE_KEY') ||
          state.usedItems.includes('BRASS_OVERRIDE_KEY');
        if (hasKey) {
          if (state.inventory.includes('BRASS_OVERRIDE_KEY')) {
            state.inventory = state.inventory.filter((id) => id !== 'BRASS_OVERRIDE_KEY');
            if (!state.usedItems.includes('BRASS_OVERRIDE_KEY')) state.usedItems.push('BRASS_OVERRIDE_KEY');
          }
          state.modal = {
            type: 'PUZZLE',
            payload: {
              puzzleType: 'SMART_HOUSE_PANEL',
              hotspot: {
                id: 'ch1_dining_table_surface',
                label: 'Dining Pedestal Reset Panel',
                puzzleType: 'SMART_HOUSE_PANEL',
                solvedMessage:
                  'WHIRRR-DING! The hidden pedestal lift rises smoothly, returning every spotless plate and fork to the dining table!',
              },
            },
          };
          soundFx.playChime();
          persistState();
          render();
        } else {
          soundFx.playSteamPuff();
          showDialogue(
            'Hidden Pedestal Reset Panel',
            'Peeking beneath the seamless tabletop, you spot a brass keyhole labeled "DISH RETRIEVAL OVERRIDE." Check the Lab Notebook (p. 17) or rotate to Shelf #3 inside the Endless Pantry to grab the Brass Override Key!',
            {
              actionLabel: 'Check Endless Pantry (Shelf #3) ▸',
              actionType: 'CH1_OPEN_PANTRY_FOR_KEY',
            }
          );
          persistState();
          render();
        }
        return;

      case 'CLIMB_STAIRS':
        state.smartHouseView = 'UPSTAIRS_HALLWAY';
        soundFx.playChime();
        if (!ch1.climbedStairs) {
          ch1.climbedStairs = true;
          showDialogue(
            'Lyra Sterling',
            '"Have fun, just don\'t launch us into orbit!"'
          );
        }
        persistState();
        render();
        resetCamera(getActiveSceneMeta().aspect);
        return;

      case 'UPSTAIRS_SWITCH_A':
        ch1.upstairsSwitchATested = true;
        soundFx.playChime();
        addOrganizedEntry(ch1, {
          id: 'manual_upstairs_chime',
          room: 'Upstairs Hallway',
          controlName: 'Brass Switch #1 (Linen Closet)',
          instruction: 'Optional gadget: chimes softly and puffs fresh alpine cedar air into the hallway linen closet.',
          category: 'optional',
        });
        showDialogue(
          'Brass Switch #1 ★',
          'DING-PFFFT! A soft chime rings and the linen closet vents a cozy breeze of lavender and cedar—still not the hallway light!'
        );
        persistState();
        render();
        return;

      case 'UPSTAIRS_SWITCH_B':
        ch1.upstairsSwitchBTested = true;
        soundFx.playChime();
        addOrganizedEntry(ch1, {
          id: 'manual_upstairs_vent',
          room: 'Upstairs Hallway',
          controlName: 'Brass Switch #2 (Hallway Vent)',
          instruction: 'Optional gadget: circulates warm fireplace heat up to the second-floor landing.',
          category: 'optional',
        });
        showDialogue(
          'Brass Switch #2 ★',
          'WHIRRR! A brass floor grate sighs warmly as cozy fireplace air drifts up the stairwell—try the center Hallway Light Switch next!'
        );
        persistState();
        render();
        return;

      case 'UPSTAIRS_HALLWAY_LIGHT':
        if (!ch1.ladderIncidentTriggered) {
          ch1.ladderIncidentTriggered = true;
          soundFx.playSteamPuff();
          addOrganizedEntry(ch1, {
            id: 'manual_ceiling_ladder',
            room: 'Upstairs Hallway',
            controlName: 'Center Unlabeled Wall Switch',
            instruction: 'WARNING: NOT the hallway light! Releases the spring-loaded heavy vintage wooden attic ladder straight out of the ceiling hatch!',
            category: 'warning',
          });
          addJournal(
            'Upstairs Hallway',
            'The Rogue Ceiling Ladder',
            'Trying to turn on the upstairs hallway light triggered a spring-loaded attic hatch—dropping a heavy wooden ladder right onto Zoey’s forehead!'
          );
          showDialogueSequence([
            {
              speaker: 'CLATTER-THWACK!',
              text: 'SNAP! Instead of a hallway lamp, a concealed ceiling hatch springs open—and a heavy vintage wooden ladder folds straight down with a loud THWACK!',
            },
            {
              speaker: 'Zoey Sterling',
              text: '"I was just trying to turn on the hallway light. The house... it hit me."\n\nQuick—grab the travel pack of tissues from Lyra\'s coat pocket on the right!',
            },
          ]);
          persistState();
          render();
        } else {
          showDialogue(
            'Spring-Loaded Ceiling Ladder',
            'The vintage wooden ceiling ladder is already folded down from the attic hatch—note to self: put bright red warning tape over that switch!'
          );
          render();
        }
        return;

      case 'FIND_TISSUES':
        ch1.tissuesFound = true;
        soundFx.playChime();
        showToast("🧻 Grabbed travel pack of tissues from Lyra's coat pocket!");
        showDialogue(
          'Travel Pack of Tissues',
          "You pull a soft travel pack of tissues from Lyra's coat pocket and fold them into a neat pad—tap Zoey to press them gently against her forehead!"
        );
        persistState();
        render();
        return;

      case 'APPLY_TISSUES':
        ch1.tissuesApplied = true;
        ch1.clinicUnlocked = true;
        ch1.chapterComplete = true;
        ch1.stage = 'COMPLETE';
        soundFx.playVictory();
        addOrganizedEntry(ch1, {
          id: 'manual_clinic_route',
          room: 'Faraday Falls Valley',
          controlName: "Dr. Arthur's Local Clinic",
          instruction: 'Located 15 minutes across town along Riverside Road—unlocked as the next Story Mode destination for Chapter 2!',
          category: 'practical',
        });
        addJournal(
          'Chapter 1 Complete',
          'Off to Dr. Arthur’s Local Clinic!',
          'With travel tissues pressed to Zoey’s brave forehead, the Sterlings put the Benevolent Overlord on timeout and head fifteen minutes across town toward Dr. Arthur’s Clinic.'
        );
        showDialogueSequence([
          {
            speaker: 'Zoey Sterling',
            text: '"Am I going to need stitches? Because if I get a scar, I\'m telling everyone at my new school I fought a bear."',
          },
          {
            speaker: 'Finn Sterling',
            text: '"A ceiling ladder is practically a bear in Faraday Falls."',
          },
          {
            speaker: 'Lyra Sterling',
            text: '"The Benevolent Overlord is officially on timeout."',
          },
          {
            speaker: 'Realtor',
            text: '"Oh dear—let\'s get her checked right away! Follow my car to Dr. Arthur\'s clinic cottage; it\'s just fifteen minutes across town."',
            actionLabel: 'Complete Chapter 1 ✨',
            actionType: 'OPEN_CH1_COMPLETE',
          },
        ]);
        persistState();
        render();
        return;
    }
  }

  // ==================== CONTEXTUAL HINT (SPOILER-FREE IN STORY CH. 1) ====================
  function triggerStoryHint() {
    const ch1 = state.ch1;
    soundFx.playChime();
    if (ch1.chapterComplete || ch1.stage === 'COMPLETE') {
      showDialogue(
        'Chapter 1 Tip 💡',
        "Chapter 1 is complete! Open the Valley Map to inspect Dr. Arthur's Clinic Cottage (your next destination for Chapter 2), or switch to Free Exploration anytime!"
      );
      render();
      return;
    }

    if (state.roomId === 'EXTERIOR') {
      if (!ch1.admiredDriveway) {
        state.hintTargetId = 'ch1_heated_driveway';
        showDialogue('Chapter 1 Tip 💡', 'Tap the steaming heated driveway to take in the Sterlings’ new house, then talk to the realtor on the left!');
      } else if (!ch1.metRealtor) {
        state.hintTargetId = 'ch1_realtor_arrival';
        showDialogue('Chapter 1 Tip 💡', 'Meet the nervous realtor standing on the left side of the front walkway!');
      } else {
        state.hintTargetId = 'ch1_exterior_porch';
        showDialogue('Chapter 1 Tip 💡', 'Tap the Front Porch & Door to head inside!');
      }
      render();
      return;
    }

    if (state.roomId === 'PORCH') {
      state.hintTargetId = 'porch_open_doorway';
      showDialogue('Chapter 1 Tip 💡', 'Tap the open wooden doorway to step into the Mudless Mudroom!');
      render();
      return;
    }

    if (state.roomId === 'MUDROOM') {
      const uncollected = MUDROOM_ITEMS.find((m) => !state.mudroom.collected.includes(m.id));
      if (uncollected) {
        state.hintTargetId = `mud_item_${uncollected.id}`;
        showDialogue('Chapter 1 Tip 💡', `Pick up the ${uncollected.name} in the mudroom first so it doesn't get soaked!`);
      } else if (state.mudroom.placed.length < MUDROOM_ITEMS.length) {
        const next = MUDROOM_ITEMS.find((m) => !state.mudroom.placed.includes(m.id));
        state.mudroom.selected = next.id;
        const zone = MUDROOM_ZONES[next.targetZone];
        state.hintTargetId = `mudroom_zone_${
          next.targetZone === 'CUBBY_BASKETS' ? 'cubbies' : next.targetZone === 'COAT_HOOKS' ? 'hooks' : 'floor'
        }`;
        showDialogue('Chapter 1 Tip 💡', `Selected ${next.name}—now tap the glowing ${zone.label} to stow it away!`);
      } else if (!state.mudroom.systemActivated) {
        state.hintTargetId = 'mudroom_system_button';
        showDialogue('Chapter 1 Tip 💡', 'All 6 winter items are neatly stowed! Press the left wall SYSTEM START panel to run the self-cleaning floor!');
      } else {
        state.hintTargetId = 'mudroom_interior_door';
        showDialogue('Chapter 1 Tip 💡', 'Step through the right-hand doorway into the Living Room!');
      }
      render();
      return;
    }

    if (state.roomId === 'SMART_HOUSE') {
      if (ch1.stage === 'LIVING_ROOM') {
        if (state.smartHouseView !== 'LIVING_HEARTH') {
          state.smartHouseView = 'LIVING_HEARTH';
        }
        if (!ch1.notebookFound) {
          state.hintTargetId = 'ch1_notebook_coffee_table';
          showDialogue('Chapter 1 Tip 💡', 'Spot the tattered Scientist’s Lab Notebook resting on the round wooden coffee table!');
        } else if (!ch1.fireplaceActivated) {
          state.hintTargetId = 'ch1_fireplace_btn';
          showDialogue('Chapter 1 Tip 💡', 'Press the Fireplace Button near the left side of the hearth!');
        } else if (!ch1.overheadLightsOn) {
          state.hintTargetId = 'ch1_overhead_lights_btn';
          showDialogue('Chapter 1 Tip 💡', 'Now flip the Overhead Lights Switch right below the fireplace button!');
        } else if (!ch1.couchInvestigated) {
          state.hintTargetId = 'ch1_living_couch';
          showDialogue('Chapter 1 Tip 💡', 'Investigate the plush leather sectional couch on the bottom-left!');
        } else {
          state.hintTargetId = 'ch1_living_couch';
          showDialogue('Chapter 1 Tip 💡', 'Tap the sectional couch again to press the hidden brass button tucked into the armrest seam!');
        }
        render();
        return;
      }

      if (ch1.stage === 'KITCHEN' || ch1.stage === 'PANTRY') {
        if (state.smartHouseView !== 'KITCHEN_PANTRY') {
          state.smartHouseView = 'KITCHEN_PANTRY';
          resetCamera(getActiveSceneMeta().aspect);
        }
        if (!ch1.upperCabinetsTested) {
          state.hintTargetId = 'ch1_kitchen_upper_cabinets';
          showDialogue('Chapter 1 Tip 💡', 'Check out the tall Upper Cabinets (and test the kitchen faucet or switches for fun!), then open the narrow Pantry Door on the left!');
        } else {
          state.hintTargetId = 'ch1_pantry_door';
          showDialogue('Chapter 1 Tip 💡', 'Open the narrow wooden Pantry Door on the left and press its button to rotate the impossibly deep shelves!');
        }
        render();
        return;
      }

      if (ch1.stage === 'DINING_ROOM') {
        if (state.smartHouseView !== 'GREAT_ROOM') {
          state.smartHouseView = 'GREAT_ROOM';
          resetCamera(getActiveSceneMeta().aspect);
        }
        if (!ch1.diningTableEaten) {
          state.hintTargetId = 'ch1_dining_red_button';
          showDialogue('Chapter 1 Tip 💡', 'Spot the tempting Large Red Button mounted under the grand dining table!');
        } else if (!ch1.diningPlatesRetrieved) {
          const hasKey =
            state.inventory.includes('BRASS_OVERRIDE_KEY') ||
            state.usedItems.includes('BRASS_OVERRIDE_KEY');
          state.hintTargetId = 'ch1_dining_table_surface';
          showDialogue(
            'Chapter 1 Tip 💡',
            hasKey
              ? 'Tap the seamless dining tabletop to open the Dish Retrieval Reset Panel (check your Lab Notebook p. 17 for the 4-step order)!'
              : 'Tap the seamless dining tabletop to inspect it, and grab the Brass Override Key from Shelf #3 inside the Endless Pantry!'
          );
        }
        render();
        return;
      }

      if (ch1.stage === 'UPSTAIRS_HALLWAY') {
        if (state.smartHouseView !== 'UPSTAIRS_HALLWAY') {
          state.smartHouseView = 'UPSTAIRS_HALLWAY';
          resetCamera(getActiveSceneMeta().aspect);
        }
        if (!ch1.ladderIncidentTriggered) {
          state.hintTargetId = 'ch1_upstairs_ladder_switch';
          showDialogue('Chapter 1 Tip 💡', 'Try the center Hallway Light Switch on the upstairs landing!');
        } else if (!ch1.tissuesFound) {
          state.hintTargetId = 'ch1_travel_tissues';
          showDialogue('Chapter 1 Tip 💡', "Grab the travel pack of tissues from Lyra's coat pocket on the right!");
        } else {
          state.hintTargetId = 'ch1_help_zoey';
          showDialogue('Chapter 1 Tip 💡', "Tap Zoey to press the folded travel tissues gently against her forehead!");
        }
        render();
        return;
      }
    }

    showDialogue('Chapter 1 Tip 💡', getCh1Objective(ch1).text);
    render();
  }

  function triggerFluffHint() {
    if (state.gameMode === 'STORY' && !state.fluffRescued) {
      triggerStoryHint();
      return;
    }
    soundFx.playChime();
    const room = ROOMS[state.roomId];
    if (state.viewingExterior && room.exterior) {
      const door = room.exterior.hotspots.find((h) => h.kind === 'ENTER_INTERIOR');
      state.hintTargetId = door?.id || null;
      showDialogue('Fluff Hint ✨', 'Tap the glowing front entrance door to step inside!');
      render();
      return;
    }
    if (state.roomId === 'MUDROOM' && !state.mudroom.systemActivated) {
      const uncollected = MUDROOM_ITEMS.find((m) => !state.mudroom.collected.includes(m.id));
      if (uncollected) {
        state.hintTargetId = `mud_item_${uncollected.id}`;
        showDialogue('Fluff Hint ✨', `Spot the ${uncollected.name} in the mudroom and tap it to pick it up!`);
      } else if (state.mudroom.placed.length < MUDROOM_ITEMS.length) {
        const next = MUDROOM_ITEMS.find((m) => !state.mudroom.placed.includes(m.id));
        state.mudroom.selected = next.id;
        const zone = MUDROOM_ZONES[next.targetZone];
        state.hintTargetId = `mudroom_zone_${
          next.targetZone === 'CUBBY_BASKETS' ? 'cubbies' : next.targetZone === 'COAT_HOOKS' ? 'hooks' : 'floor'
        }`;
        showDialogue('Fluff Hint ✨', `I selected your ${next.name}! Now tap the glowing ${zone.label} to put it away!`);
      } else {
        state.hintTargetId = 'mudroom_system_button';
        showDialogue('Fluff Hint ✨', 'All 6 winter items are neatly stowed! Tap the left wall SYSTEM START panel!');
      }
      render();
      return;
    }

    const activeMeta = getActiveSceneMeta();
    const hotspots = activeMeta.hotspots || [];
    const allRoomHotspots = room.hotspots || [];
    const switchSubViewIfNeeded = (spot) => {
      if (!spot || !spot.subView) return;
      if (state.roomId === 'SMART_HOUSE' && state.smartHouseView !== spot.subView) {
        state.smartHouseView = spot.subView;
        resetCamera(getActiveSceneMeta().aspect);
      } else if (state.roomId === 'KIDS_WING' && state.kidsWingView !== spot.subView) {
        state.kidsWingView = spot.subView;
        resetCamera(getActiveSceneMeta().aspect);
      }
    };
    const rescue = allRoomHotspots.find((h) => h.kind === 'RESCUE_FLUFF' && !state.fluffRescued);
    if (rescue) {
      switchSubViewIfNeeded(rescue);
      state.hintTargetId = rescue.id;
      showDialogue('Hint ✨', 'Something snowy and shimmering is peeking outside the arched window on the right—tap it!');
      render();
      return;
    }
    const missingItemSpot =
      hotspots.find((h) => h.kind === 'FIND_ITEM' && !state.inventory.includes(h.itemId) && !state.usedItems.includes(h.itemId)) ||
      allRoomHotspots.find((h) => h.kind === 'FIND_ITEM' && !state.inventory.includes(h.itemId) && !state.usedItems.includes(h.itemId));
    if (missingItemSpot) {
      switchSubViewIfNeeded(missingItemSpot);
      state.hintTargetId = missingItemSpot.id;
      showDialogue('Fluff Hint ✨', `Check the ${missingItemSpot.label}—there's something useful tucked right there!`);
      render();
      return;
    }
    const puzzleSpot =
      hotspots.find((h) => h.kind === 'PUZZLE' && !state.solvedPuzzles.includes(h.puzzleType)) ||
      allRoomHotspots.find((h) => h.kind === 'PUZZLE' && !state.solvedPuzzles.includes(h.puzzleType));
    if (puzzleSpot) {
      switchSubViewIfNeeded(puzzleSpot);
      state.hintTargetId = puzzleSpot.id;
      showDialogue('Fluff Hint ✨', `Head over to the ${puzzleSpot.label} to solve this room's contraption!`);
      render();
      return;
    }
    const transSpot = hotspots.find((h) => h.kind === 'TRANSITION') || allRoomHotspots.find((h) => h.kind === 'TRANSITION');
    if (transSpot) {
      switchSubViewIfNeeded(transSpot);
      state.hintTargetId = transSpot.id;
      showDialogue('Fluff Hint ✨', `Tap "${transSpot.label}" to keep exploring!`);
      render();
      return;
    }
    showDialogue(
      'Fluff Hint ✨',
      'Everything in this room is sparkling and solved! Open the Rooms drawer or Valley Map to keep exploring Faraday Falls!'
    );
    render();
  }

  // ==================== HOTSPOT INTERACTION ====================
  function handleHotspotClick(hotspotId) {
    if (state.hintTargetId === hotspotId) state.hintTargetId = null;

    if (hotspotId.startsWith('mud_item_')) {
      const itemId = hotspotId.replace('mud_item_', '');
      const item = MUDROOM_ITEMS.find((m) => m.id === itemId);
      if (!item || state.mudroom.collected.includes(itemId)) return;
      state.mudroom.collected.push(itemId);
      state.mudroom.selected = itemId;
      soundFx.playChime();
      showToast(`Picked up ${item.name}! Tap ${MUDROOM_ZONES[item.targetZone].label}.`);
      state.storyTicker = `Holding ${item.name}! Tap the ${MUDROOM_ZONES[item.targetZone].label} to put it away.`;
      persistState();
      render();
      return;
    }

    const meta = getActiveSceneMeta();
    const h = meta.hotspots.find((x) => x.id === hotspotId);
    if (!h) return;

    switch (h.kind) {
      case 'CH1_ACTION':
        handleChapterOneAction(h.ch1Action);
        return;

      case 'TRANSITION':
        goToRoom(h.target);
        return;

      case 'ENTER_INTERIOR':
        state.viewingExterior = false;
        state.storyTicker = ROOMS[state.roomId].introStory;
        soundFx.playChime();
        persistState();
        render();
        resetCamera(getActiveSceneMeta().aspect);
        return;

      case 'EXIT_TO_EXTERIOR': {
        const curRoom = ROOMS[state.roomId];
        if (curRoom?.exterior) {
          state.viewingExterior = true;
          state.dialogue = null;
          state.storyTicker = curRoom.exterior.introStory;
          soundFx.playChime();
          persistState();
          render();
          resetCamera(getActiveSceneMeta().aspect);
        } else if (curRoom?.nextRoomId) {
          goToRoom(curRoom.nextRoomId);
        }
        return;
      }

      case 'MUDROOM_DROP': {
        const selId = state.mudroom.selected;
        if (!selId) {
          showDialogue(
            'Mudroom Organizer',
            `Pick up a winter item from the room (or tap one in your bottom tray), then tap ${MUDROOM_ZONES[h.zone].label}!`
          );
          render();
          return;
        }
        const item = MUDROOM_ITEMS.find((m) => m.id === selId);
        if (item.targetZone === h.zone) {
          state.mudroom.placed.push(selId);
          const remaining = state.mudroom.collected.filter((id) => !state.mudroom.placed.includes(id));
          state.mudroom.selected = remaining[0] || null;
          soundFx.playBell(state.mudroom.placed.length);
          const count = state.mudroom.placed.length;
          showToast(count === 6 ? 'All 6 items organized! Press SYSTEM START!' : `Stowed ${item.name}! (${count}/6)`);
          state.storyTicker =
            count === 6
              ? 'Every coat, mitten, and boot is neatly stowed! Press the left wall SYSTEM START panel!'
              : `Great job! ${item.name} is tucked into ${MUDROOM_ZONES[h.zone].label} (${count}/6).`;
          persistState();
        } else {
          soundFx.playSteamPuff();
          showDialogue(
            'Oops!',
            `${item.name} belongs in the ${MUDROOM_ZONES[item.targetZone].label}, not ${MUDROOM_ZONES[h.zone].label}!`
          );
        }
        render();
        return;
      }

      case 'MUDROOM_SYSTEM': {
        if (state.mudroom.placed.length < MUDROOM_ITEMS.length) {
          anim.mudroomFloodStart = performance.now();
          soundFx.playWaterSplash();
          showDialogue(
            'WHOOSH! Mudroom Wash!',
            `Splash! Pressing SYSTEM START before stowing all 6 winter items triggered a quick test rinse across the tiles—good thing your stowed items stayed safe! Put away all 6 items (${state.mudroom.placed.length}/6 done), then press SYSTEM START again.`
          );
        } else if (!state.mudroom.systemActivated) {
          anim.mudroomFloodStart = performance.now();
          state.mudroom.systemActivated = true;
          if (!state.solvedPuzzles.includes('MUDROOM_SYSTEM')) state.solvedPuzzles.push('MUDROOM_SYSTEM');
          soundFx.playWaterSplash();
          setTimeout(() => soundFx.playVictory(), 420);
          if (state.gameMode === 'STORY') {
            const ch1 = state.ch1;
            ch1.mudroomCompleted = true;
            if (ch1.stage === 'ARRIVAL' || ch1.stage === 'MUDROOM') {
              ch1.stage = 'LIVING_ROOM';
            }
            addOrganizedEntry(ch1, {
              id: 'manual_mudroom',
              room: 'Mudless Mudroom',
              controlName: 'SYSTEM START Floor-Wash Panel',
              instruction: 'Always stow coats on brass hooks, mittens/scarves in upper cubbies, and boots on floor sensors FIRST—then press SYSTEM START to wash and drain the floor.',
              category: 'practical',
            });
            addJournal(
              'The Mudless Mudroom',
              'Mudless Mudroom Mastered!',
              'With every coat, glove, and boot stowed cleanly, clean water swept across the tiles and vanished down the hidden drain—unlocking the Living Room!'
            );
            showDialogueSequence([
              {
                speaker: 'Self-Cleaning Mudroom Floor',
                text: 'WHOOOSH! Clean water rushes smoothly across the tiles, sweeps away every speck of snow and mud, and drains silently away—leaving the floor spotless and dry!',
              },
              {
                speaker: 'Realtor',
                text: '"Oh. I guess that\'s what they meant by \'mudless mudroom.\'"',
              },
              {
                speaker: 'Zoey Sterling',
                text: '"Can I keep investigating? For science?"',
              },
              {
                speaker: 'Lyra Sterling',
                text: '"For science."',
                actionLabel: 'Enter Living Room ▸',
                actionType: 'CH1_ENTER_LIVING',
              },
            ]);
          } else {
            addJournal(
              'The Mudless Mudroom',
              'Mudroom Mastered!',
              'All 6 winter items stowed cleanly—the Sterling Smart House warmed right up!'
            );
            showDialogue(
              'System Online!',
              'DING-CHIME! Clean water washes across the floor and drains away, unlocking the interior doorway! Tap the right door to enter the Sterling Smart House.',
              {
                actionLabel: 'Enter Smart House ▸',
                actionType: 'GOTO',
                actionPayload: 'SMART_HOUSE',
              }
            );
          }
          persistState();
        } else {
          showDialogue(
            'System Online',
            state.gameMode === 'STORY'
              ? 'The Mudless Mudroom floor is gleaming and dry—step through the right doorway into the Living Room!'
              : 'The Mudless Mudroom is dry, warm, and ready—head through the right doorway into the Smart House!'
          );
        }
        render();
        return;
      }

      case 'MUDROOM_EXIT':
        if (state.mudroom.systemActivated) {
          if (state.gameMode === 'STORY') {
            enterStoryLivingRoom();
          } else {
            goToRoom('SMART_HOUSE');
          }
        } else {
          soundFx.playSteamPuff();
          showDialogue(
            'Door Locked',
            'Stow all 6 winter items and press the left wall SYSTEM START panel to wash the floor and unlock the Living Room!'
          );
          render();
        }
        return;

      case 'SMART_FIREPLACE_BTN':
        state.fireplaceLit = !state.fireplaceLit;
        state.smartHouseView = 'LIVING_HEARTH';
        soundFx.playChime();
        showDialogue(
          'Instant Stone Hearth',
          state.fireplaceLit
            ? 'WHOOSH! A cozy alpine fire springs to life inside the river-stone hearth in half a second!'
            : 'Click! The smart fireplace dims smoothly to glowing embers.'
        );
        persistState();
        render();
        resetCamera(getActiveSceneMeta().aspect);
        return;

      case 'SMART_FIREPLACE_INSPECT':
        state.smartHouseView = 'LIVING_HEARTH';
        showDialogue(
          'Stone Fireplace',
          'Warm hearth flames dance behind the stone surround while snow falls gently outside the tall cathedral windows.'
        );
        render();
        resetCamera(getActiveSceneMeta().aspect);
        return;

      case 'SMART_PANTRY':
        state.smartHouseView = 'KITCHEN_PANTRY';
        state.pantryOpen = true;
        if (!state.inventory.includes('BRASS_OVERRIDE_KEY') && !state.usedItems.includes('BRASS_OVERRIDE_KEY')) {
          state.inventory.push('BRASS_OVERRIDE_KEY');
          soundFx.playVictory();
          addJournal('Sterling Smart House', 'Found: Brass Override Key!', ITEMS.BRASS_OVERRIDE_KEY.description);
          showDialogue(
            'Found: Brass Override Key! 🗝️',
            'Whirrr! The endless rotating wooden pantry glides forward, revealing a gleaming Brass Override Key! Use it on the dining table.'
          );
          persistState();
        } else {
          showDialogue(
            'Rotating Wooden Pantry',
            'Rows of gleaming spice jars and preserves spin lazily inside the impossibly deep pantry—want to play Rotating Pantry Ingredient Dash?',
            HOUSE_MINI_GAMES?.PANTRY_DASH
              ? {
                  actionLabel: '🍯 Play Pantry Dash',
                  actionType: 'OPEN_HOUSE_GAME',
                  actionPayload: 'PANTRY_DASH',
                }
              : {}
          );
        }
        render();
        resetCamera(getActiveSceneMeta().aspect);
        return;

      case 'KIDS_AURORA':
        state.kidsWingView = 'AURORA_LAB';
        soundFx.playChime();
        showDialogue(
          'Aurora Ceiling',
          'Shimmering emerald and violet northern lights ripple across the dome above glowing marine science tanks!'
        );
        render();
        resetCamera(getActiveSceneMeta().aspect);
        return;

      case 'KIDS_TUNNEL':
        state.kidsWingView = state.kidsWingView === 'STARRY_NEST' ? 'AURORA_LAB' : 'STARRY_NEST';
        soundFx.playChime();
        showDialogue(
          '25-Foot Secret Tunnel',
          state.kidsWingView === 'STARRY_NEST'
            ? 'You crawl right through the softly lit tunnel into the Starry Constellation Nest!'
            : 'You scoot back through the secret tunnel into the Aurora Marine Lab!'
        );
        render();
        resetCamera(getActiveSceneMeta().aspect);
        return;

      case 'KIDS_BUBBLES':
        state.kidsWingView = 'OCEAN_BATHROOM';
        state.bubblesActive = !state.bubblesActive;
        soundFx.playWaterSplash();
        showDialogue(
          'Bubble Bathroom! 🫧',
          state.bubblesActive
            ? 'BLOOP-BLOOP! Dry-touch vanilla rainbow bubbles drift everywhere beneath glowing jellyfish chandeliers!'
            : 'Click! The rainbow bubble dispenser pauses with a cheerful pop.',
          HOUSE_MINI_GAMES?.BUBBLE_POP
            ? {
                actionLabel: '🫧 Play Rainbow Bubble Pop',
                actionType: 'OPEN_HOUSE_GAME',
                actionPayload: 'BUBBLE_POP',
              }
            : {}
        );
        persistState();
        render();
        resetCamera(getActiveSceneMeta().aspect);
        return;

      case 'APOTHECARY_SALVE':
        state.apothecarySalveMixed = true;
        soundFx.playVictory();
        showDialogue(
          "Tom's Two-Rock Salve",
          'You grind fragrant lavender and two luminous mountain mineral flecks together in the stone mortar—a cool minty shimmer rises over the stained-glass counter!',
          HOUSE_MINI_GAMES?.APOTHECARY_BREW
            ? { actionLabel: '🧪 Brew Remedies', actionType: 'OPEN_HOUSE_GAME', actionPayload: 'APOTHECARY_BREW' }
            : {}
        );
        persistState();
        render();
        return;

      case 'MERCANTILE_SPIN': {
        const idx = (GROCERY_AISLES.findIndex((a) => a.id === state.groceryAisle) + 1) % GROCERY_AISLES.length;
        selectGroceryAisle(GROCERY_AISLES[idx].id);
        return;
      }

      case 'LAUNCH_EXPRESS':
        openWhistleStopMiniGame();
        return;

      case 'LORE': {
        soundFx.playChime();
        let loreExtra = {};
        if (h.id === 'sled_runner' && HOUSE_MINI_GAMES?.SLEDDING_RUN) {
          loreExtra = {
            actionLabel: '🛷 Ride the Sledding Hill',
            actionType: 'OPEN_HOUSE_GAME',
            actionPayload: 'SLEDDING_RUN',
          };
        } else if (h.id === 'kids_starry_dome' && HOUSE_MINI_GAMES?.CONSTELLATION_CONNECT) {
          loreExtra = {
            actionLabel: '✨ Trace Constellations',
            actionType: 'OPEN_HOUSE_GAME',
            actionPayload: 'CONSTELLATION_CONNECT',
          };
        } else if ((h.id === 'apoth_cellar' || h.id === 'apoth_herbs') && HOUSE_MINI_GAMES?.APOTHECARY_BREW) {
          loreExtra = {
            actionLabel: '🧪 Brew Remedies',
            actionType: 'OPEN_HOUSE_GAME',
            actionPayload: 'APOTHECARY_BREW',
          };
        } else if (
          (h.id === 'academy_moon_lab' || h.id === 'academy_main_hall' || h.id === 'academy_water_tower') &&
          HOUSE_MINI_GAMES?.MOON_LAB_CONTRAPTIONS
        ) {
          loreExtra = {
            actionLabel: '🔭 Enter Moon Lab',
            actionType: 'OPEN_HOUSE_GAME',
            actionPayload: 'MOON_LAB_CONTRAPTIONS',
          };
        }
        showDialogue(h.title, h.story, loreExtra);
        render();
        return;
      }

      case 'RESCUE_FLUFF':
        if (state.fluffRescued) {
          showDialogue('Fluff in Your Pocket 💙', 'Fluff peeks happily out of your warm coat pocket with sparkling sapphire eyes!');
        } else {
          state.fluffRescued = true;
          soundFx.playVictory();
          addJournal('The Rising Spoon', h.title, h.story);
          showDialogue(h.title + ' 💙', h.story);
          persistState();
        }
        render();
        return;

      case 'FIND_ITEM': {
        const item = ITEMS[h.itemId];
        if (state.inventory.includes(h.itemId) || state.usedItems.includes(h.itemId)) {
          if (item.clueText) {
            state.modal = { type: 'CLUE', payload: item };
          } else {
            showDialogue(h.label, `You already tucked the ${item.name} safely into your coat pocket!`);
          }
        } else {
          state.inventory.push(h.itemId);
          soundFx.playVictory();
          addJournal(ROOMS[state.roomId].title, h.title, item.clueText || h.story);
          showDialogue(
            h.title,
            h.story,
            item.clueText ? { actionLabel: 'Read Clue Note', actionType: 'CLUE', actionPayload: h.itemId } : {}
          );
          persistState();
        }
        render();
        return;
      }

      case 'CHOICE': {
        const ev = CHOICES[h.choiceId];
        if (!ev) return;
        if (state.choicesMade[h.choiceId]) {
          const chosen = state.choicesMade[h.choiceId];
          showDialogue(ev.speakerName, `${chosen.reaction}\n(Choice made: ${chosen.cheerTag})`);
        } else {
          state.modal = { type: 'CHOICE', payload: ev };
        }
        soundFx.playChime();
        render();
        return;
      }

      case 'PUZZLE': {
        if (state.solvedPuzzles.includes(h.puzzleType)) {
          showDialogue(`${h.label} Solved ✓`, h.solvedMessage);
          render();
          return;
        }
        if (h.requiresFluff && !state.fluffRescued) {
          soundFx.playSteamPuff();
          showDialogue(h.label, h.missingFluffPrompt);
          render();
          return;
        }
        const placed = state.placedByHotspot[h.id] || [];
        const remaining = (h.requiredItems || []).filter((id) => !placed.includes(id));
        if (remaining.length === 0) {
          state.modal = { type: 'PUZZLE', payload: { puzzleType: h.puzzleType, hotspot: h } };
          soundFx.playChime();
          render();
          return;
        }
        const equipped = state.selectedItemId;
        if (equipped && remaining.includes(equipped)) {
          placeItemOnHotspot(h, equipped);
          return;
        }
        const owned = remaining.find((id) => state.inventory.includes(id));
        if (owned) {
          const item = ITEMS[owned];
          showDialogue(h.label, `${h.missingPrompt}\n\nYou have ${item.name} in your pocket!`, {
            actionLabel: `Use ${item.shortName} ✨`,
            actionType: 'USE_ITEM',
            actionPayload: { hotspotId: h.id, itemId: owned },
          });
        } else {
          soundFx.playSteamPuff();
          showDialogue(h.label, h.missingPrompt);
        }
        render();
      }
    }
  }

  function placeItemOnHotspot(h, itemId) {
    const item = ITEMS[itemId];
    state.inventory = state.inventory.filter((id) => id !== itemId);
    if (!state.usedItems.includes(itemId)) state.usedItems.push(itemId);
    const placed = state.placedByHotspot[h.id] || [];
    state.placedByHotspot[h.id] = [...placed, itemId];
    state.selectedItemId = null;
    soundFx.playChime();

    const stillNeeded = (h.requiredItems || []).filter((id) => !state.placedByHotspot[h.id].includes(id));
    if (stillNeeded.length === 0) {
      state.dialogue = null;
      state.modal = { type: 'PUZZLE', payload: { puzzleType: h.puzzleType, hotspot: h } };
      showToast(`Used ${item.shortName}!`);
    } else {
      showDialogue(h.label, `Placed ${item.name}! You still need ${ITEMS[stillNeeded[0]].name}.`);
    }
    persistState();
    render();
  }

  function onPuzzleSolved(puzzleType) {
    if (!state.solvedPuzzles.includes(puzzleType)) {
      state.solvedPuzzles.push(puzzleType);
    }
    const hotspot = state.modal?.payload?.hotspot;
    state.modal = null;
    soundFx.playVictory();
    state.quarkEnergy = Math.min(100, state.quarkEnergy + 10);

    if (
      hotspot?.rewardItemId &&
      !state.inventory.includes(hotspot.rewardItemId) &&
      !state.usedItems.includes(hotspot.rewardItemId)
    ) {
      state.inventory.push(hotspot.rewardItemId);
    }

    const room = ROOMS[state.roomId];
    if (state.gameMode === 'STORY' && puzzleType === 'SMART_HOUSE_PANEL') {
      const ch1 = state.ch1;
      ch1.diningPlatesRetrieved = true;
      ch1.diningTableInvestigated = true;
      if (ch1.stage === 'DINING_ROOM') {
        ch1.stage = 'UPSTAIRS_HALLWAY';
      }
      addOrganizedEntry(ch1, {
        id: 'manual_dining_retrieve',
        room: 'Dining Room',
        controlName: 'Dish Retrieval Override Panel',
        instruction: 'Use the Brass Override Key from Pantry Shelf #3 and run the Lab Notebook safe reset order (Mudroom → Hearth → Stealth TV → Pantry) to bring dinner plates back up!',
        category: 'practical',
      });
      const msg =
        hotspot?.solvedMessage ||
        'WHIRRR-DING! The hidden pedestal lift glides back open, returning every spotless plate and fork to the dining table!';
      addJournal('Dining Room', 'Dishes Retrieved!', msg);
      showDialogue('Dishes Returned! 🍽️', msg, {
        actionLabel: 'Climb Stairs to Upstairs Hallway ▸',
        actionType: 'CH1_GOTO_UPSTAIRS',
      });
      persistState();
      render();
      return;
    }

    if (room.nextRoomId && ROOMS[room.nextRoomId] && !state.unlockedBuildings.includes(room.nextRoomId)) {
      state.unlockedBuildings.push(room.nextRoomId);
    }
    const msg = hotspot?.solvedMessage || 'Contraption calibrated!';
    addJournal(room.title, `${room.title}: Puzzle Solved!`, msg);

    if (puzzleType === 'RESONANT_RINGS') {
      showDialogue('Faraday Falls Aglow! ⭐', msg, {
        actionLabel: 'Read Holiday Finale ✨',
        actionType: 'FINALE',
      });
    } else {
      showDialogue(
        'Calibrated! ✨',
        msg,
        room.nextRoomId
          ? {
              actionLabel: `${room.exitLabel} ▸`,
              actionType: 'GOTO',
              actionPayload: room.nextRoomId,
            }
          : {}
      );
    }
    persistState();
    render();
  }

  function selectGroceryAisle(aisleId) {
    const aisle = GROCERY_AISLES.find((a) => a.id === aisleId);
    if (!aisle) return;
    const prevId = state.groceryAisle || 'CEREAL';
    const prevIdx = GROCERY_AISLES.findIndex((a) => a.id === prevId);
    const nextIdx = GROCERY_AISLES.findIndex((a) => a.id === aisleId);

    if (anim.grocerySpinTimer) {
      clearTimeout(anim.grocerySpinTimer);
      anim.grocerySpinTimer = null;
    }

    if (prevId !== aisleId) {
      // Shortest angular direction around the 6-sector cylindrical drum
      const diff = (nextIdx - prevIdx + GROCERY_AISLES.length) % GROCERY_AISLES.length;
      anim.grocerySpinDir = diff <= 3 ? 1 : -1;
      anim.grocerySpinPrevAisle = prevId;
      anim.grocerySpinSeq += 1;
      state.groceryAisle = aisleId;
      anim.grocerySpinStart = performance.now();
      if (typeof soundFx.playGearCarouselSpin === 'function') soundFx.playGearCarouselSpin();
      else soundFx.playChime();
      state.storyTicker = `CLACK-WHIRRR! [${aisle.label}]: ${aisle.summary}`;
      showToast(`Rotating to ${aisle.label}…`);
      anim.grocerySpinTimer = setTimeout(() => {
        anim.grocerySpinPrevAisle = null;
        anim.grocerySpinTimer = null;
        render();
      }, 1020);
    } else {
      anim.grocerySpinStart = performance.now();
      soundFx.playChime();
      state.storyTicker = `[${aisle.label}]: ${aisle.summary} Tap items on the shelf to inspect!`;
      showToast(`${aisle.label} aisle is ready!`);
    }

    persistState();
    render();
  }

  function handleMercantilePropClick(propId) {
    const prop = typeof getShelfPropById === 'function' ? getShelfPropById(propId) : null;
    if (!prop) return;
    if (prop.itemId && ITEMS[prop.itemId]) {
      const item = ITEMS[prop.itemId];
      if (state.inventory.includes(prop.itemId) || state.usedItems.includes(prop.itemId)) {
        if (item.clueText) {
          state.modal = { type: 'CLUE', payload: item };
        } else {
          showDialogue(prop.label, `You already tucked ${item.name} safely into your Coat Pocket!`);
        }
        soundFx.playChime();
      } else {
        state.inventory.push(prop.itemId);
        soundFx.playVictory();
        addJournal('Clockwork Mercantile', prop.title, item.clueText || prop.story);
        showDialogue(
          prop.title,
          prop.story,
          item.clueText ? { actionLabel: 'Read Clue Note', actionType: 'CLUE', actionPayload: prop.itemId } : {}
        );
        showToast(`Added ${item.shortName} to Coat Pocket!`);
        persistState();
      }
      render();
      return;
    }
    soundFx.playChime();
    showDialogue(prop.title, prop.story);
    render();
  }

  function openWhistleStopMiniGame() {
    state.express.isActive = true;
    state.dialogue = null;
    state.modal = null;
    if (
      state.express.targetDishes.every((d) => state.express.collectedDishes.includes(d)) &&
      state.express.emptyPlatesReturned >= 3
    ) {
      startNextExpressOrder(state.express);
    } else {
      soundFx.playChime();
    }
    state.storyTicker = state.express.feedback;
    render();
  }

  // ==================== RENDERING (ZERO-FLICKER PERSISTENT STAGE) ====================
  function render() {
    if (state.screen === 'TITLE') {
      if (mountedHouseGameKey && typeof unmountHouseMiniGame === 'function') {
        unmountHouseMiniGame();
        mountedHouseGameKey = null;
      }
      renderTitleScreen();
      return;
    }
    if (state.screen === 'FINALE') {
      if (mountedHouseGameKey && typeof unmountHouseMiniGame === 'function') {
        unmountHouseMiniGame();
        mountedHouseGameKey = null;
      }
      renderFinaleScreen();
      return;
    }
    renderStageScreen();
  }

  function renderTitleModalHtml() {
    if (!titleModal) return '';
    if (titleModal.type === 'BOOK_READER') {
      const chapters = Array.isArray(BOOK_CHAPTERS) && BOOK_CHAPTERS.length ? BOOK_CHAPTERS : [];
      if (!chapters.length) return '';
      const idx = Math.max(0, Math.min(chapters.length - 1, titleModal.chapterIndex || 0));
      const ch = chapters[idx];
      const roomTitle = ROOMS[ch.roomId]?.title || 'Faraday Falls';
      return `
        <div class="title-modal-backdrop" data-close-title-modal="backdrop" role="dialog" aria-modal="true" aria-label="Book Scenes Chapters 1 to 15 Reader">
          <div class="winter-modal-sheet">
            <div class="modal-header">
              <div>
                <h2 class="winter-modal-title">📖 Book Scenes — Chapters 1–15</h2>
                <p class="winter-modal-sub">Browse every illustrated Faraday Falls chapter and step directly into the scene.</p>
              </div>
              <button type="button" class="winter-close-btn" data-close-title-modal="button" aria-label="Close Book Scenes">✕</button>
            </div>
            <div class="chapter-pill-strip" role="tablist" aria-label="Chapters 1 to 15">
              ${chapters
                .map(
                  (c, i) => `
                <button type="button" class="chapter-pill ${i === idx ? 'active' : ''}" data-chapter-idx="${i}" role="tab" aria-selected="${i === idx}">
                  Ch ${c.num}
                </button>`
                )
                .join('')}
            </div>
            <div class="chapter-reader-card">
              <img class="chapter-reader-img" src="${ch.image}" alt="Chapter ${ch.num}: ${ch.title}" />
              <div class="chapter-reader-body">
                <div class="chapter-reader-badge">Chapter ${ch.num} • ${ch.tag}</div>
                <h3 class="chapter-reader-heading">${ch.title}</h3>
                <p class="chapter-reader-excerpt">${ch.excerpt}</p>
              </div>
            </div>
            <div class="chapter-nav-row">
              <button type="button" class="btn-secondary" data-chapter-nav="-1" ${idx === 0 ? 'disabled style="opacity:0.45;cursor:not-allowed"' : ''}>◀ Prev</button>
              <button type="button" class="btn-primary" data-visit-chapter-room="${ch.roomId}">✨ Visit ${roomTitle} ▸</button>
              <button type="button" class="btn-secondary" data-chapter-nav="1" ${idx === chapters.length - 1 ? 'disabled style="opacity:0.45;cursor:not-allowed"' : ''}>Next ▶</button>
            </div>
          </div>
        </div>
      `;
    }

    if (titleModal.type === 'PUZZLE_HUB') {
      const puzzles = Array.isArray(PUZZLE_DIRECTORY) ? PUZZLE_DIRECTORY : [];
      return `
        <div class="title-modal-backdrop" data-close-title-modal="backdrop" role="dialog" aria-modal="true" aria-label="Cozy Puzzles Selector">
          <div class="winter-modal-sheet">
            <div class="modal-header">
              <div>
                <h2 class="winter-modal-title">🧩 Cozy Puzzles & Mini-Games</h2>
                <p class="winter-modal-sub">Jump directly into any contraption, kitchen train rush, or rotating shop puzzle (${state.solvedPuzzles.length}/6 core puzzles solved).</p>
              </div>
              <button type="button" class="winter-close-btn" data-close-title-modal="button" aria-label="Close Cozy Puzzles">✕</button>
            </div>
            <div class="puzzle-hub-grid">
              ${puzzles
                .map((p) => {
                  const isSolved = !p.isMiniGame && !p.isInteractive && !p.houseMiniGame && state.solvedPuzzles.includes(p.id);
                  let badge = isSolved ? '✓ Solved' : 'Play ▸';
                  if (p.isMiniGame) {
                    badge = state.express.highScore > 0 ? `🏆 Best ${state.express.highScore}` : 'Arcade ▸';
                  } else if (p.houseMiniGame) {
                    const best = state.houseMiniGameBestScores?.[p.houseMiniGame] || 0;
                    badge = best > 0 ? `🏆 Best ${best}` : 'Cozy Play ▸';
                  } else if (p.isInteractive) {
                    badge = 'Explore ▸';
                  }
                  return `
                    <button type="button" class="puzzle-hub-card ${isSolved ? 'is-solved' : ''}" data-launch-puzzle="${p.id}">
                      <div class="puzzle-hub-top">
                        <span class="puzzle-hub-name">${p.icon} ${p.title}</span>
                        <span class="puzzle-hub-status">${badge}</span>
                      </div>
                      <div class="puzzle-hub-loc">${p.location}</div>
                      <div class="puzzle-hub-desc">${p.desc}</div>
                    </button>
                  `;
                })
                .join('')}
            </div>
            <button type="button" class="btn-secondary" data-close-title-modal="button">Back to Title Screen</button>
          </div>
        </div>
      `;
    }

    if (titleModal.type === 'PASSPORT') {
      return `
        <div class="title-modal-backdrop" data-close-title-modal="backdrop" role="dialog" aria-modal="true" aria-label="Faraday Falls Explorer's Stamp Passport">
          <div class="winter-modal-sheet passport-modal-sheet">
            ${renderPassportInnerHtml(true)}
          </div>
        </div>
      `;
    }
    return '';
  }

  function renderPassportInnerHtml(fromTitle) {
    const stamps = Array.isArray(PASSPORT_STAMPS) ? PASSPORT_STAMPS : [];
    const badges = Array.isArray(PASSPORT_BADGES) ? PASSPORT_BADGES : [];
    const unlockedStamps = new Set(state.unlockedPassportStamps || []);
    const unlockedBadges = new Set(state.unlockedPassportBadges || []);
    const collectedCount = stamps.filter((st) => {
      const sc = st.isExpress ? state.express.highScore || 0 : state.houseMiniGameBestScores?.[st.miniGame] || 0;
      return unlockedStamps.has(st.id) || sc > 0;
    }).length;
    const pct = stamps.length ? Math.round((collectedCount / stamps.length) * 100) : 0;

    return `
      <div class="modal-header">
        <div>
          <h2 class="winter-modal-title">🏆 Faraday Falls Explorer's Passport</h2>
          <p class="winter-modal-sub">${collectedCount}/${stamps.length} Stamps • ${unlockedBadges.size}/${badges.length} Badges Earned</p>
        </div>
        <button type="button" class="winter-close-btn" ${fromTitle ? 'data-close-title-modal="button"' : 'data-action="close-modal"'} aria-label="Close Explorer's Passport">✕</button>
      </div>
      <div class="house-progress-bar"><div class="house-progress-fill" style="width:${pct}%"></div></div>
      <div class="passport-section-label">Town &amp; Smart House Stamps</div>
      <div class="passport-stamp-list">
        ${stamps
          .map((st) => {
            const score = st.isExpress ? state.express.highScore || 0 : state.houseMiniGameBestScores?.[st.miniGame] || 0;
            const stamped = unlockedStamps.has(st.id) || score > 0;
            const stars = !stamped ? 0 : score >= st.gold ? 3 : score >= st.silver ? 2 : 1;
            const starsHtml = [0, 1, 2].map((i) => `<span class="passport-star ${i < stars ? 'lit' : ''}">★</span>`).join('');
            const scoreText = stamped ? (st.isExpress ? `Best: ${score} orders` : `Best: ${score} pts`) : 'Unstamped';
            return `
              <div class="passport-stamp-row ${stamped ? 'is-stamped' : ''}">
                <div class="passport-stamp-icon">${st.icon}</div>
                <div class="passport-stamp-info">
                  <div class="passport-stamp-title">${st.title}</div>
                  <div class="passport-stamp-sub">${st.location} • ${st.subtitle}</div>
                  <div class="passport-stamp-meta">${starsHtml} <span class="passport-score-lbl">${scoreText}</span></div>
                </div>
                <button type="button" class="btn-primary passport-play-btn" data-passport-play="${st.id}">Play ▸</button>
              </div>
            `;
          })
          .join('')}
      </div>
      <div class="passport-section-label">Collectible Milestone Badges</div>
      <div class="passport-badge-grid">
        ${badges
          .map((b) => {
            const earned = unlockedBadges.has(b.id);
            return `
              <div class="passport-badge-card ${earned ? 'is-earned' : ''}">
                <div class="passport-badge-ico">${earned ? b.icon : '🔒'}</div>
                <div>
                  <div class="passport-badge-title">${b.title}</div>
                  <div class="passport-badge-desc">${b.desc}</div>
                </div>
              </div>
            `;
          })
          .join('')}
      </div>
    `;
  }

  function renderOrnatePlaqueSvg(variant, gradId) {
    const isExplore = variant === 'explore';
    const isContinue = variant === 'continue';
    const fillTop = isContinue ? '#284166' : isExplore ? '#1A655A' : '#703816';
    const fillMid = isContinue ? '#192B47' : isExplore ? '#0F4740' : '#4D2109';
    const fillBot = isContinue ? '#0E1A2E' : isExplore ? '#072C28' : '#2E1103';
    const cornerDecor = isExplore
      ? `<g stroke="#E6BE6A" stroke-opacity="0.38" stroke-width="1.5" fill="none" stroke-linecap="round">
           <path d="M18,56 C28,42 42,44 48,54 M22,50 C22,38 32,34 38,42" />
           <path d="M382,56 C372,42 358,44 352,54 M378,50 C378,38 368,34 362,42" />
         </g>`
      : `<g stroke="#E7AD54" stroke-opacity="0.34" fill="none">
           <circle cx="26" cy="52" r="13" stroke-width="2.6" stroke-dasharray="3.5 2.5" />
           <circle cx="26" cy="52" r="6" stroke-width="1.6" />
           <circle cx="44" cy="58" r="8" stroke-width="2" stroke-dasharray="2.5 2" />
           <circle cx="374" cy="52" r="13" stroke-width="2.6" stroke-dasharray="3.5 2.5" />
           <circle cx="374" cy="52" r="6" stroke-width="1.6" />
           <circle cx="356" cy="58" r="8" stroke-width="2" stroke-dasharray="2.5 2" />
         </g>`;

    return `
      <svg class="plaque-frame-svg" viewBox="0 0 400 68" preserveAspectRatio="none" aria-hidden="true">
        <defs>
          <linearGradient id="${gradId}_bg" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stop-color="${fillTop}" />
            <stop offset="52%" stop-color="${fillMid}" />
            <stop offset="100%" stop-color="${fillBot}" />
          </linearGradient>
          <linearGradient id="${gradId}_rim" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0%" stop-color="#A97425" />
            <stop offset="28%" stop-color="#FFF0B8" />
            <stop offset="52%" stop-color="#D99B38" />
            <stop offset="76%" stop-color="#FFEA9E" />
            <stop offset="100%" stop-color="#9E681E" />
          </linearGradient>
          <linearGradient id="${gradId}_sheen" x1="0" y1="0" x2="1" y2="0">
            <stop offset="0%" stop-color="#FFF7D1" stop-opacity="0" />
            <stop offset="50%" stop-color="#FFF7D1" stop-opacity="0.95" />
            <stop offset="100%" stop-color="#FFF7D1" stop-opacity="0" />
          </linearGradient>
          <clipPath id="${gradId}_clip">
            <path d="M18,2 L382,2 A16,16 0 0 0 398,18 L398,50 A16,16 0 0 0 382,66 L18,66 A16,16 0 0 0 2,50 L2,18 A16,16 0 0 0 18,2 Z" />
          </clipPath>
        </defs>
        <g clip-path="url(#${gradId}_clip)">
          <path d="M18,2 L382,2 A16,16 0 0 0 398,18 L398,50 A16,16 0 0 0 382,66 L18,66 A16,16 0 0 0 2,50 L2,18 A16,16 0 0 0 18,2 Z" fill="url(#${gradId}_bg)" />
          <ellipse cx="200" cy="4" rx="165" ry="26" fill="#FFE6A3" fill-opacity="0.16" />
          ${cornerDecor}
        </g>
        <path d="M21,6.5 L379,6.5 A15,15 0 0 0 393.5,21 L393.5,47 A15,15 0 0 0 379,61.5 L21,61.5 A15,15 0 0 0 6.5,47 L6.5,21 A15,15 0 0 0 21,6.5 Z" fill="none" stroke="#F3C86A" stroke-opacity="0.38" stroke-width="1" />
        <path d="M18,2 L382,2 A16,16 0 0 0 398,18 L398,50 A16,16 0 0 0 382,66 L18,66 A16,16 0 0 0 2,50 L2,18 A16,16 0 0 0 18,2 Z" fill="none" stroke="url(#${gradId}_rim)" stroke-width="2.6" />
        <line x1="64" y1="2.2" x2="336" y2="2.2" stroke="url(#${gradId}_sheen)" stroke-width="2.4" stroke-linecap="round" />
        <line x1="88" y1="65.8" x2="312" y2="65.8" stroke="url(#${gradId}_sheen)" stroke-width="2" stroke-linecap="round" />
      </svg>
    `;
  }

  function renderTitleScreen() {
    mountedScreenMode = 'TITLE';
    lastSceneImageSrc = '';
    lastExpressCarKey = '';
    const savedRoomTitle = ROOMS[state.roomId]?.title || 'Sterling Smart House';
    const savedDetail =
      state.gameMode === 'STORY'
        ? `Story Ch. 1 · ${getCh1Objective ? getCh1Objective(state.ch1).stepLabel : savedRoomTitle}`
        : `Free Explore · ${savedRoomTitle}`;
    const muted = isAudioMuted();
    appEl.innerHTML = `
      <div class="title-screen title-poster-screen">
        <img class="title-poster-bg" src="${imgPath('img_world_faraday_map.jpg')}" alt="Illustrated snow-covered Faraday Falls valley town at twilight" />
        <div class="title-poster-atmosphere"></div>
        <div class="title-poster-glow"></div>
        <canvas id="title-snow-canvas" class="title-canvas"></canvas>

        <header class="title-poster-topbar">
          <div class="title-corner-group">
            <button type="button" class="title-corner-icon-btn" data-title="book-reader" aria-label="Open Chapters 1 to 15 Story Reader" title="Story Chapters 1–15">
              📖
            </button>
            <button type="button" class="title-corner-icon-btn" data-title="puzzle-hub" aria-label="Open Cozy Puzzles Hub" title="Cozy Puzzles &amp; Whistle-Stop Express">
              🧩
            </button>
            <button type="button" class="title-corner-icon-btn" data-title="passport" aria-label="Open Explorer's Stamp Passport" title="Explorer's Stamp Passport">
              🏆
            </button>
          </div>
          <button type="button" class="title-corner-icon-btn" data-action="mute" aria-label="${muted ? 'Unmute audio' : 'Mute audio'}" title="${muted ? 'Turn sound on' : 'Mute sound'}">
            ${muted ? '🔇' : '🔊'}
          </button>
        </header>

        <main class="title-poster-shell">
          <section class="title-poster-header" aria-label="Faraday Falls Town">
            <h1 class="title-poster-logo">Faraday Falls Town</h1>
            <div class="title-gear-divider" aria-hidden="true">
              <span class="title-gear-line left"></span>
              <span class="title-gear-diamond"></span>
              <svg class="title-gear-svg" viewBox="0 0 36 36">
                <g fill="none" stroke="#FFEAB0" stroke-width="2.6" stroke-linecap="butt">
                  <line x1="18" y1="3" x2="18" y2="8" />
                  <line x1="18" y1="28" x2="18" y2="33" />
                  <line x1="3" y1="18" x2="8" y2="18" />
                  <line x1="28" y1="18" x2="33" y2="18" />
                  <line x1="7.4" y1="7.4" x2="11" y2="11" />
                  <line x1="25" y1="25" x2="28.6" y2="28.6" />
                  <line x1="28.6" y1="7.4" x2="25" y2="11" />
                  <line x1="11" y1="25" x2="7.4" y2="28.6" />
                </g>
                <circle cx="18" cy="18" r="9" fill="none" stroke="#FFEAB0" stroke-width="3" />
                <circle cx="18" cy="18" r="3" fill="#FFEAB0" />
              </svg>
              <span class="title-gear-diamond"></span>
              <span class="title-gear-line right"></span>
            </div>
            <p class="title-poster-subtitle">The Fuzz That Changed It All</p>
          </section>

          <div class="title-poster-spacer" aria-hidden="true"></div>

          <nav class="title-plaque-stack" aria-label="Start or resume your adventure">
            ${
              hasExistingSave
                ? `<button type="button" class="ornate-plaque-btn ornate-plaque-continue" data-title="continue">
                     ${renderOrnatePlaqueSvg('continue', 'plq_cont')}
                     <span class="ornate-plaque-content">
                       <svg class="plaque-emblem" viewBox="0 0 32 32" aria-hidden="true">
                         <circle cx="16" cy="16" r="12.5" fill="none" stroke="#FFE5A3" stroke-width="2.1" />
                         <polygon points="13,10.5 23,16 13,21.5" fill="#FFE5A3" />
                       </svg>
                       <span class="ornate-plaque-text-col">
                         <span class="ornate-plaque-label">Continue Game</span>
                         <span class="ornate-plaque-sub">${savedDetail}</span>
                       </span>
                     </span>
                   </button>`
                : ''
            }

            <button type="button" class="ornate-plaque-btn ornate-plaque-story" data-title="new">
              ${renderOrnatePlaqueSvg('story', 'plq_story')}
              <span class="ornate-plaque-content">
                <svg class="plaque-emblem" viewBox="0 0 32 32" aria-hidden="true">
                  <path d="M12,5 Q13.5,14.5 22,16 Q13.5,17.5 12,27 Q10.5,17.5 2,16 Q10.5,14.5 12,5 Z" fill="#FFE5A3" />
                  <path d="M24.5,4 Q25.3,8 29,8.8 Q25.3,9.6 24.5,13.6 Q23.7,9.6 20,8.8 Q23.7,8 24.5,4 Z" fill="#FFE5A3" />
                  <path d="M23.5,19.5 Q24.2,22.5 27,23.2 Q24.2,23.9 23.5,27 Q22.8,23.9 20,23.2 Q22.8,22.5 23.5,19.5 Z" fill="#E3B35E" />
                </svg>
                <span class="ornate-plaque-label">Begin Story Adventure</span>
              </span>
            </button>

            <button type="button" class="ornate-plaque-btn ornate-plaque-explore" data-title="world">
              ${renderOrnatePlaqueSvg('explore', 'plq_exp')}
              <span class="ornate-plaque-content">
                <svg class="plaque-emblem" viewBox="0 0 32 32" aria-hidden="true">
                  <circle cx="16" cy="16" r="12.5" fill="none" stroke="#FFE5A3" stroke-width="2.2" />
                  <line x1="16" y1="3.5" x2="16" y2="6.5" stroke="#FFE5A3" stroke-width="1.8" />
                  <line x1="16" y1="25.5" x2="16" y2="28.5" stroke="#FFE5A3" stroke-width="1.8" />
                  <line x1="3.5" y1="16" x2="6.5" y2="16" stroke="#FFE5A3" stroke-width="1.8" />
                  <line x1="25.5" y1="16" x2="28.5" y2="16" stroke="#FFE5A3" stroke-width="1.8" />
                  <polygon points="23,9 18,18 9,23 14,14" fill="#FFE5A3" />
                  <circle cx="16" cy="16" r="1.8" fill="#0D3D37" />
                </svg>
                <span class="ornate-plaque-label">Explore Town Mode</span>
              </span>
            </button>
          </nav>
        </main>
        ${renderTitleModalHtml()}
      </div>
    `;
  }

  function renderFinaleScreen() {
    mountedScreenMode = 'FINALE';
    lastSceneImageSrc = '';
    lastExpressCarKey = '';
    const chosenSnippets = Object.values(state.choicesMade).map((c) => `• ${c.finaleSnippet}`);
    appEl.innerHTML = `
      <div class="title-screen" style="justify-content:center;overflow-y:auto">
        <img class="title-bg" src="${imgPath('img_room_main_street_faraday.jpg')}?v=20261217a" alt="Downtown Faraday Falls Holiday Square" />
        <div class="title-scrim"></div>
        <div class="modal-sheet" style="position:relative;z-index:3;max-height:88dvh">
          <div class="modal-header">
            <div>
              <h1 class="modal-title" style="font-size:22px">⭐ Faraday Falls Aglow!</h1>
              <p class="modal-subtitle">A Sterling Family Winter Storybook Finale</p>
            </div>
          </div>
          <div class="parchment-note">
            Across snow-blanketed Faraday Falls, the Grand Holiday Tree blazes steady and warm—echoing the gentle sapphire purr of Fluff tucked safely inside Lyra's coat pocket.
            ${
              chosenSnippets.length
                ? `\n\nYour Journey Highlights:\n${chosenSnippets.join('\n')}`
                : '\n\nEvery smart-house gadget, steampunk oven, and miniature railway train now hums in cozy alpine harmony!'
            }
          </div>
          <div style="display:flex;justify-content:space-between;font-size:12.5px;color:var(--brass-light);font-weight:800">
            <span>Puzzles Solved: ${state.solvedPuzzles.length} / 6</span>
            <span>Express Best: ${state.express.highScore}</span>
            <span>Quark Energy: ${state.quarkEnergy}%</span>
          </div>
          <div class="title-row">
            <button class="btn-accent-green" data-finale="map">🗺️ Keep Exploring</button>
            <button class="btn-primary" data-finale="title">🏠 Title Screen</button>
          </div>
        </div>
      </div>
    `;
  }

  function ensureStageShellMounted() {
    if (mountedScreenMode === 'STAGE' && document.getElementById('scene-viewport')) return;
    mountedScreenMode = 'STAGE';
    lastSceneImageSrc = '';
    lastExpressCarKey = '';
    lastMercantileKey = '';
    if (cam.resizeObserver) {
      cam.resizeObserver.disconnect();
      cam.resizeObserver = null;
    }
    appEl.innerHTML = `
      <div id="stage-screen" class="stage-screen">
        <header class="stage-chrome-header">
          <div id="top-hud-slot"></div>
          <div id="sub-nav-slot"></div>
        </header>
        <div class="stage-body">
          <div id="scene-viewport" class="scene-viewport">
            <div id="scene-world" class="scene-world">
              <img id="scene-img" class="scene-img" decoding="async" alt="Faraday Falls scene" />
              <div id="scene-img-error" class="scene-img-error" style="display:none"></div>
              <canvas id="scene-effects-canvas" class="scene-effects-canvas"></canvas>
              <div id="mercantile-mount" class="mercantile-mount"></div>
              <div id="ch1-props-mount" class="ch1-props-mount"></div>
              <div id="hotspots-layer" class="hotspots-layer"></div>
              <div id="express-cars-layer" class="hotspots-layer"></div>
            </div>
          </div>
          <div id="edge-pan-slot" class="edge-pan-slot"></div>
          <div id="express-ticket-slot"></div>
        </div>
        <footer id="stage-bottom-console" class="stage-bottom-console">
          <div id="debug-inspector-slot" class="debug-inspector-slot"></div>
          <div id="dialogue-float-slot" class="dialogue-float-slot"></div>
          <div id="bottom-dock-slot" class="bottom-dock"></div>
        </footer>
        <div id="modal-slot"></div>
        <div id="toast-slot"></div>
      </div>
    `;

    const imgEl = document.getElementById('scene-img');
    const errEl = document.getElementById('scene-img-error');
    if (imgEl && errEl) {
      imgEl.addEventListener('load', () => {
        errEl.style.display = 'none';
        if (imgEl.naturalWidth > 0 && imgEl.naturalHeight > 0) {
          const naturalAspect = imgEl.naturalWidth / imgEl.naturalHeight;
          computeSceneDimensions(naturalAspect);
          applyCameraTransform();
          if (state.express.isActive) updateExpressCarButtonPositions();
        }
      });
      imgEl.addEventListener('error', () => {
        const failedSrc = imgEl.getAttribute('src') || '';
        const filename = failedSrc.split('/').pop()?.split('?')[0] || '';
        if (filename && !imgEl.dataset.fallbackTried && IMG_FALLBACK_BASE) {
          imgEl.dataset.fallbackTried = '1';
          imgEl.src = `${IMG_FALLBACK_BASE}/${filename}`;
          return;
        }
        errEl.innerHTML = `
          <strong>Scene Artwork Not Found</strong>
          <div>Could not load <code>${failedSrc}</code>.</div>
          <div>Keep <code>index.html</code>, <code>web/</code>, and <code>public/assets/aistudio/</code> together when deploying or hosting on Netlify.</div>
        `;
        errEl.style.display = 'flex';
      });
    }

    const vp = document.getElementById('scene-viewport');
    if (vp && typeof ResizeObserver !== 'undefined') {
      cam.resizeObserver = new ResizeObserver(() => {
        if (state.screen === 'PLAYING' || state.screen === 'WORLD_MAP') {
          computeSceneDimensions(cam.activeAspect || getActiveSceneMeta().aspect);
          applyCameraTransform();
          if (state.express.isActive) updateExpressCarButtonPositions();
        }
      });
      cam.resizeObserver.observe(vp);
    }

    bindViewportGestures();
  }

  function renderRoomsModalHtml() {
    const roomOrder = [
      'EXTERIOR',
      'PORCH',
      'MUDROOM',
      'SMART_HOUSE',
      'KIDS_WING',
      'MASTER_SUITE',
      'RISING_SPOON',
      'GRAVY_TRAIN',
      'APOTHECARY',
      'CLOCKWORK_MERCANTILE',
      'LITTLE_SPROUTS_DEPOT',
      'FARADAY_ACADEMY',
      'SLEDDING_HILL',
      'SECRET_LAB',
      'MAIN_STREET',
    ];
    return `
      <div class="modal-header">
        <div>
          <h2 class="modal-title">🚪 Faraday Falls Locations</h2>
          <p class="modal-subtitle">${
            state.gameMode === 'STORY'
              ? 'Story Mode active — jumping to another valley location switches to Free Exploration without losing Chapter 1 progress!'
              : `Free Exploration Mode — jump straight to any location (${state.solvedPuzzles.length}/6 puzzles solved)`
          }</p>
        </div>
        <button class="modal-close" data-action="close-modal" aria-label="Close">✕</button>
      </div>
      ${
        state.gameMode === 'FREE_EXPLORE'
          ? `<button class="btn-primary" data-action="resume-story">📖 Return to Story Mode: Chapter 1 (${getCh1Objective ? getCh1Objective(state.ch1).stepLabel : 'Active'})</button>`
          : ''
      }
      <div class="rooms-grid">
        ${roomOrder
          .map((id) => {
            const r = ROOMS[id];
            if (!r) return '';
            const isCurrent = state.screen === 'PLAYING' && state.roomId === id;
            const isSolved = r.puzzleType && state.solvedPuzzles.includes(r.puzzleType);
            const cls = ['room-jump-card'];
            if (isCurrent) cls.push('is-current');
            if (isSolved) cls.push('is-solved');
            return `
              <button class="${cls.join(' ')}" data-jump-room="${id}">
                <div class="room-jump-name">
                  <span>${r.title}</span>
                  ${isSolved ? '<span class="room-jump-badge">✓</span>' : ''}
                </div>
                <div class="room-jump-sub">${r.subtitle}</div>
              </button>`;
          })
          .join('')}
      </div>
      <div class="title-row">
        <button class="btn-accent-green" data-action="jump-map">🗺️ Valley Map</button>
        <button class="btn-secondary" data-action="go-title">🏠 Title Screen</button>
      </div>
    `;
  }

  function renderStageScreen() {
    ensureStageShellMounted();

    const meta = getActiveSceneMeta();
    const isMap = state.screen === 'WORLD_MAP';
    const room = ROOMS[state.roomId];
    const expressActive = !isMap && state.roomId === 'GRAVY_TRAIN' && !state.viewingExterior && state.express.isActive;
    const activeInline = !isMap && !expressActive ? getActiveInlineGame() : null;

    // 1. Update background <img> ONLY when the image URL actually changes (zero tap flicker!)
    const sceneImg = document.getElementById('scene-img');
    if (sceneImg && lastSceneImageSrc !== meta.image) {
      lastSceneImageSrc = meta.image;
      sceneImg.dataset.fallbackTried = '';
      sceneImg.src = meta.image;
      sceneImg.alt = meta.title;
      if (sceneImg.complete && sceneImg.naturalWidth > 0 && sceneImg.naturalHeight > 0) {
        computeSceneDimensions(sceneImg.naturalWidth / sceneImg.naturalHeight);
        applyCameraTransform();
      }
    }

    // 1b. Clockwork Mercantile Rotating Cylindrical Shelf Window, Live Chalkboard & Brass Register Controls
    const mercMount = document.getElementById('mercantile-mount');
    if (mercMount) {
      const mercActive = !isMap && state.roomId === 'CLOCKWORK_MERCANTILE' && !state.viewingExterior;
      if (mercActive && typeof renderMercantileOverlayHtml === 'function') {
        const isSpinning = !!anim.grocerySpinPrevAisle && anim.grocerySpinPrevAisle !== state.groceryAisle;
        const mercItemsKey = ['MERC_BOXTOP_TOKEN', 'MERC_PANTRY_TAG', 'MERC_VANILLA_VIAL', 'MERC_PEAR_JAR', 'MERC_TAFFY_BOX', 'MERC_GEAR_OIL']
          .map((id) => (state.inventory.includes(id) || state.usedItems.includes(id) ? '1' : '0'))
          .join('');
        const key = `${state.groceryAisle}|${isSpinning ? anim.grocerySpinSeq : 'idle'}|${mercItemsKey}|${state.showHotspotLabels ? 1 : 0}`;
        if (key !== lastMercantileKey) {
          lastMercantileKey = key;
          mercMount.innerHTML = renderMercantileOverlayHtml(state, {
            isSpinning,
            prevAisle: anim.grocerySpinPrevAisle,
            direction: anim.grocerySpinDir,
          });
        }
      } else if (lastMercantileKey !== '') {
        lastMercantileKey = '';
        mercMount.innerHTML = '';
      }
    }

    // 1c. Chapter 1 interactive visual props (Stealth TV, Faucet stream, Dining plates & red button, Ceiling Ladder)
    const ch1PropsMount = document.getElementById('ch1-props-mount');
    if (ch1PropsMount && typeof renderCh1ScenePropsOverlayHtml === 'function') {
      ch1PropsMount.innerHTML = renderCh1ScenePropsOverlayHtml(state);
    }

    // 2. Hotspots layer + Developer Debug Mode Audit
    const debugIssues = !isMap && !expressActive && state.showHotspotLabels ? auditHotspots(meta.hotspots) : [];
    const debugIssueIds = new Set();
    debugIssues.forEach((iss) => {
      if (iss.hotspotId) debugIssueIds.add(iss.hotspotId);
      if (iss.otherHotspotId) debugIssueIds.add(iss.otherHotspotId);
    });

    let hotspotsHtml = '';
    if (isMap) {
      hotspotsHtml =
        WORLD_PINS.map(
          (pin) => `
            <button class="world-pin ${state.showHotspotLabels ? 'is-debug' : ''}" style="left:${pin.normX * 100}%;top:${pin.normY * 100}%;color:${pin.accent}" data-world-pin="${pin.roomId}">
              <span class="world-pin-dot" style="background:${pin.accent}">★</span>
              <span class="world-pin-label">${pin.title}${state.showHotspotLabels ? ` (${Math.round(pin.normX * 100)}%,${Math.round(pin.normY * 100)}%)` : ''}</span>
            </button>`
        ).join('') +
        WORLD_DISCOVERIES.map((spot) => {
          const isUnlockedClinic = spot.id === 'disc_clinic' && state.ch1?.clinicUnlocked;
          return isUnlockedClinic
            ? `<button class="world-pin ${state.showHotspotLabels ? 'is-debug' : ''}" style="left:${spot.normX * 100}%;top:${spot.normY * 100}%;color:#5ae4a7" data-world-spot="${spot.id}">
                 <span class="world-pin-dot" style="background:#5ae4a7">🏥</span>
                 <span class="world-pin-label">Dr. Arthur's Clinic (Next • Ch. 2)${state.showHotspotLabels ? ` (${Math.round(spot.normX * 100)}%,${Math.round(spot.normY * 100)}%)` : ''}</span>
               </button>`
            : `<button class="world-spot-btn ${state.showHotspotLabels ? 'is-debug' : ''}" style="left:${spot.normX * 100}%;top:${spot.normY * 100}%" data-world-spot="${spot.id}" title="${spot.title}">
                 ✦
               </button>`;
        }).join('');
    } else if (activeInline) {
      hotspotsHtml = renderInlineHotspotsHtml(activeInline);
    } else if (!expressActive) {
      hotspotsHtml = meta.hotspots
        .map((h) => {
          const isHinted = state.hintTargetId === h.id;
          const isDropReady = h.kind === 'MUDROOM_DROP' && !!state.mudroom.selected;
          const isDoor =
            h.isDoorLike ||
            h.kind === 'TRANSITION' ||
            h.kind === 'ENTER_INTERIOR' ||
            h.kind === 'MUDROOM_EXIT' ||
            h.kind === 'EXIT_TO_EXTERIOR';
          const isReq = h.badgeType === 'required';
          const isOpt = h.badgeType === 'optional';
          const hasIssue = debugIssueIds.has(h.id);
          const cls = ['hotspot-btn'];
          if (isDoor) cls.push('is-door');
          if (h.kind === 'MUDROOM_DROP') cls.push('is-drop-zone');
          if (isHinted) cls.push('is-hinted');
          if (isReq) cls.push('is-ch1-required');
          if (isOpt) cls.push('is-ch1-optional');
          if (state.showHotspotLabels) cls.push('is-debug');
          if (hasIssue) cls.push('is-debug-issue');
          if (isDropReady) cls.push('is-drop-ready');
          const actionLabel = h.ch1Action || h.puzzleType || h.itemId || h.target || h.kind;
          return `
            <button type="button" class="${cls.join(' ')}" style="left:${h.x * 100}%;top:${h.y * 100}%;width:${h.w * 100}%;height:${h.h * 100}%" data-hotspot="${h.id}" aria-label="${h.label}" title="${h.label}">
              ${isDoor ? '<span class="door-glimmer" aria-hidden="true"></span>' : isHinted || isReq ? '<span class="hotspot-sparkle-dot" aria-hidden="true"></span>' : ''}
              ${state.showHotspotLabels || isHinted || isDropReady || isDoor || isReq ? `<span class="hotspot-chip">${h.label}</span>` : ''}
              ${
                state.showHotspotLabels
                  ? `<span class="hotspot-debug-meta">${h.id} • ${actionLabel} • c:${Math.round(h.x * 100)}%,${Math.round(h.y * 100)}% ${Math.round(h.w * 100)}×${Math.round(h.h * 100)}%${hasIssue ? ' ⚠' : ''}</span>`
                  : ''
              }
            </button>`;
        })
        .join('');

      if (state.roomId === 'MUDROOM' && !state.viewingExterior) {
        hotspotsHtml += MUDROOM_ITEMS.filter((item) => !state.mudroom.collected.includes(item.id))
          .map((item) => {
            const isHinted = state.hintTargetId === `mud_item_${item.id}`;
            return `
              <button type="button" class="hotspot-btn is-mudroom-item ${isHinted ? 'is-hinted' : ''} ${state.showHotspotLabels ? 'is-debug' : ''}" style="left:${item.normX * 100}%;top:${item.normY * 100}%;width:${item.w * 100}%;height:${item.h * 100}%" data-hotspot="mud_item_${item.id}" aria-label="${item.name}" title="${item.name}">
                <img class="mudroom-item-sprite" src="${item.image}" alt="${item.name}" />
                ${state.showHotspotLabels || isHinted ? `<span class="hotspot-chip">${item.shortName}</span>` : ''}
                ${
                  state.showHotspotLabels
                    ? `<span class="hotspot-debug-meta">mud_${item.id} • c:${Math.round(item.normX * 100)}%,${Math.round(item.normY * 100)}%</span>`
                    : ''
                }
              </button>`;
          })
          .join('');
      }
    }
    const hotspotsLayer = document.getElementById('hotspots-layer');
    if (hotspotsLayer) hotspotsLayer.innerHTML = hotspotsHtml;

    // 2a. Edge-click panning tabs for multi-image areas (Sterling Smart House & Kids' Wing)
    const edgePanSlot = document.getElementById('edge-pan-slot');
    if (edgePanSlot) {
      const { left, right } = getEdgePanTargets();
      edgePanSlot.innerHTML = `
        ${
          left
            ? `<button type="button" class="edge-pan-btn is-left" data-edge-pan-kind="${left.kind}" data-edge-pan-target="${left.target}" data-edge-pan-dir="left" aria-label="Pan left to ${left.label}" title="Pan left to ${left.label}">
                 <span class="edge-pan-chevron" aria-hidden="true">‹</span>
                 <span class="edge-pan-label">${left.label}</span>
               </button>`
            : ''
        }
        ${
          right
            ? `<button type="button" class="edge-pan-btn is-right" data-edge-pan-kind="${right.kind}" data-edge-pan-target="${right.target}" data-edge-pan-dir="right" aria-label="Pan right to ${right.label}" title="Pan right to ${right.label}">
                 <span class="edge-pan-chevron" aria-hidden="true">›</span>
                 <span class="edge-pan-label">${right.label}</span>
               </button>`
            : ''
        }
      `;
    }

    // 2b. Developer Debug Inspector Bar (hidden by default; Shift+D or Debug toggle)
    const debugSlot = document.getElementById('debug-inspector-slot');
    if (debugSlot) {
      if (state.showHotspotLabels) {
        const count = isMap ? WORLD_PINS.length + WORLD_DISCOVERIES.length : (meta.hotspots || []).length;
        const issueText =
          debugIssues.length > 0
            ? `<span class="debug-issue-pill">⚠ ${debugIssues.length} overlap/bounds</span>`
            : `<span class="debug-ok-pill">✓ 0 issues</span>`;
        debugSlot.innerHTML = `
          <div class="debug-inspector-bar">
            <span>🐞 DEBUG</span>
            <span>${meta.naturalW || 1672}×${meta.naturalH || 941}</span>
            <span>Zoom <strong id="debug-zoom-readout">${Math.round(cam.scale * 100)}%</strong></span>
            <span>${count} hotspots</span>
            ${issueText}
            <button type="button" class="debug-close-chip" data-action="toggle-labels" title="Exit Debug Mode (Shift+D)">Hide (Shift+D)</button>
          </div>
        `;
      } else {
        debugSlot.innerHTML = '';
      }
    }

    // 3. Express car buttons (rebuilt only when labels/state change)
    const carsLayer = document.getElementById('express-cars-layer');
    if (carsLayer) {
      if (expressActive) {
        const key = `${state.express.selectedPlate}|${state.express.cars
          .map((c) => `${c.id}:${c.clocheLifted ? 1 : 0}:${c.plateLoaded ? 1 : 0}`)
          .join(',')}`;
        if (key !== lastExpressCarKey) {
          lastExpressCarKey = key;
          mountExpressCarButtons();
        }
        updateExpressCarButtonPositions();
      } else if (lastExpressCarKey !== '') {
        lastExpressCarKey = '';
        carsLayer.innerHTML = '';
      }
    }

    // 4. Top HUD (zero Fluff spoilers in Story Mode Chapter 1!)
    const isStoryNoFluff = state.gameMode === 'STORY' && !state.fluffRescued;
    const topHudSlot = document.getElementById('top-hud-slot');
    if (topHudSlot) {
      topHudSlot.innerHTML = `
        <div class="top-hud">
          <div class="hud-pill room-title-pill">
            <div class="room-title-main">
              ${meta.title}
              <span class="mode-badge-pill ${state.gameMode === 'STORY' ? 'is-story' : 'is-free'}">${state.gameMode === 'STORY' ? 'Story Ch. 1' : 'Free Explore'}</span>
            </div>
            <div class="room-title-sub">${meta.subtitle}</div>
          </div>
          <div class="hud-actions">
            ${!isMap && state.gameMode === 'STORY' && state.ch1?.notebookFound ? `<button class="hud-icon-btn" data-action="open-notebook" title="Scientist's Lab Notebook">📓</button>` : ''}
            ${!isMap ? `<button class="hud-icon-btn is-gold" data-action="hint" title="${isStoryNoFluff ? 'Chapter 1 Tip' : 'Fluff Hint'}">${isStoryNoFluff ? '💡 Tip' : '✨ Hint'}</button>` : ''}
            <button class="hud-icon-btn" data-action="rooms" title="Locations &amp; Mode">🚪</button>
            <button class="hud-icon-btn ${isMap ? 'is-active' : ''}" data-action="map" title="Valley Map">🗺️</button>
            <button class="hud-icon-btn" data-action="passport" title="Explorer's Stamp Passport">🏆</button>
            <button class="hud-icon-btn" data-action="journal" title="Organized Journal &amp; Log">📋</button>
            <button class="hud-icon-btn" data-action="fit-toggle" title="Toggle Fill / Fit">${cam.fitMode === 'fill' ? '⤢' : '⊡'}</button>
            <button class="hud-icon-btn" data-action="mute" title="Toggle Sound">${isAudioMuted() ? '🔇' : '🔊'}</button>
          </div>
        </div>
      `;
    }

    // 5. Sub-navigation strip
    let subNavHtml = '';
    if (!isMap && !expressActive && !activeInline) {
      const chips = [];
      if (state.gameMode === 'STORY' && getCh1Objective) {
        const obj = getCh1Objective(state.ch1);
        chips.push(`<span class="ch1-objective-pill"><strong>${obj.stepLabel}:</strong> ${obj.text}</span>`);
      }
      if (room.exterior && !state.viewingExterior) {
        chips.push(`<button class="sub-chip" data-action="step-outside">🚪 Storefront</button>`);
      }
      if (state.roomId === 'SMART_HOUSE') {
        if (state.gameMode === 'STORY' && isStageUnlocked) {
          const orderedViews = [
            { key: 'LIVING_HEARTH', label: 'Living Room', stage: 'LIVING_ROOM' },
            { key: 'KITCHEN_PANTRY', label: 'Kitchen & Pantry', stage: 'KITCHEN' },
            { key: 'GREAT_ROOM', label: 'Dining Room', stage: 'DINING_ROOM' },
            { key: 'UPSTAIRS_HALLWAY', label: 'Upstairs Hallway', stage: 'UPSTAIRS_HALLWAY' },
          ];
          orderedViews.forEach((v) => {
            if (isStageUnlocked(state.ch1, v.stage)) {
              chips.push(
                `<button class="sub-chip ${state.smartHouseView === v.key ? 'active' : ''}" data-smart-view="${v.key}">${v.label}</button>`
              );
            }
          });
        } else {
          Object.entries(room.subViews).forEach(([key, sv]) => {
            chips.push(
              `<button class="sub-chip ${state.smartHouseView === key ? 'active' : ''}" data-smart-view="${key}">${sv.label}</button>`
            );
          });
        }
      }
      if (state.roomId === 'KIDS_WING') {
        Object.entries(room.subViews).forEach(([key, sv]) => {
          chips.push(
            `<button class="sub-chip ${state.kidsWingView === key ? 'active' : ''}" data-kids-view="${key}">${sv.label}</button>`
          );
        });
      }
      if (state.roomId === 'CLOCKWORK_MERCANTILE' && !state.viewingExterior) {
        GROCERY_AISLES.forEach((a) => {
          chips.push(
            `<button class="sub-chip ${state.groceryAisle === a.id ? 'active' : ''}" data-aisle="${a.id}">⚙ ${a.label}</button>`
          );
        });
      }
      if (state.roomId === 'GRAVY_TRAIN' && !state.viewingExterior) {
        chips.push(
          `<button class="sub-chip active" data-action="launch-express">🚂 Play Whistle-Stop Express (Best: ${state.express.highScore})</button>`
        );
      }
      if (HOUSE_MINI_GAMES && !state.viewingExterior) {
        let activeHouseGameId = null;
        if (state.roomId === 'SMART_HOUSE' && state.smartHouseView === 'KITCHEN_PANTRY') {
          activeHouseGameId = 'PANTRY_DASH';
        } else if (state.roomId === 'SLEDDING_HILL') {
          activeHouseGameId = 'SLEDDING_RUN';
        } else if (state.roomId === 'KIDS_WING' && state.kidsWingView === 'OCEAN_BATHROOM') {
          activeHouseGameId = 'BUBBLE_POP';
        } else if (state.roomId === 'KIDS_WING' && state.kidsWingView === 'STARRY_NEST') {
          activeHouseGameId = 'CONSTELLATION_CONNECT';
        } else if (state.roomId === 'APOTHECARY') {
          activeHouseGameId = 'APOTHECARY_BREW';
        } else if (state.roomId === 'RISING_SPOON') {
          activeHouseGameId = 'QUANTUM_BAKERY';
        } else if (state.roomId === 'FARADAY_ACADEMY') {
          activeHouseGameId = 'MOON_LAB_CONTRAPTIONS';
        }
        if (activeHouseGameId && HOUSE_MINI_GAMES[activeHouseGameId]) {
          const hg = HOUSE_MINI_GAMES[activeHouseGameId];
          const best = state.houseMiniGameBestScores?.[activeHouseGameId] || 0;
          const bestTag = best > 0 ? ` • Best ${best}` : '';
          chips.push(
            `<button class="sub-chip is-minigame" data-open-house-game="${activeHouseGameId}">${hg.icon} ${hg.shortCta}${bestTag}</button>`
          );
        }
      }
      if (chips.length) {
        subNavHtml = `<div class="sub-nav-strip">${chips.join('')}</div>`;
      }
    }
    const subNavSlot = document.getElementById('sub-nav-slot');
    if (subNavSlot) subNavSlot.innerHTML = subNavHtml;

    // 6. Express ticket HUD or Inline Scene Mini-Game Top HUD
    const expressTicketSlot = document.getElementById('express-ticket-slot');
    if (expressTicketSlot) {
      expressTicketSlot.innerHTML = expressActive
        ? renderExpressTicketHtml(state.express, state.quarkEnergy)
        : activeInline
        ? renderInlineTopHudHtml(activeInline)
        : '';
    }

    // 7a. Dedicated Black-Box Docked Dialogue (renders cleanly below the scene image, never over artwork!)
    const dialogueSlot = document.getElementById('dialogue-float-slot');
    if (dialogueSlot) {
      if (state.dialogue && !expressActive) {
        const d = state.dialogue;
        const hasMoreBeats = Array.isArray(state.dialogueQueue) && state.dialogueQueue.length > 0;
        const collapsed = !!state.dialogueMinimized;
        dialogueSlot.classList.remove('is-dock-top');
        dialogueSlot.classList.add('is-dock-bottom');
        dialogueSlot.classList.toggle('is-minimized', collapsed);
        if (collapsed) {
          dialogueSlot.innerHTML = `
            <div class="dialogue-minimized-pill" role="region" aria-label="Minimized dialogue from ${d.speaker}">
              <button type="button" class="dialogue-expand-btn" data-action="expand-dialogue" title="Expand dialogue">
                💬 <strong>${d.speaker}</strong> • Tap to read
              </button>
              <button type="button" class="dialogue-pill-dismiss" data-action="dismiss-dialogue" aria-label="Dismiss dialogue" title="Dismiss (saved in Journal)">✕</button>
            </div>
          `;
        } else {
          dialogueSlot.innerHTML = `
            <div class="dialogue-ribbon is-dock-bottom" role="region" aria-label="Dialogue from ${d.speaker}">
              <div class="dialogue-speaker-pill">${d.speaker}</div>
              <div class="dialogue-header-controls">
                <button type="button" class="dialogue-min-btn" data-action="minimize-dialogue" aria-label="Minimize dialogue" title="Minimize">−</button>
                <button type="button" class="dialogue-close-btn" data-action="${hasMoreBeats ? 'next-dialogue' : 'dismiss-dialogue'}" aria-label="${hasMoreBeats ? 'Next dialogue line' : 'Dismiss dialogue'}">${hasMoreBeats ? `Next (${state.dialogueQueue.length}) ▸` : '✕'}</button>
              </div>
              <div class="dialogue-body">${d.text.replace(/\n/g, '<br>')}</div>
              ${
                hasMoreBeats
                  ? `<div class="dialogue-actions">
                       <button type="button" class="dialogue-action-btn" data-action="next-dialogue">Continue ▸</button>
                     </div>`
                  : d.actionLabel
                  ? `<div class="dialogue-actions">
                       <button type="button" class="dialogue-action-btn" data-dialogue-action="run">${d.actionLabel}</button>
                     </div>`
                  : ''
              }
            </div>
          `;
        }
      } else {
        dialogueSlot.classList.remove('is-dock-top', 'is-dock-bottom', 'is-minimized');
        dialogueSlot.innerHTML = '';
      }
    }

    // 7b. Bottom dock (Express Tray OR Inline Scene Mini-Game Controls OR Inventory/Mudroom Tray)
    let bottomDockHtml = '';
    if (expressActive) {
      bottomDockHtml = `
        <div class="story-ticker" style="pointer-events:auto;width:min(calc(100% - 8px), 440px)">
          <div class="story-ticker-text">${state.express.feedback}</div>
        </div>
        ${renderExpressTrayHtml(state.express)}
      `;
    } else if (activeInline) {
      const isAtFit = Math.abs(cam.scale - 1) <= 0.04;
      const inlineZoomHtml = `
        <div class="console-zoom-cluster" role="group" aria-label="Scene zoom controls">
          <button type="button" class="console-zoom-btn" data-action="zoom-out" title="Zoom out (down to 78%)" aria-label="Zoom out">−</button>
          <button type="button" id="bottom-zoom-fit-btn" class="console-zoom-fit" data-action="zoom-wide-fit" title="Toggle Fit / Wide zoomed-out frame">${isAtFit ? 'Wide' : `Fit ${Math.round(cam.scale * 100)}%`}</button>
          <button type="button" class="console-zoom-btn" data-action="zoom-in" title="Zoom in" aria-label="Zoom in">+</button>
        </div>
      `;
      bottomDockHtml = renderInlineBottomControlsHtml(activeInline, inlineZoomHtml);
    } else if (!isMap) {
      const mudroomTray = state.roomId === 'MUDROOM' && !state.viewingExterior;
      const traySlots = mudroomTray
        ? (() => {
            const holding = MUDROOM_ITEMS.filter(
              (m) => state.mudroom.collected.includes(m.id) && !state.mudroom.placed.includes(m.id)
            );
            const countBadge = `<span class="inv-empty-label">Sorted: ${state.mudroom.placed.length}/6</span>`;
            if (!holding.length) {
              return (
                countBadge +
                `<span class="inv-empty-label">${
                  state.mudroom.placed.length === 6 ? 'Press SYSTEM START!' : 'Tap winter gear in room'
                }</span>`
              );
            }
            return (
              countBadge +
              holding
                .map(
                  (m) => `
                  <button class="inv-slot ${state.mudroom.selected === m.id ? 'selected' : ''}" data-mud-tray="${m.id}">
                    <img src="${m.image}" alt="${m.shortName}" />
                    <span>${m.shortName}</span>
                  </button>`
                )
                .join('')
            );
          })()
        : (() => {
            if (!state.inventory.length) {
              return `<span class="inv-empty-label">Coat Pocket Empty — tap props to search!</span>`;
            }
            return state.inventory
              .map((id) => {
                const item = ITEMS[id];
                return `
                  <button class="inv-slot ${state.selectedItemId === id ? 'selected' : ''}" data-inv-item="${id}">
                    ${item.image ? `<img src="${item.image}" alt="${item.shortName}" />` : `<span>${item.emoji}</span>`}
                    <span>${item.shortName}</span>
                  </button>`;
              })
              .join('');
          })();

      const roomSolved = room.puzzleType && state.solvedPuzzles.includes(room.puzzleType);
      const nextBtn =
        state.gameMode === 'STORY'
          ? ''
          : roomSolved && room.nextRoomId
          ? `<button class="tray-cta-btn gold" data-action="next-room">${room.exitLabel} ▸</button>`
          : !room.puzzleType && room.nextRoomId && !state.viewingExterior
          ? `<button class="tray-cta-btn" data-action="next-room">${room.exitLabel} ▸</button>`
          : '';

      const isAtFit = Math.abs(cam.scale - 1) <= 0.04;
      const zoomClusterHtml = `
        <div class="console-zoom-cluster" role="group" aria-label="Scene zoom controls">
          <button type="button" class="console-zoom-btn" data-action="zoom-out" title="Zoom out (down to 78%)" aria-label="Zoom out">−</button>
          <button type="button" id="bottom-zoom-fit-btn" class="console-zoom-fit" data-action="zoom-wide-fit" title="Toggle Fit / Wide zoomed-out frame">${isAtFit ? 'Wide' : `Fit ${Math.round(cam.scale * 100)}%`}</button>
          <button type="button" class="console-zoom-btn" data-action="zoom-in" title="Zoom in" aria-label="Zoom in">+</button>
        </div>
      `;

      bottomDockHtml = `
        <div class="hud-bottom-bar">
          <div class="story-ticker">
            <div class="story-ticker-text">${state.storyTicker}</div>
            ${zoomClusterHtml}
            <button class="hud-icon-btn ${state.showHotspotLabels ? 'is-active' : ''}" style="min-height:32px;min-width:32px;padding:0 8px;font-size:11px" data-action="toggle-labels" title="Toggle Developer Debug Mode (Shift+D)">
              ${state.showHotspotLabels ? '🐞 On' : '🐞'}
            </button>
          </div>
          <div class="inventory-tray">
            ${traySlots}
            ${nextBtn}
          </div>
        </div>
      `;
    } else {
      const isAtFit = Math.abs(cam.scale - 1) <= 0.04;
      bottomDockHtml = `
        <div class="hud-bottom-bar">
          <div class="story-ticker">
            <div class="story-ticker-text">🗺️ Faraday Falls Valley — Click or tap any glowing pin to visit • Drag to pan • Scroll or pinch to zoom!</div>
            <div class="console-zoom-cluster" role="group" aria-label="Map zoom controls">
              <button type="button" class="console-zoom-btn" data-action="zoom-out" title="Zoom out" aria-label="Zoom out">−</button>
              <button type="button" id="bottom-zoom-fit-btn" class="console-zoom-fit" data-action="zoom-wide-fit" title="Toggle Fit / Wide">${isAtFit ? 'Wide' : `Fit ${Math.round(cam.scale * 100)}%`}</button>
              <button type="button" class="console-zoom-btn" data-action="zoom-in" title="Zoom in" aria-label="Zoom in">+</button>
            </div>
            <button class="hud-icon-btn ${state.showHotspotLabels ? 'is-active' : ''}" style="min-height:32px;min-width:32px;padding:0 8px;font-size:11px" data-action="toggle-labels" title="Toggle Developer Debug Mode (Shift+D)">
              ${state.showHotspotLabels ? '🐞 On' : '🐞'}
            </button>
            <button class="tray-cta-btn gold" style="min-height:34px;padding:4px 10px;font-size:11px" data-action="resume-room">Back to Room</button>
          </div>
        </div>
      `;
    }
    const bottomDockSlot = document.getElementById('bottom-dock-slot');
    if (bottomDockSlot) bottomDockSlot.innerHTML = bottomDockHtml;
    syncInlineOvenGaugeLoop();

    // 8. Modal sheet
    let modalHtml = '';
    if (state.modal) {
      let inner = '';
      if (state.modal.type === 'PUZZLE') {
        inner = renderPuzzleModalHtml(state.modal.payload.puzzleType, state);
      } else if (state.modal.type === 'ROOMS') {
        inner = renderRoomsModalHtml();
      } else if (state.modal.type === 'CHOICE') {
        const ev = state.modal.payload;
        inner = `
          <div class="modal-header">
            <div>
              <h2 class="modal-title">${ev.speakerName}</h2>
              <p class="modal-subtitle">${ev.speakerRole}</p>
            </div>
            <button class="modal-close" data-action="close-modal">✕</button>
          </div>
          <div class="parchment-note">${ev.prompt}</div>
          ${ev.options
            .map(
              (opt) => `
                <button class="choice-option-btn" data-choice-id="${ev.id}" data-opt-id="${opt.id}">
                  <span class="choice-option-title">${opt.label}</span>
                  <span class="choice-option-sub">${opt.subtitle}</span>
                </button>`
            )
            .join('')}
        `;
      } else if (state.modal.type === 'CLUE') {
        const item = state.modal.payload;
        inner = `
          <div class="modal-header">
            <div>
              <h2 class="modal-title">${item.emoji} ${item.name}</h2>
              <p class="modal-subtitle">${item.description}</p>
            </div>
            <button class="modal-close" data-action="close-modal">✕</button>
          </div>
          <div class="parchment-note">${item.clueText}</div>
          <button class="btn-primary" data-action="close-modal">Got It!</button>
        `;
      } else if (state.modal.type === 'LAB_NOTEBOOK' && renderLabNotebookModalHtml) {
        inner = renderLabNotebookModalHtml(state.ch1);
      } else if (state.modal.type === 'ENDLESS_PANTRY' && renderEndlessPantryModalHtml) {
        inner = renderEndlessPantryModalHtml(state);
      } else if (state.modal.type === 'CH1_COMPLETE' && renderChapterOneCompleteModalHtml) {
        inner = renderChapterOneCompleteModalHtml(state.ch1);
      } else if (state.modal.type === 'JOURNAL') {
        const manualEntries = state.ch1?.organizedManual || [];
        const dialogueHistory = state.dialogueHistory || [];
        const activeTab =
          state.journalTab === 'story' ? 'story' : state.journalTab === 'dialogues' ? 'dialogues' : 'manual';
        const subtitleParts = [
          state.gameMode === 'STORY'
            ? `Mode: Story Ch. 1 (${getCh1Objective ? getCh1Objective(state.ch1).stepLabel : 'Active'})`
            : `Quark Energy: ${state.quarkEnergy}%`,
          `Manual: ${manualEntries.length}`,
          `Dialogues: ${dialogueHistory.length}`,
        ];
        if (!isStoryNoFluff) {
          subtitleParts.push(`Fluff: ${state.fluffRescued ? 'Cozy in Pocket 💙' : 'Not Yet Met'}`);
        }
        inner = `
          <div class="modal-header">
            <div>
              <h2 class="modal-title">📋 Organized Player Journal</h2>
              <p class="modal-subtitle">${subtitleParts.join(' • ')}</p>
            </div>
            <button class="modal-close" data-action="close-modal">✕</button>
          </div>
          <div class="journal-tab-row" role="tablist">
            <button type="button" class="journal-tab-btn ${activeTab === 'manual' ? 'active' : ''}" data-journal-tab="manual" role="tab">
              📋 Manual (${manualEntries.length})
            </button>
            <button type="button" class="journal-tab-btn ${activeTab === 'story' ? 'active' : ''}" data-journal-tab="story" role="tab">
              📖 Story (${state.journal.length})
            </button>
            <button type="button" class="journal-tab-btn ${activeTab === 'dialogues' ? 'active' : ''}" data-journal-tab="dialogues" role="tab">
              💬 Dialogues (${dialogueHistory.length})
            </button>
          </div>
          ${
            activeTab === 'manual'
              ? manualEntries.length
                ? manualEntries
                    .map(
                      (m) => `
                      <div class="journal-entry is-cat-${m.category || 'practical'}">
                        <div class="journal-entry-room">${m.room} • ${m.category === 'warning' ? '⚠️ Warning' : m.category === 'optional' ? '★ Optional Discovery' : '✓ Verified Control'}</div>
                        <div class="journal-entry-title">${m.controlName}</div>
                        <div class="journal-entry-body">${m.instruction}</div>
                      </div>`
                    )
                    .join('')
                : '<p class="modal-subtitle">Unlike the scientist’s chaotic lab notebook, your Organized Journal records clean, practical house instructions as you test buttons and contraptions!</p>'
              : activeTab === 'dialogues'
              ? dialogueHistory.length
                ? dialogueHistory
                    .map(
                      (entry) => `
                      <div class="journal-entry">
                        <div class="journal-entry-header">
                          <div>
                            <div class="journal-entry-room">${entry.roomTitle}</div>
                            <div class="journal-entry-title">${entry.speaker}</div>
                          </div>
                          <button type="button" class="dialogue-reopen-btn" data-reopen-dialogue="${entry.id}">Reopen ▸</button>
                        </div>
                        <div class="journal-entry-body">${entry.text.replace(/\n/g, '<br>')}</div>
                      </div>`
                    )
                    .join('')
                : '<p class="modal-subtitle">Dismissed and completed conversations appear here so you can re-read or reopen them anytime without cluttering the scene!</p>'
              : state.journal.length
              ? state.journal
                  .map(
                    (e) => `
                    <div class="journal-entry">
                      <div class="journal-entry-room">${e.roomTitle}</div>
                      <div class="journal-entry-title">${e.title}</div>
                      <div class="journal-entry-body">${e.body}</div>
                    </div>`
                  )
                  .join('')
              : '<p class="modal-subtitle">Explore Faraday Falls to record clues and discoveries here!</p>'
          }
          ${
            state.ch1?.notebookFound
              ? `<button type="button" class="btn-secondary" data-action="open-notebook">📓 Compare With Chaotic Lab Notebook</button>`
              : ''
          }
        `;
      }
      if (state.modal.type === 'PASSPORT') {
        modalHtml = `<div class="modal-backdrop" data-backdrop="true"><div class="modal-sheet passport-modal-sheet">${renderPassportInnerHtml(false)}</div></div>`;
      } else if (state.modal.type === 'HOUSE_MINIGAME') {
        modalHtml = `<div class="modal-backdrop" data-backdrop="true"><div class="modal-sheet house-game-sheet" id="house-game-mount"></div></div>`;
      } else {
        modalHtml = `<div class="modal-backdrop" data-backdrop="true"><div class="modal-sheet">${inner}</div></div>`;
      }
    }
    const modalSlot = document.getElementById('modal-slot');
    if (state.modal?.type === 'HOUSE_MINIGAME' && mountHouseMiniGame) {
      const gameType = state.modal.payload?.gameType;
      const desiredKey = `${gameType}:${state.modal.payload?.seq || 0}`;
      const existingMount = document.getElementById('house-game-mount');
      if (mountedHouseGameKey !== desiredKey || !existingMount) {
        if (modalSlot) modalSlot.innerHTML = modalHtml;
        const mountEl = document.getElementById('house-game-mount');
        if (mountEl) {
          mountedHouseGameKey = desiredKey;
          const initialBest = state.houseMiniGameBestScores?.[gameType] || 0;
          mountHouseMiniGame(mountEl, gameType, initialBest, {
            soundFx,
            onRecordScore: (gType, score) => {
              recordHouseMiniGameScore(gType, score);
            },
            onClose: () => {
              mountedHouseGameKey = null;
              state.modal = null;
              render();
            },
          });
        }
      }
    } else {
      if (mountedHouseGameKey && typeof unmountHouseMiniGame === 'function') {
        unmountHouseMiniGame();
        mountedHouseGameKey = null;
      }
      if (modalSlot) modalSlot.innerHTML = modalHtml;
    }

    renderToastSlot();
    computeSceneDimensions(cam.activeAspect || meta.aspect);
    applyCameraTransform();
    if (expressActive) updateExpressCarButtonPositions();
  }

  function mountExpressCarButtons() {
    const layer = document.getElementById('express-cars-layer');
    if (!layer) return;
    const ex = state.express;
    layer.innerHTML = ex.cars
      .map((car) => {
        const reg = regionById(car.region);
        const highlight = car.isOutbound && !car.plateLoaded && ex.selectedPlate;
        const cls = ['express-car-pill'];
        if (highlight) cls.push('highlight');
        if (car.plateLoaded) cls.push('loaded');
        const label = car.isOutbound
          ? car.plateLoaded
            ? 'Loaded'
            : 'Return'
          : car.clocheLifted
          ? 'Served'
          : DISH_BY_ID[car.dish].label;
        const iconHtml = !car.isOutbound && !car.clocheLifted && car.dish ? renderDishSvg(car.dish, 15) : '';
        return `
          <button class="${cls.join(' ')}" data-express-car="${car.id}" style="left:-200px;top:-200px">
            ${iconHtml}
            <span class="express-car-dot" style="background:${
              car.isOutbound ? (car.plateLoaded ? '#69f0ae' : '#40e8ff') : reg.accent
            }"></span>
            <span>${label}</span>
          </button>`;
      })
      .join('');
  }

  function updateExpressCarButtonPositions() {
    const layer = document.getElementById('express-cars-layer');
    if (!layer || !state.express.isActive) return;
    const aspect = cam.baseH > 0 ? cam.baseW / cam.baseH : 16 / 9;
    state.express.cars.forEach((car) => {
      const btn = layer.querySelector(`[data-express-car="${car.id}"]`);
      if (!btn) return;
      const pose = getCarPose(car, state.express.cars, anim.trainPhase, aspect);
      btn.style.left = `${pose.x * 100}%`;
      btn.style.top = `${pose.y * 100}%`;
      btn.style.opacity = pose.tunnelAlpha <= 0.06 ? '0' : String(pose.tunnelAlpha);
      btn.style.pointerEvents = pose.tunnelAlpha <= 0.06 ? 'none' : 'auto';
      const s = Math.max(0.76, Math.min(1.06, 0.76 + (pose.scale - 0.48) * 0.44));
      btn.style.transform = `translate(-50%, -85%) scale(${s.toFixed(3)})`;
    });
  }

  function handleExpressCarInteraction(carId) {
    const car = state.express.cars.find((c) => c.id === carId);
    if (!car) return;
    const aspect = cam.baseH > 0 ? cam.baseW / cam.baseH : 16 / 9;
    const pose = getCarPose(car, state.express.cars, anim.trainPhase, aspect);
    const prevCompleted = state.express.ordersCompleted || 0;
    tapExpressCar(state.express, carId, pose, state, (fxType, nx, ny) => {
      if (fxType === 'fly') anim.flyingDish = { startX: nx, startY: ny, startTs: performance.now() };
      else anim.steamPuff = { x: nx, y: ny, startTs: performance.now() };
    });
    if ((state.express.ordersCompleted || 0) > prevCompleted || (state.express.highScore || 0) > 0) {
      awardPassportStamp('WHISTLE_STOP_EXPRESS');
    }
    persistState();
    render();
  }

  // ==================== POINTER PAN, PINCH, MOUSE WHEEL & DOUBLE-TAP ZOOM ====================
  let globalPointerCleanupBound = false;
  function bindViewportGestures() {
    const vp = document.getElementById('scene-viewport');
    if (!vp) return;
    cam.pointers.clear();

    const clearDraggingUi = () => {
      const activeVp = document.getElementById('scene-viewport');
      if (activeVp) activeVp.classList.remove('is-dragging');
    };

    const endPointer = (e) => {
      if (!cam.pointers.has(e.pointerId)) return;
      const activeVp = document.getElementById('scene-viewport');
      const wasTap =
        cam.pointers.size === 1 &&
        !cam.dragMoved &&
        !cam.pointerStartedOnInteractive &&
        activeVp &&
        activeVp.contains(e.target);

      cam.pointers.delete(e.pointerId);
      if (cam.pointers.size === 1) {
        const [rem] = cam.pointers.values();
        cam.lastCenter = { x: rem.x, y: rem.y };
      } else if (cam.pointers.size === 0) {
        cam.lastCenter = null;
        cam.pointerStart = null;
        cam.pointerStartedOnInteractive = false;
        clearDraggingUi();
        if (cam.dragMoved) {
          // Allow the immediately following synthetic click (if any) to see dragMoved=true,
          // then reset so future clicks are never accidentally swallowed.
          setTimeout(() => {
            cam.dragMoved = false;
          }, 0);
        }
        if (wasTap) {
          const now = performance.now();
          if (
            cam.lastTapPos &&
            now - cam.lastTapTs < 300 &&
            Math.hypot(e.clientX - cam.lastTapPos.x, e.clientY - cam.lastTapPos.y) < 36
          ) {
            cam.scale = cam.scale > 1.25 ? 1 : 1.75;
            if (cam.scale === 1) {
              cam.tx = 0;
              cam.ty = 0;
            }
            applyCameraTransform();
            cam.lastTapTs = 0;
            cam.lastTapPos = null;
          } else {
            cam.lastTapTs = now;
            cam.lastTapPos = { x: e.clientX, y: e.clientY };
          }
        }
      }
    };

    if (!globalPointerCleanupBound) {
      globalPointerCleanupBound = true;
      window.addEventListener('pointerup', endPointer);
      window.addEventListener('pointercancel', endPointer);
      window.addEventListener('blur', () => {
        cam.pointers.clear();
        cam.lastCenter = null;
        cam.pointerStart = null;
        cam.pointerStartedOnInteractive = false;
        cam.dragMoved = false;
        clearDraggingUi();
      });
    }

    vp.addEventListener('pointerdown', (e) => {
      // Ignore right-click / middle-click on desktop mice
      if (e.pointerType === 'mouse' && e.button !== 0) return;

      // Moving Whistle-Stop Express train cars are handled immediately on pointerdown
      // so moving sprites never shift away between mousedown and mouseup or get swallowed by pan drag!
      const expressCarBtn = e.target.closest('[data-express-car]');
      if (expressCarBtn && state.express.isActive) {
        e.preventDefault();
        e.stopPropagation();
        cam.dragMoved = false;
        cam.lastExpressCarHandledTs = performance.now();
        handleExpressCarInteraction(expressCarBtn.dataset.expressCar);
        return;
      }

      const startedInteractive = !!e.target.closest('button');
      cam.pointers.set(e.pointerId, { x: e.clientX, y: e.clientY, type: e.pointerType });
      if (cam.pointers.size === 1) {
        cam.dragMoved = false;
        cam.pointerStartedOnInteractive = startedInteractive;
        cam.pointerStart = { x: e.clientX, y: e.clientY, type: e.pointerType };
        cam.lastCenter = { x: e.clientX, y: e.clientY };
      } else if (cam.pointers.size === 2) {
        cam.dragMoved = true;
        cam.pointerStartedOnInteractive = false;
        const pts = [...cam.pointers.values()];
        cam.pinchStartDist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
        cam.pinchStartScale = cam.scale;
        cam.lastCenter = { x: (pts[0].x + pts[1].x) / 2, y: (pts[0].y + pts[1].y) / 2 };
      }
    });

    vp.addEventListener('pointermove', (e) => {
      if (!cam.pointers.has(e.pointerId)) return;
      cam.pointers.set(e.pointerId, { x: e.clientX, y: e.clientY, type: e.pointerType });
      if (cam.pointers.size === 1 && cam.lastCenter) {
        // Only engage drag-panning when the stage actually overflows the viewport
        // so clicking pins/hotspots on a full-frame desktop stage never gets swallowed!
        if (!isStagePannable()) {
          cam.lastCenter = { x: e.clientX, y: e.clientY };
          return;
        }
        const baseThreshold = e.pointerType === 'mouse' ? 9 : 12;
        const threshold = cam.pointerStartedOnInteractive ? baseThreshold + 5 : baseThreshold;
        if (
          !cam.dragMoved &&
          cam.pointerStart &&
          Math.hypot(e.clientX - cam.pointerStart.x, e.clientY - cam.pointerStart.y) > threshold
        ) {
          cam.dragMoved = true;
          vp.classList.add('is-dragging');
        }
        if (cam.dragMoved) {
          cam.tx += e.clientX - cam.lastCenter.x;
          cam.ty += e.clientY - cam.lastCenter.y;
          applyCameraTransform();
        }
        cam.lastCenter = { x: e.clientX, y: e.clientY };
      } else if (cam.pointers.size === 2) {
        cam.dragMoved = true;
        vp.classList.add('is-dragging');
        const pts = [...cam.pointers.values()];
        const dist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
        if (cam.pinchStartDist > 0) {
          cam.scale = Math.max(cam.minScale, Math.min(cam.maxScale, cam.pinchStartScale * (dist / cam.pinchStartDist)));
        }
        const center = { x: (pts[0].x + pts[1].x) / 2, y: (pts[0].y + pts[1].y) / 2 };
        if (cam.lastCenter) {
          cam.tx += center.x - cam.lastCenter.x;
          cam.ty += center.y - cam.lastCenter.y;
        }
        cam.lastCenter = center;
        applyCameraTransform();
      }
    });

    vp.addEventListener(
      'wheel',
      (e) => {
        e.preventDefault();
        const rect = vp.getBoundingClientRect();
        const cx = e.clientX - (rect.left + rect.width / 2);
        const cy = e.clientY - (rect.top + rect.height / 2);
        const prevScale = cam.scale;
        const factor = e.deltaY < 0 ? 1.12 : 0.9;
        const nextScale = Math.max(cam.minScale, Math.min(cam.maxScale, prevScale * factor));
        if (nextScale !== prevScale) {
          const ratio = nextScale / prevScale;
          cam.tx = cx - (cx - cam.tx) * ratio;
          cam.ty = cy - (cy - cam.ty) * ratio;
          cam.scale = nextScale;
          if (cam.scale <= 1.001) {
            cam.tx = 0;
            cam.ty = 0;
          }
          applyCameraTransform();
        }
      },
      { passive: false }
    );
  }

  // ==================== GLOBAL CLICK DELEGATION ====================
  appEl.addEventListener('click', (e) => {
    const target = e.target.closest('button, [data-backdrop], [data-action], [data-close-title-modal]');
    if (!target) return;

    if (
      cam.dragMoved &&
      target.closest('#scene-viewport') &&
      (target.dataset.hotspot ||
        target.dataset.inlineSpot ||
        target.dataset.worldPin ||
        target.dataset.worldSpot ||
        target.dataset.expressCar ||
        target.dataset.mercProp ||
        target.dataset.aisle)
    ) {
      cam.dragMoved = false;
      return;
    }

    if (target.dataset.closeTitleModal) {
      if (target.dataset.closeTitleModal === 'backdrop' && e.target !== target) return;
      titleModal = null;
      soundFx.playChime();
      render();
      return;
    }

    if (target.dataset.chapterIdx !== undefined) {
      const nextIdx = parseInt(target.dataset.chapterIdx, 10);
      if (!Number.isNaN(nextIdx)) {
        titleModal = { type: 'BOOK_READER', chapterIndex: nextIdx };
        soundFx.playChime();
        render();
      }
      return;
    }

    if (target.dataset.chapterNav !== undefined && titleModal?.type === 'BOOK_READER') {
      const delta = parseInt(target.dataset.chapterNav, 10) || 0;
      const total = (BOOK_CHAPTERS || []).length;
      const nextIdx = Math.max(0, Math.min(total - 1, (titleModal.chapterIndex || 0) + delta));
      titleModal = { type: 'BOOK_READER', chapterIndex: nextIdx };
      soundFx.playChime();
      render();
      return;
    }

    if (target.dataset.visitChapterRoom) {
      const roomId = target.dataset.visitChapterRoom;
      titleModal = null;
      soundFx.playChime();
      state.gameMode = 'FREE_EXPLORE';
      goToRoom(roomId, { showExterior: false });
      return;
    }

    if (target.dataset.launchPuzzle) {
      const entry = (PUZZLE_DIRECTORY || []).find((p) => p.id === target.dataset.launchPuzzle);
      if (entry) {
        const modalPuzzles = new Set([
          'SMART_HOUSE_PANEL',
          'OVEN_DIAL_LOCK',
          'TRAIN_CHIMES',
          'BEDROCK_SWITCHBOARD',
          'RESONANT_RINGS',
        ]);
        titleModal = null;
        state.gameMode = 'FREE_EXPLORE';
        soundFx.playChime();
        if (entry.houseMiniGame) {
          openHouseMiniGame(entry.houseMiniGame);
          return;
        }
        goToRoom(entry.roomId, { showExterior: false });
        if (entry.isMiniGame) {
          openWhistleStopMiniGame();
        } else if (modalPuzzles.has(entry.id)) {
          state.modal = { type: 'PUZZLE', payload: { puzzleType: entry.id } };
          render();
        }
      }
      return;
    }

    if (target.dataset.title) {
      soundFx.playChime();
      if (target.dataset.title === 'new') {
        titleModal = null;
        const best = state.express.highScore;
        const houseBest = { ...(state.houseMiniGameBestScores || {}) };
        const savedStamps = [...(state.unlockedPassportStamps || [])];
        const savedBadges = [...(state.unlockedPassportBadges || [])];
        state = createFreshState();
        state.gameMode = 'STORY';
        state.express.highScore = best;
        state.houseMiniGameBestScores = houseBest;
        state.unlockedPassportStamps = savedStamps;
        state.unlockedPassportBadges = savedBadges;
        goToRoom('EXTERIOR');
      } else if (target.dataset.title === 'continue') {
        titleModal = null;
        if (state.gameMode === 'STORY') {
          resumeChapterOneLocation();
        } else {
          goToRoom(state.roomId, { showExterior: state.viewingExterior });
        }
      } else if (target.dataset.title === 'world') {
        titleModal = null;
        state.gameMode = 'FREE_EXPLORE';
        persistState();
        openWorldMap();
      } else if (target.dataset.title === 'express') {
        titleModal = null;
        state.gameMode = 'FREE_EXPLORE';
        goToRoom('GRAVY_TRAIN', { showExterior: false });
        openWhistleStopMiniGame();
      } else if (target.dataset.title === 'book-reader') {
        titleModal = { type: 'BOOK_READER', chapterIndex: 0 };
        render();
      } else if (target.dataset.title === 'puzzle-hub') {
        titleModal = { type: 'PUZZLE_HUB' };
        render();
      } else if (target.dataset.title === 'passport') {
        titleModal = { type: 'PASSPORT' };
        render();
      }
      return;
    }

    if (target.dataset.finale) {
      if (target.dataset.finale === 'map') openWorldMap();
      else {
        state.screen = 'TITLE';
        titleModal = null;
        render();
      }
      return;
    }

    if (target.dataset.jumpRoom) {
      const roomId = target.dataset.jumpRoom;
      const ch1Rooms = new Set(['EXTERIOR', 'PORCH', 'MUDROOM', 'SMART_HOUSE']);
      if (state.gameMode === 'STORY' && !ch1Rooms.has(roomId)) {
        state.gameMode = 'FREE_EXPLORE';
        showToast('Free Exploration Mode (Chapter 1 Story progress saved!)');
      }
      goToRoom(roomId, { showExterior: false });
      return;
    }

    if (target.dataset.worldPin) {
      const roomId = target.dataset.worldPin;
      const ch1Rooms = new Set(['EXTERIOR', 'PORCH', 'MUDROOM', 'SMART_HOUSE']);
      if (state.gameMode === 'STORY' && !ch1Rooms.has(roomId)) {
        state.gameMode = 'FREE_EXPLORE';
        showToast('Free Exploration Mode (Chapter 1 Story progress saved!)');
      }
      goToRoom(roomId, { showExterior: !!ROOMS[roomId]?.exterior });
      return;
    }
    if (target.dataset.worldSpot) {
      const spot = WORLD_DISCOVERIES.find((s) => s.id === target.dataset.worldSpot);
      if (spot) {
        soundFx.playChime();
        const isClinicNext = spot.id === 'disc_clinic' && state.ch1?.clinicUnlocked;
        const body = isClinicNext
          ? "Dr. Arthur's Clinic Cottage is unlocked as your next Story Mode destination! Chapter 2 will begin right here after the ceiling-ladder adventure."
          : spot.description;
        addJournal('Faraday Falls Valley', `${spot.badge}: ${spot.title}`, body);
        showDialogue(isClinicNext ? "🏥 Dr. Arthur's Clinic (Next • Ch. 2)" : `${spot.title} (${spot.badge})`, body);
        persistState();
        render();
      }
      return;
    }

    if (target.dataset.expressCar) {
      // Skip if already handled immediately on pointerdown (keeps keyboard Enter/Space working too!)
      if (performance.now() - cam.lastExpressCarHandledTs < 350) return;
      handleExpressCarInteraction(target.dataset.expressCar);
      return;
    }

    if (target.dataset.express) {
      const act = target.dataset.express;
      if (act === 'close') {
        state.express.isActive = false;
        state.express.selectedPlate = false;
      } else if (act === 'speed') {
        state.express.bulletMode = !state.express.bulletMode;
        soundFx.playChime();
      } else if (act === 'plate') {
        if (state.express.emptyPlatesRemaining > 0) {
          state.express.selectedPlate = !state.express.selectedPlate;
          state.express.feedback = state.express.selectedPlate
            ? 'Holding empty plate! Tap any glowing cyan Return flatcar to load it!'
            : 'Empty plate set back on your table tray.';
          soundFx.playChime();
        }
      } else if (act === 'next') {
        startNextExpressOrder(state.express);
      } else if (act === 'reset') {
        resetExpressRun(state.express);
      }
      render();
      return;
    }

    if (target.dataset.inlineSpot) {
      handleInlineSpotClick(target.dataset.inlineSpot);
      return;
    }

    if (target.dataset.inlineAction) {
      handleInlineAction(target.dataset.inlineAction, target.dataset.inlinePayload);
      return;
    }

    if (target.dataset.hotspot) {
      handleHotspotClick(target.dataset.hotspot);
      return;
    }

    if (target.dataset.edgePanTarget) {
      const kind = target.dataset.edgePanKind;
      const dest = target.dataset.edgePanTarget;
      const dir = target.dataset.edgePanDir || 'right';
      if (kind === 'pantry-spin') {
        handleInlineAction('pantry-spin', dest);
        return;
      }
      if (kind === 'smart') {
        state.smartHouseView = dest;
        if (state.gameMode === 'STORY') {
          if (dest === 'KITCHEN_PANTRY') state.ch1.enteredKitchen = true;
          if (dest === 'GREAT_ROOM') state.ch1.enteredDiningRoom = true;
          if (dest === 'UPSTAIRS_HALLWAY') state.ch1.enteredUpstairsHallway = true;
        }
      } else if (kind === 'kids') {
        state.kidsWingView = dest;
      }
      soundFx.playChime();
      persistState();
      render();
      resetCamera(getActiveSceneMeta().aspect);
      triggerEdgePanAnimation(dir);
      return;
    }

    if (target.dataset.smartView) {
      state.smartHouseView = target.dataset.smartView;
      soundFx.playChime();
      render();
      resetCamera(getActiveSceneMeta().aspect);
      return;
    }
    if (target.dataset.kidsView) {
      state.kidsWingView = target.dataset.kidsView;
      soundFx.playChime();
      render();
      resetCamera(getActiveSceneMeta().aspect);
      return;
    }
    if (target.dataset.openHouseGame) {
      openHouseMiniGame(target.dataset.openHouseGame);
      return;
    }
    if (target.dataset.passportPlay) {
      const stamp = (PASSPORT_STAMPS || []).find((s) => s.id === target.dataset.passportPlay);
      if (stamp) {
        titleModal = null;
        state.modal = null;
        state.gameMode = 'FREE_EXPLORE';
        if (stamp.isExpress) {
          goToRoom('GRAVY_TRAIN', { showExterior: false });
          openWhistleStopMiniGame();
        } else if (stamp.miniGame) {
          openHouseMiniGame(stamp.miniGame);
        }
      }
      return;
    }
    if (target.dataset.mercProp) {
      handleMercantilePropClick(target.dataset.mercProp);
      return;
    }
    if (target.dataset.aisle) {
      selectGroceryAisle(target.dataset.aisle);
      return;
    }

    if (target.dataset.ch1NotebookPage !== undefined) {
      const pageIdx = parseInt(target.dataset.ch1NotebookPage, 10);
      if (!Number.isNaN(pageIdx)) {
        state.ch1.notebookPage = pageIdx;
        soundFx.playChime();
        persistState();
        render();
      }
      return;
    }

    if (target.dataset.ch1OpenJournal) {
      state.journalTab = target.dataset.ch1OpenJournal === 'story' ? 'story' : 'manual';
      state.modal = { type: 'JOURNAL' };
      soundFx.playChime();
      render();
      return;
    }

    if (target.dataset.journalTab) {
      const tab = target.dataset.journalTab;
      state.journalTab = tab === 'story' ? 'story' : tab === 'dialogues' ? 'dialogues' : 'manual';
      soundFx.playChime();
      render();
      return;
    }

    if (target.dataset.reopenDialogue) {
      reopenDialogueById(target.dataset.reopenDialogue);
      return;
    }

    if (target.dataset.ch1PantryAction) {
      handleCh1PantryAction(target.dataset.ch1PantryAction);
      return;
    }

    if (target.dataset.ch1CompleteAction) {
      const act = target.dataset.ch1CompleteAction;
      state.modal = null;
      if (act === 'map') {
        openWorldMap();
      } else if (act === 'free-explore') {
        state.gameMode = 'FREE_EXPLORE';
        persistState();
        openWorldMap();
      }
      return;
    }

    if (target.dataset.invItem) {
      const id = target.dataset.invItem;
      const item = ITEMS[id];
      if (id === 'SMART_HOUSE_MANUAL' && renderLabNotebookModalHtml) {
        state.modal = { type: 'LAB_NOTEBOOK' };
      } else if (item.clueText) {
        state.modal = { type: 'CLUE', payload: item };
      } else {
        state.selectedItemId = state.selectedItemId === id ? null : id;
        state.storyTicker = state.selectedItemId
          ? `Holding ${item.name}! Tap the matching spot in the room to use it.`
          : ROOMS[state.roomId].introStory;
      }
      soundFx.playChime();
      render();
      return;
    }
    if (target.dataset.mudTray) {
      const id = target.dataset.mudTray;
      state.mudroom.selected = state.mudroom.selected === id ? null : id;
      const item = MUDROOM_ITEMS.find((m) => m.id === id);
      if (state.mudroom.selected && item) {
        state.storyTicker = `Holding ${item.name}! Tap the ${MUDROOM_ZONES[item.targetZone].label} above!`;
      }
      soundFx.playChime();
      render();
      return;
    }

    if (target.dataset.choiceId) {
      const ev = CHOICES[target.dataset.choiceId];
      const opt = ev?.options.find((o) => o.id === target.dataset.optId);
      if (ev && opt) {
        state.choicesMade[ev.id] = opt;
        state.modal = null;
        soundFx.playVictory();
        addJournal(ROOMS[state.roomId].title, `${ev.speakerName}: ${opt.cheerTag}`, opt.reaction);
        showDialogue(ev.speakerName, opt.reaction);
        persistState();
        render();
      }
      return;
    }

    if (target.dataset.puzzleAction) {
      handlePuzzleAction(target.dataset.puzzleAction, parseInt(target.dataset.idx || '0', 10), state, onPuzzleSolved);
      persistState();
      render();
      return;
    }

    if (target.dataset.dialogueAction === 'run' && state.dialogue) {
      e.stopPropagation();
      const { actionType, actionPayload } = state.dialogue;
      archiveCurrentDialogue();
      state.dialogue = null;
      state.dialogueQueue = [];
      state.dialogueMinimized = false;
      if (actionType === 'GOTO') goToRoom(actionPayload);
      else if (actionType === 'CH1_ENTER_LIVING') {
        enterStoryLivingRoom();
      } else if (actionType === 'OPEN_NOTEBOOK') {
        state.modal = { type: 'LAB_NOTEBOOK' };
        soundFx.playChime();
        render();
      } else if (actionType === 'CH1_GOTO_KITCHEN') {
        state.smartHouseView = 'KITCHEN_PANTRY';
        state.ch1.enteredKitchen = true;
        soundFx.playChime();
        persistState();
        render();
        resetCamera(getActiveSceneMeta().aspect);
      } else if (actionType === 'CH1_GOTO_DINING') {
        state.smartHouseView = 'GREAT_ROOM';
        state.ch1.enteredDiningRoom = true;
        soundFx.playChime();
        persistState();
        render();
        resetCamera(getActiveSceneMeta().aspect);
      } else if (actionType === 'CH1_OPEN_PANTRY_FOR_KEY') {
        state.smartHouseView = 'KITCHEN_PANTRY';
        state.ch1.pantryShelfIndex = 2;
        state.modal = { type: 'ENDLESS_PANTRY' };
        soundFx.playChime();
        persistState();
        render();
      } else if (actionType === 'CH1_GOTO_UPSTAIRS') {
        handleChapterOneAction('CLIMB_STAIRS');
      } else if (actionType === 'OPEN_CH1_COMPLETE') {
        state.modal = { type: 'CH1_COMPLETE' };
        soundFx.playVictory();
        render();
      } else if (actionType === 'FINALE') {
        state.screen = 'FINALE';
        soundFx.playVictory();
        render();
      } else if (actionType === 'CLUE') {
        state.modal = { type: 'CLUE', payload: ITEMS[actionPayload] };
        render();
      } else if (actionType === 'USE_ITEM') {
        const h = getActiveSceneMeta().hotspots.find((x) => x.id === actionPayload.hotspotId);
        if (h) placeItemOnHotspot(h, actionPayload.itemId);
      } else if (actionType === 'OPEN_HOUSE_GAME') {
        openHouseMiniGame(actionPayload);
      }
      return;
    }

    if (target.dataset.backdrop) {
      if (e.target === target) {
        if (state.modal?.type === 'HOUSE_MINIGAME') {
          const closeBtn = document.querySelector('#house-game-mount [data-hg="close"]');
          if (closeBtn) {
            closeBtn.click();
            return;
          }
          if (typeof unmountHouseMiniGame === 'function') unmountHouseMiniGame();
          mountedHouseGameKey = null;
        }
        state.modal = null;
        render();
      }
      return;
    }

    const action = target.dataset.action;
    if (!action) return;

    if (action === 'next-dialogue') {
      advanceOrDismissDialogue();
    } else if (action === 'dismiss-dialogue') {
      dismissDialogue();
    } else if (action === 'minimize-dialogue') {
      state.dialogueMinimized = true;
      soundFx.playChime();
      render();
    } else if (action === 'expand-dialogue') {
      state.dialogueMinimized = false;
      soundFx.playChime();
      render();
    } else if (action === 'open-notebook') {
      state.modal = { type: 'LAB_NOTEBOOK' };
      soundFx.playChime();
      render();
    } else if (action === 'resume-story') {
      state.modal = null;
      resumeChapterOneLocation();
    } else if (action === 'close-modal') {
      state.modal = null;
      render();
    } else if (action === 'hint') {
      triggerFluffHint();
    } else if (action === 'rooms') {
      state.modal = { type: 'ROOMS' };
      soundFx.playChime();
      render();
    } else if (action === 'passport') {
      state.modal = { type: 'PASSPORT' };
      soundFx.playChime();
      render();
    } else if (action === 'jump-map') {
      openWorldMap();
    } else if (action === 'go-title') {
      state.screen = 'TITLE';
      state.modal = null;
      render();
    } else if (action === 'map') {
      if (state.screen === 'WORLD_MAP') goToRoom(state.roomId);
      else openWorldMap();
    } else if (action === 'resume-room') {
      goToRoom(state.roomId);
    } else if (action === 'journal') {
      state.modal = { type: 'JOURNAL' };
      soundFx.playChime();
      render();
    } else if (action === 'fit-toggle') {
      cam.userChoseFitMode = true;
      cam.fitMode = cam.fitMode === 'fill' ? 'fit' : 'fill';
      resetCamera(cam.activeAspect || getActiveSceneMeta().aspect);
      render();
    } else if (action === 'zoom-out') {
      cam.scale = Math.max(cam.minScale, +(cam.scale / 1.18).toFixed(3));
      if (cam.scale <= 1.001) {
        cam.tx = 0;
        cam.ty = 0;
      }
      applyCameraTransform();
    } else if (action === 'zoom-in') {
      cam.scale = Math.min(cam.maxScale, +(cam.scale * 1.22).toFixed(3));
      applyCameraTransform();
    } else if (action === 'zoom-wide-fit') {
      const isAtFit = Math.abs(cam.scale - 1) <= 0.04;
      cam.scale = isAtFit ? 0.84 : 1;
      cam.tx = 0;
      cam.ty = 0;
      applyCameraTransform();
    } else if (action === 'mute') {
      if (typeof soundFx?.toggleMute === 'function') soundFx.toggleMute();
      render();
    } else if (action === 'toggle-labels') {
      state.showHotspotLabels = !state.showHotspotLabels;
      render();
    } else if (action === 'step-outside') {
      state.viewingExterior = true;
      state.storyTicker = ROOMS[state.roomId].exterior.introStory;
      soundFx.playChime();
      render();
      resetCamera(getActiveSceneMeta().aspect);
    } else if (action === 'launch-express') {
      openWhistleStopMiniGame();
    } else if (action === 'next-room') {
      const next = ROOMS[state.roomId]?.nextRoomId;
      if (next === 'FINALE') {
        state.screen = 'FINALE';
        soundFx.playVictory();
        render();
      } else if (next) {
        goToRoom(next, { showExterior: !!ROOMS[next]?.exterior });
      }
    }
  });

  // ==================== REALTIME CANVAS EFFECTS LOOP ====================
  function tick(ts) {
    const dt = anim.lastTs ? Math.min(100, ts - anim.lastTs) : 16;
    anim.lastTs = ts;
    anim.phase = (anim.phase + dt / 8000) % 1;

    const baseLoopMs = state.express.isActive ? (state.express.bulletMode ? 4800 : 9000) : 10500;
    const mult = state.express.isActive ? speedMultiplierFor(state.express.ordersCompleted) : 1;
    const effMs = Math.max(2200, baseLoopMs / mult);
    anim.trainPhase = (anim.trainPhase + dt / effMs) % 1;

    if (state.screen === 'TITLE') {
      const c = document.getElementById('title-snow-canvas');
      if (c) {
        const dpr = getCrispPixelRatio(1);
        const cssW = Math.max(1, c.clientWidth || window.innerWidth);
        const cssH = Math.max(1, c.clientHeight || window.innerHeight);
        const cw = Math.min(4096, Math.round(cssW * dpr));
        const ch = Math.min(4096, Math.round(cssH * dpr));
        if (c.width !== cw || c.height !== ch) {
          c.width = cw;
          c.height = ch;
        }
        const ctx = c.getContext('2d');
        ctx.imageSmoothingEnabled = true;
        ctx.imageSmoothingQuality = 'high';
        ctx.setTransform(cw / cssW, 0, 0, ch / cssH, 0, 0);
        drawSceneEffect(ctx, cssW, cssH, 'OUTDOOR_SNOW', anim.phase);
      }
    } else if (state.screen === 'PLAYING' || state.screen === 'WORLD_MAP') {
      const c = document.getElementById('scene-effects-canvas');
      const worldEl = document.getElementById('scene-world');
      const drawW = (worldEl && worldEl.clientWidth) || cam.baseW;
      const drawH = (worldEl && worldEl.clientHeight) || cam.baseH;
      if (c && drawW > 0 && drawH > 0) {
        const dpr = getCrispPixelRatio(cam.scale);
        const rawW = Math.round(drawW * dpr);
        const rawH = Math.round(drawH * dpr);
        const maxEdge = 4096;
        const clampRatio = Math.min(1, maxEdge / Math.max(1, rawW, rawH));
        const cw = Math.max(1, Math.round(rawW * clampRatio));
        const ch = Math.max(1, Math.round(rawH * clampRatio));
        if (c.width !== cw || c.height !== ch) {
          c.width = cw;
          c.height = ch;
        }
        const ctx = c.getContext('2d');
        ctx.imageSmoothingEnabled = true;
        ctx.imageSmoothingQuality = 'high';
        ctx.setTransform(cw / drawW, 0, 0, ch / drawH, 0, 0);

        const meta = getActiveSceneMeta();
        const grocerySpinProgress = anim.grocerySpinStart ? Math.min(1, (ts - anim.grocerySpinStart) / 1150) : 0;
        if (grocerySpinProgress >= 1) anim.grocerySpinStart = 0;

        const mudroomFloodProgress = anim.mudroomFloodStart ? Math.min(1, (ts - anim.mudroomFloodStart) / 2500) : 0;
        if (mudroomFloodProgress >= 1) anim.mudroomFloodStart = 0;

        const livingRoomFlickerProgress = anim.livingRoomFlickerStart
          ? Math.min(1, (ts - anim.livingRoomFlickerStart) / 1650)
          : 0;
        if (livingRoomFlickerProgress >= 1) anim.livingRoomFlickerStart = 0;

        let flyingDish = null;
        if (anim.flyingDish) {
          const p = (ts - anim.flyingDish.startTs) / 520;
          if (p < 1) flyingDish = { ...anim.flyingDish, progress: p };
          else anim.flyingDish = null;
        }

        let steamPuff = null;
        if (anim.steamPuff) {
          const p = (ts - anim.steamPuff.startTs) / 680;
          if (p < 1) steamPuff = { ...anim.steamPuff, progress: p };
          else anim.steamPuff = null;
        }

        drawSceneEffect(ctx, drawW, drawH, meta.effectId, anim.phase, {
          trainPhase: anim.trainPhase,
          expressState: meta.effectId === 'WHISTLE_STOP' ? state.express : null,
          grocerySpinProgress,
          mudroomFloodProgress,
          livingRoomFlickerProgress,
          bubblesActive: state.bubblesActive,
          flyingDish,
          steamPuff,
        });

        if (state.express.isActive && meta.effectId === 'WHISTLE_STOP') {
          updateExpressCarButtonPositions();
        }
      }
    }

    requestAnimationFrame(tick);
  }

  window.addEventListener('keydown', (e) => {
    const tag = (e.target && e.target.tagName) || '';
    if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') return;
    if (e.shiftKey && (e.key === 'D' || e.key === 'd') && (state.screen === 'PLAYING' || state.screen === 'WORLD_MAP')) {
      e.preventDefault();
      state.showHotspotLabels = !state.showHotspotLabels;
      render();
      return;
    }
    if (e.key === 'Escape') {
      if (state.screen === 'TITLE' && titleModal) {
        titleModal = null;
        render();
      } else if (state.modal) {
        state.modal = null;
        render();
      } else if (state.dialogue) {
        dismissDialogue();
      }
    }
  });

  window.addEventListener('resize', () => {
    if (!cam.userChoseFitMode) {
      cam.fitMode = isWideDesktopViewport() ? 'fit' : 'fill';
    }
    if (state.screen === 'PLAYING' || state.screen === 'WORLD_MAP') {
      resetCamera(cam.activeAspect || getActiveSceneMeta().aspect);
    }
  });

  render();
  requestAnimationFrame(tick);
})(window);
