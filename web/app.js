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

  const SAVE_KEY = 'faraday_falls_web_save_v1';
  const appEl = document.getElementById('app');

  function createFreshState() {
    return {
      screen: 'TITLE', // TITLE | WORLD_MAP | PLAYING | FINALE
      roomId: 'EXTERIOR',
      unlockedBuildings: ['EXTERIOR', 'PORCH', 'MUDROOM'],
      visitedRooms: ['EXTERIOR'],
      viewingExterior: false,
      smartHouseView: 'GREAT_ROOM',
      kidsWingView: 'AURORA_LAB',
      fluffRescued: false,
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
      modal: null, // { type: 'PUZZLE'|'CHOICE'|'JOURNAL'|'CLUE'|'ROOMS', payload }
      toast: null,
      express: createInitialExpressState(),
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
        unlockedBuildings: Array.isArray(parsed.unlockedBuildings) && parsed.unlockedBuildings.length
          ? [...new Set(parsed.unlockedBuildings)]
          : base.unlockedBuildings,
        visitedRooms: Array.isArray(parsed.visitedRooms) && parsed.visitedRooms.length
          ? [...new Set(parsed.visitedRooms)]
          : [parsed.roomId || 'EXTERIOR'],
        screen: 'TITLE',
        dialogue: null,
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
        savedAt: Date.now(),
      };
      localStorage.setItem(SAVE_KEY, JSON.stringify(snapshot));
      hasExistingSave = true;
    } catch (_) {}
  }

  // ==================== PERSISTENT STAGE & REALTIME ANIMATION ====================
  let mountedScreenMode = null; // 'TITLE' | 'FINALE' | 'STAGE'
  let lastSceneImageSrc = '';
  let lastExpressCarKey = '';
  let lastMercantileKey = '';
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
    minScale: 1,
    maxScale: 2.8,
    tx: 0,
    ty: 0,
    baseW: 1200,
    baseH: 675,
    activeAspect: 16 / 9,
    fitMode: isWideDesktopViewport() ? 'fit' : 'fill', // 'fit' (centered locked stage) or 'fill' (immersive portrait pan)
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

  function showDialogue(speaker, text, extra = {}) {
    state.dialogue = { speaker, text, ...extra };
    state.storyTicker = text;
  }

  function addJournal(roomTitle, title, body) {
    if (state.journal.some((e) => e.title === title)) return;
    state.journal.unshift({ roomTitle, title, body });
  }

  function getActiveSceneMeta() {
    if (state.screen === 'WORLD_MAP') {
      return {
        title: 'Faraday Falls Valley',
        subtitle: 'Tap any landmark pin to visit or explore',
        image: imgPath('img_world_faraday_map.jpg'),
        aspect: 16 / 9,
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
        aspect: room.exterior.aspect || 16 / 9,
        effectId: 'OUTDOOR_SNOW',
        hotspots: room.exterior.hotspots,
      };
    }
    if (room.id === 'SMART_HOUSE') {
      const sv = room.subViews[state.smartHouseView];
      return {
        title: `${room.title} — ${sv.label}`,
        subtitle: room.subtitle,
        image: sv.image,
        aspect: sv.aspect || room.aspect || 16 / 9,
        effectId: sv.effectId,
        hotspots: room.hotspots,
      };
    }
    if (room.id === 'KIDS_WING') {
      const sv = room.subViews[state.kidsWingView];
      return {
        title: `${room.title} — ${sv.label}`,
        subtitle: room.subtitle,
        image: sv.image,
        aspect: sv.aspect || room.aspect || 16 / 9,
        effectId: sv.effectId,
        hotspots: room.hotspots,
      };
    }
    return {
      title: room.title,
      subtitle: room.subtitle,
      image: room.image,
      aspect: room.aspect || 16 / 9,
      effectId: room.effectId || 'NONE',
      hotspots: room.hotspots,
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
    worldEl.style.height = 'auto';
    worldEl.style.aspectRatio = `${(cam.activeAspect || 16 / 9).toFixed(6)}`;
    if (worldEl.clientHeight > 0) {
      cam.baseH = Math.round(worldEl.clientHeight);
    }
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
    state.screen = 'PLAYING';
    state.roomId = roomId;
    if (!state.unlockedBuildings.includes(roomId)) state.unlockedBuildings.push(roomId);
    if (!state.visitedRooms.includes(roomId)) state.visitedRooms.push(roomId);
    state.viewingExterior = showExterior && !!room.exterior;
    state.selectedItemId = null;
    state.hintTargetId = null;
    state.dialogue = null;
    state.modal = null;
    state.express.isActive = false;
    state.express.selectedPlate = false;
    state.storyTicker = state.viewingExterior ? room.exterior.introStory : room.introStory;
    soundFx.playChime();
    persistState();
    render();
    resetCamera(getActiveSceneMeta().aspect);
  }

  function openWorldMap() {
    state.screen = 'WORLD_MAP';
    state.dialogue = null;
    state.modal = null;
    state.express.isActive = false;
    soundFx.playChime();
    render();
    resetCamera(16 / 9);
  }

  // ==================== CONTEXTUAL FLUFF HINT ====================
  function triggerFluffHint() {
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

    const hotspots = room.hotspots || [];
    const rescue = hotspots.find((h) => h.kind === 'RESCUE_FLUFF' && !state.fluffRescued);
    if (rescue) {
      state.hintTargetId = rescue.id;
      showDialogue('Hint ✨', 'Something snowy and shimmering is peeking outside the arched window on the right—tap it!');
      render();
      return;
    }
    const missingItemSpot = hotspots.find(
      (h) => h.kind === 'FIND_ITEM' && !state.inventory.includes(h.itemId) && !state.usedItems.includes(h.itemId)
    );
    if (missingItemSpot) {
      state.hintTargetId = missingItemSpot.id;
      showDialogue('Fluff Hint ✨', `Check the ${missingItemSpot.label}—there's something useful tucked right there!`);
      render();
      return;
    }
    const puzzleSpot = hotspots.find((h) => h.kind === 'PUZZLE' && !state.solvedPuzzles.includes(h.puzzleType));
    if (puzzleSpot) {
      state.hintTargetId = puzzleSpot.id;
      showDialogue('Fluff Hint ✨', `Head over to the ${puzzleSpot.label} to solve this room's contraption!`);
      render();
      return;
    }
    const transSpot = hotspots.find((h) => h.kind === 'TRANSITION');
    if (transSpot) {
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
            `Splash! Pressing SYSTEM START before stowing all 6 winter items triggered the self-cleaning floor wave! Put away all 6 items (${state.mudroom.placed.length}/6 done), then press SYSTEM START again.`
          );
        } else if (!state.mudroom.systemActivated) {
          state.mudroom.systemActivated = true;
          if (!state.solvedPuzzles.includes('MUDROOM_SYSTEM')) state.solvedPuzzles.push('MUDROOM_SYSTEM');
          soundFx.playVictory();
          addJournal(
            'The Mudless Mudroom',
            'Mudroom Mastered!',
            'All 6 winter items stowed cleanly—the Sterling Smart House warmed right up!'
          );
          showDialogue(
            'System Online!',
            'DING-CHIME! Warm golden lights sweep through the house and the interior doorway unlocks! Tap the right door to enter the Sterling Smart House.',
            {
              actionLabel: 'Enter Smart House ▸',
              actionType: 'GOTO',
              actionPayload: 'SMART_HOUSE',
            }
          );
          persistState();
        } else {
          showDialogue(
            'System Online',
            'The Mudless Mudroom is dry, warm, and ready—head through the right doorway into the Smart House!'
          );
        }
        render();
        return;
      }

      case 'MUDROOM_EXIT':
        if (state.mudroom.systemActivated) {
          goToRoom('SMART_HOUSE');
        } else {
          soundFx.playSteamPuff();
          showDialogue(
            'Door Locked',
            'Stow all 6 winter items and press the left wall SYSTEM START panel to unlock the Smart House!'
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
            'Rows of gleaming spice jars and preserves spin lazily inside the impossibly deep pantry.'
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
            : 'Click! The rainbow bubble dispenser pauses with a cheerful pop.'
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
          'You grind fragrant lavender and two luminous mountain mineral flecks together in the stone mortar—a cool minty shimmer rises over the stained-glass counter!'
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

      case 'LORE':
        soundFx.playChime();
        showDialogue(h.title, h.story);
        render();
        return;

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
      renderTitleScreen();
      return;
    }
    if (state.screen === 'FINALE') {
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
                  const isSolved = !p.isMiniGame && !p.isInteractive && state.solvedPuzzles.includes(p.id);
                  let badge = isSolved ? '✓ Solved' : 'Play ▸';
                  if (p.isMiniGame) {
                    badge = state.express.highScore > 0 ? `🏆 Best ${state.express.highScore}` : 'Arcade ▸';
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
    return '';
  }

  function renderTitleScreen() {
    mountedScreenMode = 'TITLE';
    lastSceneImageSrc = '';
    lastExpressCarKey = '';
    const savedRoomTitle = ROOMS[state.roomId]?.title || 'Sterling Smart House';
    const unlockedCount = (state.unlockedBuildings || []).length;
    const muted = isAudioMuted();
    appEl.innerHTML = `
      <div class="title-screen">
        <canvas id="title-snow-canvas" class="title-canvas"></canvas>
        <header class="title-topbar">
          <button type="button" class="title-eyebrow" data-title="book-reader" title="Open Chapters 1–15 Story Reader">
            ❄️ Chapters 1–15 • Winter Mystery
          </button>
          <button type="button" class="title-mute-btn" data-action="mute" aria-label="${muted ? 'Unmute audio' : 'Mute audio'}" title="${muted ? 'Turn sound on' : 'Mute sound'}">
            ${muted ? '🔇 Muted' : '🔊 Sound On'}
          </button>
        </header>

        <main class="title-shell">
          <button type="button" class="title-hero-frame" data-title="world" aria-label="Explore Faraday Falls Valley Town Map">
            <img class="title-hero-img" src="${imgPath('img_world_faraday_map.jpg')}" alt="Illustrated snow-covered Faraday Falls valley town" />
            <div class="title-hero-scrim"></div>
            <div class="title-hero-overlay">
              <div>
                <h1 class="title-logo">Faraday Falls</h1>
                <p class="title-tagline">A Cozy Winter Hidden-Object & Clockwork Mystery</p>
              </div>
              <span class="title-hero-chip">🗺️ Open Town Map ▸</span>
            </div>
          </button>

          <div class="title-content-grid">
            <section class="title-glass-panel" aria-label="Explore Faraday Falls features">
              <p class="title-subtitle">
                Step inside the snow-lit valley of Faraday Falls. Explore cozy clockwork shops, read all 15 illustrated story chapters, tame quirky smart-house contraptions, and serve dishes aboard the Whistle-Stop Express.
              </p>
              <div class="title-feature-grid">
                <button type="button" class="feature-card-btn" data-title="world">
                  <span class="feature-card-icon" aria-hidden="true">🏘️</span>
                  <span class="feature-card-text">
                    <span class="feature-card-title">Playable Town</span>
                    <span class="feature-card-sub">Explore 13 snowy landmarks</span>
                  </span>
                </button>
                <button type="button" class="feature-card-btn" data-title="book-reader">
                  <span class="feature-card-icon" aria-hidden="true">📖</span>
                  <span class="feature-card-text">
                    <span class="feature-card-title">Book Scenes</span>
                    <span class="feature-card-sub">Read Chapters 1–15</span>
                  </span>
                </button>
                <button type="button" class="feature-card-btn" data-title="puzzle-hub">
                  <span class="feature-card-icon" aria-hidden="true">🧩</span>
                  <span class="feature-card-text">
                    <span class="feature-card-title">Cozy Puzzles</span>
                    <span class="feature-card-sub">${state.solvedPuzzles.length}/6 solved + trains</span>
                  </span>
                </button>
              </div>
            </section>

            <section class="title-card" aria-label="Start or resume your adventure">
              ${
                hasExistingSave
                  ? `<div class="save-summary-pill">
                       <div class="save-summary-top">💾 Saved at ${savedRoomTitle}</div>
                       <div class="save-summary-meta">⚡ Quark ${state.quarkEnergy}% • 🏛️ ${unlockedCount} Unlocked • 🧩 ${state.solvedPuzzles.length}/6 • 🏆 Best ${state.express.highScore}</div>
                     </div>
                     <button type="button" class="btn-primary" data-title="continue">▶ Continue Adventure</button>
                     <div class="title-row">
                       <button type="button" class="btn-secondary" data-title="new">✨ New Game</button>
                       <button type="button" class="btn-accent-green" data-title="world">🗺️ Valley Map</button>
                     </div>`
                  : `<button type="button" class="btn-primary" data-title="new">✨ New Game</button>
                     <button type="button" class="btn-accent-green" data-title="world">🗺️ Explore Valley Map</button>`
              }
              <button type="button" class="btn-secondary" data-title="express">🚂 Whistle-Stop Express (Best: ${state.express.highScore})</button>
              <p class="title-foot-note">Progress saves automatically • Works seamlessly on phone & desktop</p>
            </section>
          </div>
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
        <img class="title-bg" src="${imgPath('img_room_main_street_faraday.jpg')}" alt="Faraday Falls Holiday Square" />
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
              <div id="hotspots-layer" class="hotspots-layer"></div>
              <div id="express-cars-layer" class="hotspots-layer"></div>
            </div>
          </div>
          <div id="express-ticket-slot"></div>
          <div id="bottom-dock-slot" class="bottom-dock"></div>
        </div>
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
      'SLEDDING_HILL',
      'SECRET_LAB',
      'MAIN_STREET',
    ];
    return `
      <div class="modal-header">
        <div>
          <h2 class="modal-title">🚪 Faraday Falls Rooms</h2>
          <p class="modal-subtitle">Jump straight to any room or cozy storefront (${state.solvedPuzzles.length}/6 puzzles solved)</p>
        </div>
        <button class="modal-close" data-action="close-modal" aria-label="Close">✕</button>
      </div>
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

    // 2. Hotspots layer
    let hotspotsHtml = '';
    if (isMap) {
      hotspotsHtml =
        WORLD_PINS.map(
          (pin) => `
            <button class="world-pin" style="left:${pin.normX * 100}%;top:${pin.normY * 100}%;color:${pin.accent}" data-world-pin="${pin.roomId}">
              <span class="world-pin-dot" style="background:${pin.accent}">★</span>
              <span class="world-pin-label">${pin.title}</span>
            </button>`
        ).join('') +
        WORLD_DISCOVERIES.map(
          (spot) => `
            <button class="world-spot-btn" style="left:${spot.normX * 100}%;top:${spot.normY * 100}%" data-world-spot="${spot.id}" title="${spot.title}">
              ✦
            </button>`
        ).join('');
    } else if (!expressActive) {
      hotspotsHtml = meta.hotspots
        .map((h) => {
          const isHinted = state.hintTargetId === h.id;
          const isDropReady = h.kind === 'MUDROOM_DROP' && !!state.mudroom.selected;
          const cls = ['hotspot-btn'];
          if (isHinted) cls.push('is-hinted');
          if (state.showHotspotLabels) cls.push('is-debug');
          if (isDropReady) cls.push('is-drop-ready');
          return `
            <button class="${cls.join(' ')}" style="left:${h.x * 100}%;top:${h.y * 100}%;width:${h.w * 100}%;height:${h.h * 100}%" data-hotspot="${h.id}" aria-label="${h.label}">
              ${isHinted || state.showHotspotLabels || h.kind === 'TRANSITION' || h.kind === 'ENTER_INTERIOR' ? '<span class="hotspot-sparkle-dot"></span>' : ''}
              ${state.showHotspotLabels || isHinted || isDropReady || h.kind === 'TRANSITION' || h.kind === 'ENTER_INTERIOR' ? `<span class="hotspot-chip">${h.label}</span>` : ''}
            </button>`;
        })
        .join('');

      if (state.roomId === 'MUDROOM' && !state.viewingExterior) {
        hotspotsHtml += MUDROOM_ITEMS.filter((item) => !state.mudroom.collected.includes(item.id))
          .map((item) => {
            const isHinted = state.hintTargetId === `mud_item_${item.id}`;
            return `
              <button class="hotspot-btn ${isHinted ? 'is-hinted' : ''}" style="left:${item.normX * 100}%;top:${item.normY * 100}%;width:${item.w * 100}%;height:${item.h * 100}%" data-hotspot="mud_item_${item.id}" aria-label="${item.name}">
                <img class="mudroom-item-sprite" src="${item.image}" alt="${item.name}" />
                ${state.showHotspotLabels || isHinted ? `<span class="hotspot-chip">${item.shortName}</span>` : ''}
              </button>`;
          })
          .join('');
      }
    }
    const hotspotsLayer = document.getElementById('hotspots-layer');
    if (hotspotsLayer) hotspotsLayer.innerHTML = hotspotsHtml;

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

    // 4. Top HUD
    const topHudSlot = document.getElementById('top-hud-slot');
    if (topHudSlot) {
      topHudSlot.innerHTML = `
        <div class="top-hud">
          <div class="hud-pill room-title-pill">
            <div class="room-title-main">${meta.title}</div>
            <div class="room-title-sub">${meta.subtitle}</div>
          </div>
          <div class="hud-actions">
            ${!isMap ? `<button class="hud-icon-btn is-gold" data-action="hint" title="Fluff Hint">✨ Hint</button>` : ''}
            <button class="hud-icon-btn" data-action="rooms" title="All Rooms">🚪</button>
            <button class="hud-icon-btn ${isMap ? 'is-active' : ''}" data-action="map" title="Valley Map">🗺️</button>
            <button class="hud-icon-btn" data-action="journal" title="Journal">📖</button>
            <button class="hud-icon-btn" data-action="fit-toggle" title="Toggle Fill / Fit">${cam.fitMode === 'fill' ? '⤢' : '⊡'}</button>
            <button class="hud-icon-btn" data-action="mute" title="Toggle Sound">${isAudioMuted() ? '🔇' : '🔊'}</button>
          </div>
        </div>
      `;
    }

    // 5. Sub-navigation strip
    let subNavHtml = '';
    if (!isMap && !expressActive) {
      const chips = [];
      if (room.exterior && !state.viewingExterior) {
        chips.push(`<button class="sub-chip" data-action="step-outside">🚪 Storefront</button>`);
      }
      if (state.roomId === 'SMART_HOUSE') {
        Object.entries(room.subViews).forEach(([key, sv]) => {
          chips.push(
            `<button class="sub-chip ${state.smartHouseView === key ? 'active' : ''}" data-smart-view="${key}">${sv.label}</button>`
          );
        });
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
      if (chips.length) {
        subNavHtml = `<div class="sub-nav-strip">${chips.join('')}</div>`;
      }
    }
    const subNavSlot = document.getElementById('sub-nav-slot');
    if (subNavSlot) subNavSlot.innerHTML = subNavHtml;

    // 6. Express ticket HUD
    const expressTicketSlot = document.getElementById('express-ticket-slot');
    if (expressTicketSlot) {
      expressTicketSlot.innerHTML = expressActive ? renderExpressTicketHtml(state.express, state.quarkEnergy) : '';
    }

    // 7. Bottom dock (Dialogue Ribbon OR Express Tray OR Inventory/Mudroom Tray)
    let bottomDockHtml = '';
    if (expressActive) {
      bottomDockHtml = `
        <div class="story-ticker" style="pointer-events:auto;width:min(calc(100% - 8px), 440px)">
          <div class="story-ticker-text">${state.express.feedback}</div>
        </div>
        ${renderExpressTrayHtml(state.express)}
      `;
    } else if (state.dialogue) {
      const d = state.dialogue;
      bottomDockHtml = `
        <div class="dialogue-ribbon" data-action="dismiss-dialogue">
          <div class="dialogue-speaker-pill">${d.speaker}</div>
          <button class="dialogue-close-btn" data-action="dismiss-dialogue">Close ✕</button>
          <div class="dialogue-body">${d.text.replace(/\n/g, '<br>')}</div>
          ${
            d.actionLabel
              ? `<div class="dialogue-actions">
                   <button class="dialogue-action-btn" data-dialogue-action="run">${d.actionLabel}</button>
                 </div>`
              : ''
          }
        </div>
      `;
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
        roomSolved && room.nextRoomId
          ? `<button class="tray-cta-btn gold" data-action="next-room">${room.exitLabel} ▸</button>`
          : !room.puzzleType && room.nextRoomId && !state.viewingExterior
          ? `<button class="tray-cta-btn" data-action="next-room">${room.exitLabel} ▸</button>`
          : '';

      bottomDockHtml = `
        <div class="hud-bottom-bar">
          <div class="story-ticker">
            <div class="story-ticker-text">${state.storyTicker}</div>
            <button class="hud-icon-btn" style="min-height:32px;min-width:32px;padding:0 8px;font-size:11px" data-action="toggle-labels" title="Show/Hide Hotspots">
              ${state.showHotspotLabels ? '👁 On' : '👁'}
            </button>
          </div>
          <div class="inventory-tray">
            ${traySlots}
            ${nextBtn}
          </div>
        </div>
      `;
    } else {
      bottomDockHtml = `
        <div class="hud-bottom-bar">
          <div class="story-ticker">
            <div class="story-ticker-text">🗺️ Faraday Falls Valley — Click or tap any glowing pin to visit • Drag to pan • Scroll or pinch to zoom!</div>
            <button class="tray-cta-btn gold" style="min-height:34px;padding:4px 10px;font-size:11px" data-action="resume-room">Back to Room</button>
          </div>
        </div>
      `;
    }
    const bottomDockSlot = document.getElementById('bottom-dock-slot');
    if (bottomDockSlot) bottomDockSlot.innerHTML = bottomDockHtml;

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
      } else if (state.modal.type === 'JOURNAL') {
        inner = `
          <div class="modal-header">
            <div>
              <h2 class="modal-title">📖 Faraday Falls Journal</h2>
              <p class="modal-subtitle">Quark Energy: ${state.quarkEnergy}% • Puzzles Solved: ${state.solvedPuzzles.length}/6 • Fluff: ${state.fluffRescued ? 'Cozy in Pocket 💙' : 'Not Yet Met'}</p>
            </div>
            <button class="modal-close" data-action="close-modal">✕</button>
          </div>
          ${
            state.journal.length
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
        `;
      }
      modalHtml = `<div class="modal-backdrop" data-backdrop="true"><div class="modal-sheet">${inner}</div></div>`;
    }
    const modalSlot = document.getElementById('modal-slot');
    if (modalSlot) modalSlot.innerHTML = modalHtml;

    renderToastSlot();
    applyCameraTransform();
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
    tapExpressCar(state.express, carId, pose, state, (fxType, nx, ny) => {
      if (fxType === 'fly') anim.flyingDish = { startX: nx, startY: ny, startTs: performance.now() };
      else anim.steamPuff = { x: nx, y: ny, startTs: performance.now() };
    });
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
      window.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
          if (state.modal) {
            state.modal = null;
            render();
          } else if (state.dialogue) {
            state.dialogue = null;
            render();
          }
        }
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
          if (cam.scale <= 1.01) {
            cam.scale = 1;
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
      (target.dataset.hotspot ||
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
        soundFx.playChime();
        goToRoom(entry.roomId, { showExterior: false });
        if (entry.isMiniGame) {
          openWhistleStopMiniGame();
        } else if (modalPuzzles.has(entry.id)) {
          state.modal = { type: 'PUZZLE', payload: entry.id };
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
        state = createFreshState();
        state.express.highScore = best;
        goToRoom('EXTERIOR');
      } else if (target.dataset.title === 'continue') {
        titleModal = null;
        goToRoom(state.roomId, { showExterior: state.viewingExterior });
      } else if (target.dataset.title === 'world') {
        titleModal = null;
        openWorldMap();
      } else if (target.dataset.title === 'express') {
        titleModal = null;
        goToRoom('GRAVY_TRAIN', { showExterior: false });
        openWhistleStopMiniGame();
      } else if (target.dataset.title === 'book-reader') {
        titleModal = { type: 'BOOK_READER', chapterIndex: 0 };
        render();
      } else if (target.dataset.title === 'puzzle-hub') {
        titleModal = { type: 'PUZZLE_HUB' };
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
      goToRoom(roomId, { showExterior: false });
      return;
    }

    if (target.dataset.worldPin) {
      const roomId = target.dataset.worldPin;
      goToRoom(roomId, { showExterior: !!ROOMS[roomId]?.exterior });
      return;
    }
    if (target.dataset.worldSpot) {
      const spot = WORLD_DISCOVERIES.find((s) => s.id === target.dataset.worldSpot);
      if (spot) {
        soundFx.playChime();
        addJournal('Faraday Falls Valley', `${spot.badge}: ${spot.title}`, spot.description);
        showDialogue(`${spot.title} (${spot.badge})`, spot.description);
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

    if (target.dataset.hotspot) {
      handleHotspotClick(target.dataset.hotspot);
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
    if (target.dataset.mercProp) {
      handleMercantilePropClick(target.dataset.mercProp);
      return;
    }
    if (target.dataset.aisle) {
      selectGroceryAisle(target.dataset.aisle);
      return;
    }

    if (target.dataset.invItem) {
      const id = target.dataset.invItem;
      const item = ITEMS[id];
      if (item.clueText) {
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
      state.dialogue = null;
      if (actionType === 'GOTO') goToRoom(actionPayload);
      else if (actionType === 'FINALE') {
        state.screen = 'FINALE';
        soundFx.playVictory();
        render();
      } else if (actionType === 'CLUE') {
        state.modal = { type: 'CLUE', payload: ITEMS[actionPayload] };
        render();
      } else if (actionType === 'USE_ITEM') {
        const h = getActiveSceneMeta().hotspots.find((x) => x.id === actionPayload.hotspotId);
        if (h) placeItemOnHotspot(h, actionPayload.itemId);
      }
      return;
    }

    if (target.dataset.backdrop) {
      if (e.target === target) {
        state.modal = null;
        render();
      }
      return;
    }

    const action = target.dataset.action;
    if (!action) return;

    if (action === 'dismiss-dialogue') {
      state.dialogue = null;
      render();
    } else if (action === 'close-modal') {
      state.modal = null;
      render();
    } else if (action === 'hint') {
      triggerFluffHint();
    } else if (action === 'rooms') {
      state.modal = { type: 'ROOMS' };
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
    if (e.key === 'Escape') {
      if (state.screen === 'TITLE' && titleModal) {
        titleModal = null;
        render();
      } else if (state.modal) {
        state.modal = null;
        render();
      } else if (state.dialogue) {
        state.dialogue = null;
        render();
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
