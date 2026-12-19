(function (global) {
  const FW = (global.FaradayWeb = global.FaradayWeb || {});

  const HOUSE_MINI_GAMES = {
    PANTRY_DASH: {
      id: 'PANTRY_DASH',
      title: 'Rotating Pantry Ingredient Dash',
      location: 'Sterling Kitchen & Pantry',
      shortCta: 'Play Pantry Dash',
      icon: '🍯',
      roomId: 'SMART_HOUSE',
      smartHouseView: 'KITCHEN_PANTRY',
    },
    SLEDDING_RUN: {
      id: 'SLEDDING_RUN',
      title: 'Sledding Hill Downhill Run',
      location: 'Sterling Sledding Hill',
      shortCta: 'Ride the Sledding Hill',
      icon: '🛷',
      roomId: 'SLEDDING_HILL',
    },
    BUBBLE_POP: {
      id: 'BUBBLE_POP',
      title: 'Rainbow Bubble Pop',
      location: "Kids' Wing • Ocean Bathroom",
      shortCta: 'Play Rainbow Bubble Pop',
      icon: '🫧',
      roomId: 'KIDS_WING',
      kidsWingView: 'OCEAN_BATHROOM',
    },
    CONSTELLATION_CONNECT: {
      id: 'CONSTELLATION_CONNECT',
      title: 'Starry Nest Constellation Connect',
      location: "Kids' Wing • Starry Nest",
      shortCta: 'Trace Constellations',
      icon: '✨',
      roomId: 'KIDS_WING',
      kidsWingView: 'STARRY_NEST',
    },
    APOTHECARY_BREW: {
      id: 'APOTHECARY_BREW',
      title: 'Apothecary Remedy Brewing',
      location: "Tom's Faraday Falls Apothecary",
      shortCta: 'Brew Remedies',
      icon: '🧪',
      roomId: 'APOTHECARY',
      isTownGame: true,
    },
    QUANTUM_BAKERY: {
      id: 'QUANTUM_BAKERY',
      title: 'Rising Spoon Quantum Bakery',
      location: "Tilly's Rising Spoon Bakery",
      shortCta: 'Serve Quantum Menu',
      icon: '🥐',
      roomId: 'RISING_SPOON',
      isTownGame: true,
    },
    MOON_LAB_CONTRAPTIONS: {
      id: 'MOON_LAB_CONTRAPTIONS',
      title: 'Moon Lab Contraptions',
      location: 'Faraday Academy • Moon Lab',
      shortCta: 'Enter Moon Lab',
      icon: '🔭',
      roomId: 'FARADAY_ACADEMY',
      isTownGame: true,
    },
  };

  const PANTRY_BAYS = [
    {
      id: 0,
      shortTab: 'Bay 1',
      title: 'Cocoa, Spices & Winter Treats',
      subtitle: 'Bay 1 of 3 • Brass Carousel Rack A',
      accent: '#FFB74D',
      imageFile: 'img_pantry_bay_cocoa_spices.jpg',
      items: [
        {
          name: 'Cocoa Powder',
          clue: 'Burgundy & brass cocoa tin with dark chocolate chunks on the upper-left shelf',
          cx: 0.24, cy: 0.26, w: 0.20, h: 0.20,
        },
        {
          name: 'Marshmallows',
          clue: 'Clear glass jar packed with fluffy white marshmallows on the upper-right shelf',
          cx: 0.79, cy: 0.25, w: 0.14, h: 0.19,
        },
        {
          name: 'Cinnamon Stick',
          clue: 'Twine-tied bundle of cinnamon sticks in a small dish on the middle shelf',
          cx: 0.50, cy: 0.50, w: 0.16, h: 0.14,
        },
        {
          name: 'Peppermint Tea',
          clue: 'Green-tinted apothecary jar with mint leaves on the lower-left shelf',
          cx: 0.22, cy: 0.73, w: 0.14, h: 0.22,
        },
        {
          name: 'Ginger Snaps',
          clue: 'Holly cookie jar & star-shaped gingerbread cookies on the lower-right shelf',
          cx: 0.84, cy: 0.76, w: 0.17, h: 0.24,
        },
      ],
    },
    {
      id: 1,
      shortTab: 'Bay 2',
      title: 'Honey, Syrups & Coffee Vault',
      subtitle: 'Bay 2 of 3 • Brass Carousel Rack B',
      accent: '#FFD54F',
      imageFile: 'img_pantry_bay_honey_coffee.jpg',
      items: [
        {
          name: 'Crystallized Honey',
          clue: 'Glowing golden beehive honey pot with a wooden dipper on the upper-left shelf',
          cx: 0.31, cy: 0.35, w: 0.15, h: 0.18,
        },
        {
          name: 'Coffee Beans',
          clue: 'Burlap pouch & copper canister spilling roasted coffee beans on the upper-right shelf',
          cx: 0.785, cy: 0.345, w: 0.22, h: 0.19,
        },
        {
          name: 'Maple Syrup',
          clue: 'Amber glass jug with a golden maple leaf tag on the middle-left shelf',
          cx: 0.295, cy: 0.635, w: 0.14, h: 0.25,
        },
        {
          name: 'Mountain Cream',
          clue: 'White-and-blue floral alpine ceramic pitcher on the lower-center shelf',
          cx: 0.55, cy: 0.77, w: 0.14, h: 0.17,
        },
        {
          name: 'Vanilla Bean',
          clue: 'Tall glass vial holding dark vanilla bean pods & star anise on the lower-right shelf',
          cx: 0.82, cy: 0.69, w: 0.13, h: 0.31,
        },
      ],
    },
    {
      id: 2,
      shortTab: 'Bay 3',
      title: 'Alpine Baking & Chilled Fruit',
      subtitle: 'Bay 3 of 3 • Brass Carousel Rack C',
      accent: '#81D4FA',
      imageFile: 'img_pantry_bay_alpine_baking.jpg',
      items: [
        {
          name: 'Wild Blueberries',
          clue: 'Woven wicker basket brimming with deep indigo blueberries on the upper-left shelf',
          cx: 0.24, cy: 0.31, w: 0.22, h: 0.30,
        },
        {
          name: 'Rolled Oats',
          clue: 'Tall glass canister packed with golden rolled oats on the upper-right shelf',
          cx: 0.785, cy: 0.335, w: 0.15, h: 0.26,
        },
        {
          name: 'Pancake Flour',
          clue: 'Open canvas flour sack with a wooden scoop on the middle-center shelf',
          cx: 0.495, cy: 0.58, w: 0.19, h: 0.24,
        },
        {
          name: 'Sweet Butter',
          clue: 'Blue-and-white alpine ceramic butter dish on the lower-left shelf',
          cx: 0.24, cy: 0.76, w: 0.22, h: 0.21,
        },
        {
          name: 'Brown Sugar',
          clue: 'Dark glazed earthenware jar of brown sugar with a wooden spoon on the lower-right shelf',
          cx: 0.79, cy: 0.74, w: 0.17, h: 0.28,
        },
      ],
    },
  ];

  const STERLING_RECIPES = [
    {
      title: 'Snow-Day Cinnamon Cocoa',
      storyNote: "Scan the warm pantry shelves for Zoey & Ayla's after-sledding cocoa!",
      ingredients: ['Cocoa Powder', 'Cinnamon Stick', 'Marshmallows'],
    },
    {
      title: "Finn's Fractional Coffee",
      storyNote: "Rotate the wooden carousel to track down Finn's scientific morning brew.",
      ingredients: ['Coffee Beans', 'Crystallized Honey', 'Mountain Cream'],
    },
    {
      title: 'Starlight Blueberry Pancakes',
      storyNote: 'Search across the baking & syrup bays before the dining table gets hungry!',
      ingredients: ['Pancake Flour', 'Wild Blueberries', 'Maple Syrup'],
    },
    {
      title: 'Fireside Vanilla Tea & Cookies',
      storyNote: 'Spot these three cozy nightcap treats hidden across the rotating bays.',
      ingredients: ['Peppermint Tea', 'Vanilla Bean', 'Ginger Snaps'],
    },
  ];

  const PANTRY_DISTRACTOR_NOTES = [
    'Just pickled mountain pears on the cedar shelf—keep scanning!',
    'A jar of alpine dried orange slices—not on this recipe card!',
    'Ooh, spiced apple butter! Tasty, though not what we need right now.',
    'Brass measuring cups and cedar preserves—keep looking closely!',
    'The Benevolent Overlord hums warmly as you peek behind the jars.',
  ];

  function resolvePantryImg(filename) {
    if (FW.data && typeof FW.data.imgPath === 'function') {
      return FW.data.imgPath(filename);
    }
    const base = global.FARADAY_IMG_BASE || './public/assets/aistudio';
    return `${base}/${filename}`;
  }

  function findBayForIngredient(name) {
    return PANTRY_BAYS.find((bay) => bay.items.some((it) => it.name === name)) || null;
  }

  const STARRY_CONSTELLATIONS = [
    {
      name: "Cassiopeia's Crown",
      aylaNote: "Ayla claps: 'A shiny golden W crown right above my pillow!'",
      stars: [
        [0.16, 0.36],
        [0.32, 0.62],
        [0.50, 0.44],
        [0.68, 0.66],
        [0.84, 0.34],
      ],
    },
    {
      name: "Orion's Winter Belt",
      aylaNote: "Ayla points straight up: 'Three sparkly buttons in a row—tars!'",
      stars: [
        [0.24, 0.22],
        [0.74, 0.26],
        [0.58, 0.50],
        [0.49, 0.52],
        [0.40, 0.54],
        [0.28, 0.80],
        [0.72, 0.78],
      ],
    },
    {
      name: 'Little Dipper & North Star',
      aylaNote: 'Follow the starry ladle straight to Polaris shining over Faraday Falls!',
      stars: [
        [0.18, 0.26],
        [0.34, 0.34],
        [0.48, 0.46],
        [0.60, 0.58],
        [0.80, 0.56],
        [0.76, 0.76],
        [0.56, 0.74],
      ],
    },
    {
      name: 'Northern Crown',
      aylaNote: 'A glowing arc of alpine starlight twinkling across the domed ceiling!',
      stars: [
        [0.16, 0.42],
        [0.29, 0.64],
        [0.50, 0.74],
        [0.71, 0.64],
        [0.84, 0.42],
      ],
    },
    {
      name: "Fluff's Star",
      aylaNote: 'Fluff purrs softly—this secret cozy constellation looks just like a glowing puffball!',
      stars: [
        [0.50, 0.18],
        [0.76, 0.36],
        [0.72, 0.70],
        [0.50, 0.82],
        [0.28, 0.70],
        [0.24, 0.36],
      ],
      closedLoop: true,
    },
  ];

  const BUBBLE_HUES = [
    { id: 'CORAL', color: '#FF708D', label: 'Coral' },
    { id: 'AQUA', color: '#4DD0E1', label: 'Aqua' },
    { id: 'EMERALD', color: '#69F0AE', label: 'Seafoam' },
    { id: 'GOLD', color: '#FFD54F', label: 'Sunbeam' },
  ];
  const PEARL_HUE = { id: 'PEARL', color: '#E1BEE7', label: 'Rainbow Pearl' };

  let activeCleanup = null;

  function unmountHouseMiniGame() {
    if (typeof activeCleanup === 'function') {
      try {
        activeCleanup();
      } catch (_) {
        // ignore
      }
      activeCleanup = null;
    }
  }

  function resizeCanvasToDpr(canvas) {
    const rect = canvas.getBoundingClientRect();
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const w = Math.max(240, Math.round(rect.width || 480));
    const h = Math.max(220, Math.round(rect.height || 300));
    if (canvas.width !== Math.round(w * dpr) || canvas.height !== Math.round(h * dpr)) {
      canvas.width = Math.round(w * dpr);
      canvas.height = Math.round(h * dpr);
    }
    const ctx = canvas.getContext('2d');
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    return { ctx, w, h };
  }

  function renderSummaryHtml(headline, detail, score, bestScore) {
    const isBest = score > 0 && score >= bestScore;
    return `
      <div class="house-summary-card">
        <div class="house-summary-trophy">🏆</div>
        <h3 class="house-summary-title">${headline}</h3>
        <p class="house-summary-detail">${detail}</p>
        <div class="house-summary-scores">
          <div class="house-score-pill is-gold"><span>FINAL SCORE</span><strong>${score}</strong></div>
          <div class="house-score-pill is-green"><span>PERSONAL BEST</span><strong>${Math.max(bestScore, score)}</strong></div>
        </div>
        ${isBest ? `<div class="house-summary-best-banner">★ Personal Best Recorded!</div>` : ''}
        <div class="house-summary-actions">
          <button type="button" class="btn-secondary" data-hg="exit">Return to Room</button>
          <button type="button" class="btn-primary" data-hg="replay">↻ Play Again</button>
        </div>
      </div>
    `;
  }

  function mountHouseMiniGame(containerEl, gameType, initialBest, callbacks) {
    unmountHouseMiniGame();
    const meta = HOUSE_MINI_GAMES[gameType];
    if (!containerEl || !meta) return;

    const sound = callbacks?.soundFx;
    let liveScore = 0;
    let sessionBest = Math.max(0, initialBest || 0);
    let scoreCommitted = false;

    containerEl.innerHTML = `
      <div class="house-game-header">
        <div class="house-game-title-wrap">
          <h2 class="modal-title">${meta.icon} ${meta.title}</h2>
          <p class="modal-subtitle">${meta.location} • Cozy &amp; Untimed</p>
        </div>
        <div class="house-game-header-right">
          <div class="house-score-pill is-gold"><span>SCORE</span><strong id="hg-live-score">0</strong></div>
          <div class="house-score-pill is-green"><span>BEST</span><strong id="hg-best-score">${sessionBest}</strong></div>
          <button type="button" class="modal-close" data-hg="close" aria-label="Close ${meta.title}">✕</button>
        </div>
      </div>
      <div id="hg-body" class="house-game-body"></div>
    `;

    const scoreEl = containerEl.querySelector('#hg-live-score');
    const bestEl = containerEl.querySelector('#hg-best-score');
    const bodyEl = containerEl.querySelector('#hg-body');

    function updateScore(newScore, commit) {
      liveScore = newScore;
      if (newScore > sessionBest) sessionBest = newScore;
      if (scoreEl) scoreEl.textContent = String(liveScore);
      if (bestEl) bestEl.textContent = String(sessionBest);
      if (commit && newScore > 0) {
        scoreCommitted = true;
        callbacks?.onRecordScore?.(gameType, newScore);
      }
    }

    function handleClose() {
      if (liveScore > 0 && !scoreCommitted) {
        callbacks?.onRecordScore?.(gameType, liveScore);
      }
      unmountHouseMiniGame();
      callbacks?.onClose?.();
    }

    const closeBtn = containerEl.querySelector('[data-hg="close"]');
    if (closeBtn) closeBtn.addEventListener('click', handleClose);

    const teardownFns = [];
    activeCleanup = () => {
      teardownFns.forEach((fn) => {
        try {
          fn();
        } catch (_) {}
      });
    };

    // ---------------------------------------------------------
    // 1. PANTRY HIDDEN-OBJECT SEARCH (3 Illustrated Rotating Bays)
    // ---------------------------------------------------------
    if (gameType === 'PANTRY_DASH') {
      let recipeIdx = 0;
      let bayIdx = 0;
      let spinDir = 1;
      let score = 0;
      let streak = 0;
      let spins = 0;
      let distractorCount = 0;
      let collected = [];
      let finished = false;
      let hintTarget = null;
      let lastBurst = null; // { nx, ny, isHit, label }
      let burstTimer = null;
      let statusNote = 'Search the wooden shelves and tap each ingredient directly inside the pantry!';

      function clearBurstLater() {
        if (burstTimer) clearTimeout(burstTimer);
        burstTimer = setTimeout(() => {
          lastBurst = null;
          const burstEl = bodyEl.querySelector('.pantry-tap-burst');
          if (burstEl) burstEl.remove();
        }, 950);
      }

      function resetPantry() {
        recipeIdx = 0;
        bayIdx = 0;
        spinDir = 1;
        score = 0;
        streak = 0;
        spins = 0;
        distractorCount = 0;
        collected = [];
        finished = false;
        hintTarget = null;
        lastBurst = null;
        scoreCommitted = false;
        statusNote = 'Search the wooden shelves and tap each ingredient directly inside the pantry!';
        updateScore(0, false);
        renderPantry();
      }

      function spin(delta) {
        if (finished) return;
        spinDir = delta >= 0 ? 1 : -1;
        bayIdx = (bayIdx + delta + PANTRY_BAYS.length) % PANTRY_BAYS.length;
        spins += 1;
        lastBurst = null;
        sound?.playChime?.();
        renderPantry(true);
      }

      function selectBay(targetIdx) {
        if (finished || targetIdx === bayIdx) return;
        spinDir = targetIdx > bayIdx ? 1 : -1;
        bayIdx = Math.max(0, Math.min(PANTRY_BAYS.length - 1, targetIdx));
        spins += 1;
        lastBurst = null;
        sound?.playChime?.();
        renderPantry(true);
      }

      function triggerFluffHint() {
        if (finished) return;
        const recipe = STERLING_RECIPES[recipeIdx];
        const nextMissing = recipe.ingredients.find((ing) => !collected.includes(ing));
        if (!nextMissing) return;
        const bay = findBayForIngredient(nextMissing);
        if (!bay) return;
        const item = bay.items.find((it) => it.name === nextMissing);
        hintTarget = nextMissing;
        statusNote =
          bay.id === bayIdx
            ? `Fluff's Hint: Look for ${nextMissing} — ${item.clue}!`
            : `Fluff's Hint: Spin to ${bay.shortTab} (${bay.title}) to spot ${nextMissing}!`;
        sound?.playChime?.();
        renderPantry();
      }

      function handleShelfTap(nx, ny) {
        if (finished) return;
        const bay = PANTRY_BAYS[bayIdx];
        const pad = 0.028;
        let hitItem = null;
        let bestDist = Infinity;
        bay.items.forEach((it) => {
          if (Math.abs(nx - it.cx) <= it.w * 0.5 + pad && Math.abs(ny - it.cy) <= it.h * 0.5 + pad) {
            const dx = nx - it.cx;
            const dy = ny - it.cy;
            const d = dx * dx + dy * dy;
            if (d < bestDist) {
              bestDist = d;
              hitItem = it;
            }
          }
        });

        if (!hitItem) {
          statusNote = PANTRY_DISTRACTOR_NOTES[distractorCount % PANTRY_DISTRACTOR_NOTES.length];
          distractorCount += 1;
          lastBurst = { nx, ny, isHit: false, label: '' };
          renderPantry();
          clearBurstLater();
          return;
        }

        const recipe = STERLING_RECIPES[recipeIdx];
        const name = hitItem.name;
        if (collected.includes(name)) {
          lastBurst = { nx: hitItem.cx, ny: hitItem.cy, isHit: true, label: '✓' };
          statusNote = `You already found ${name} for ${recipe.title}!`;
        } else if (recipe.ingredients.includes(name)) {
          collected.push(name);
          if (hintTarget === name) hintTarget = null;
          streak += 1;
          const gained = 50 + (streak - 1) * 15;
          score += gained;
          lastBurst = { nx: hitItem.cx, ny: hitItem.cy, isHit: true, label: `+${gained}` };
          if (collected.length >= recipe.ingredients.length) {
            const effBonus = Math.max(25, 80 - spins * 8);
            score += effBonus;
            sound?.playVictory?.();
            if (recipeIdx + 1 < STERLING_RECIPES.length) {
              statusNote = `Plated ${recipe.title}! +${effBonus} cozy bonus — next recipe ready!`;
              recipeIdx += 1;
              collected = [];
              spins = 0;
              hintTarget = null;
              updateScore(score, false);
            } else {
              finished = true;
              updateScore(score, true);
            }
          } else {
            sound?.playChime?.();
            statusNote = `Found ${name} on the shelf! (+${gained} pts)`;
            updateScore(score, false);
          }
        } else {
          streak = 0;
          lastBurst = { nx: hitItem.cx, ny: hitItem.cy, isHit: false, label: '' };
          statusNote = `You spotted ${name}! Keep it in mind for another recipe — check your list above.`;
        }
        renderPantry();
        if (!finished) clearBurstLater();
      }

      function renderPantry(animateSpin = false) {
        if (finished) {
          bodyEl.innerHTML = renderSummaryHtml(
            'Every Pantry Treasure Found!',
            `All ${STERLING_RECIPES.length} Sterling family recipes gathered straight from the rotating shelves—even The Benevolent Overlord is humming in approval.`,
            score,
            sessionBest
          );
          bodyEl.querySelector('[data-hg="replay"]')?.addEventListener('click', resetPantry);
          bodyEl.querySelector('[data-hg="exit"]')?.addEventListener('click', handleClose);
          return;
        }
        const recipe = STERLING_RECIPES[recipeIdx];
        const bay = PANTRY_BAYS[bayIdx];
        const hintedBay = hintTarget ? findBayForIngredient(hintTarget) : null;
        const imgUrl = resolvePantryImg(bay.imageFile);
        const fallbackBase = global.FARADAY_IMG_FALLBACK_BASE || './app/src/main/res/drawable-nodpi';
        const fallbackUrl = `${fallbackBase}/${bay.imageFile}`;

        const overlayMarkersHtml = bay.items
          .map((it) => {
            const isFound = collected.includes(it.name);
            const isHinted = hintTarget === it.name && !isFound;
            if (!isFound && !isHinted) return '';
            const left = (it.cx * 100).toFixed(2);
            const top = (it.cy * 100).toFixed(2);
            const cls = isFound ? 'pantry-marker is-found' : 'pantry-marker is-hint';
            return `<div class="${cls}" style="left:${left}%;top:${top}%">${isFound ? '✓' : '★'}</div>`;
          })
          .join('');

        const burstHtml = lastBurst
          ? `<div class="pantry-tap-burst ${lastBurst.isHit ? 'is-hit' : 'is-miss'}" style="left:${(
              lastBurst.nx * 100
            ).toFixed(2)}%;top:${(lastBurst.ny * 100).toFixed(2)}%">${
              lastBurst.label ? `<span>${lastBurst.label}</span>` : ''
            }</div>`
          : '';

        const spinClass = animateSpin ? (spinDir >= 0 ? ' is-spin-right' : ' is-spin-left') : '';

        bodyEl.innerHTML = `
          <div class="pantry-recipe-card">
            <div class="pantry-recipe-top">
              <div>
                <div class="pantry-recipe-step">Recipe ${recipeIdx + 1} of ${STERLING_RECIPES.length}</div>
                <h3 class="pantry-recipe-title">${recipe.title}</h3>
              </div>
              <div class="pantry-recipe-actions">
                ${streak > 1 ? `<span class="pantry-streak-pill">Streak ×${streak}</span>` : ''}
                <button type="button" class="pantry-hint-btn" data-pantry-hint="true" aria-label="Fluff Pantry Hint">🔍 Hint</button>
              </div>
            </div>
            <p class="pantry-recipe-note">${recipe.storyNote}</p>
            <div class="pantry-ing-row">
              ${recipe.ingredients
                .map((ing) => {
                  const got = collected.includes(ing);
                  const hinted = hintTarget === ing && !got;
                  return `<span class="pantry-ing-chip ${got ? 'is-done' : ''} ${hinted ? 'is-hinted' : ''}">${
                    got ? '✓ ' : ''
                  }${ing}</span>`;
                })
                .join('')}
            </div>
          </div>

          <div class="pantry-carousel-box" style="border-color:${bay.accent}AA">
            <div class="pantry-scene-stage${spinClass}" id="pantry-search-stage" role="img" aria-label="Inside Sterling Rotating Pantry: ${bay.title}">
              <img class="pantry-scene-img" src="${imgUrl}" onerror="this.onerror=null;this.src='${fallbackUrl}'" alt="Sterling Rotating Pantry — ${bay.title}" draggable="false" />
              <div class="pantry-scene-overlay">
                ${overlayMarkersHtml}
                ${burstHtml}
              </div>
            </div>
            <div class="pantry-carousel-nav">
              <button type="button" class="pantry-spin-btn" data-spin="-1" aria-label="Spin Pantry Left">◀</button>
              <div class="pantry-shelf-title">
                <strong style="color:${bay.accent}">${bay.title}</strong>
                <div class="pantry-bay-tabs">
                  ${PANTRY_BAYS.map((b) => {
                    const active = b.id === bayIdx;
                    const isHintBay = hintedBay && hintedBay.id === b.id && !active;
                    return `<button type="button" class="pantry-bay-tab ${active ? 'is-active' : ''} ${
                      isHintBay ? 'is-hint-bay' : ''
                    }" data-bay-idx="${b.id}">${isHintBay ? '★ ' : ''}${b.shortTab}</button>`;
                  }).join('')}
                </div>
              </div>
              <button type="button" class="pantry-spin-btn" data-spin="1" aria-label="Spin Pantry Right">▶</button>
            </div>
          </div>
          <p class="house-status-note">${statusNote}</p>
        `;

        bodyEl.querySelector('[data-pantry-hint]')?.addEventListener('click', triggerFluffHint);
        bodyEl.querySelectorAll('[data-spin]').forEach((btn) => {
          btn.addEventListener('click', () => spin(parseInt(btn.dataset.spin, 10)));
        });
        bodyEl.querySelectorAll('[data-bay-idx]').forEach((btn) => {
          btn.addEventListener('click', () => selectBay(parseInt(btn.dataset.bayIdx, 10)));
        });

        const stage = bodyEl.querySelector('#pantry-search-stage');
        if (stage) {
          let pointerDownX = null;
          let pointerDownY = null;
          let swiped = false;

          stage.addEventListener('pointerdown', (ev) => {
            pointerDownX = ev.clientX;
            pointerDownY = ev.clientY;
            swiped = false;
          });
          stage.addEventListener('pointerup', (ev) => {
            if (pointerDownX !== null) {
              const dx = ev.clientX - pointerDownX;
              const dy = ev.clientY - pointerDownY;
              pointerDownX = null;
              pointerDownY = null;
              if (Math.abs(dx) > 54 && Math.abs(dx) > Math.abs(dy) * 1.35) {
                swiped = true;
                spin(dx < 0 ? 1 : -1);
                return;
              }
            }
          });
          stage.addEventListener('click', (ev) => {
            if (swiped) {
              swiped = false;
              return;
            }
            const rect = stage.getBoundingClientRect();
            if (!rect.width || !rect.height) return;
            const nx = Math.max(0, Math.min(1, (ev.clientX - rect.left) / rect.width));
            const ny = Math.max(0, Math.min(1, (ev.clientY - rect.top) / rect.height));
            handleShelfTap(nx, ny);
          });
        }
      }

      const onKey = (e) => {
        if (e.key === 'ArrowLeft') {
          e.preventDefault();
          spin(-1);
        } else if (e.key === 'ArrowRight') {
          e.preventDefault();
          spin(1);
        }
      };
      window.addEventListener('keydown', onKey);
      teardownFns.push(() => {
        window.removeEventListener('keydown', onKey);
        if (burstTimer) clearTimeout(burstTimer);
      });
      renderPantry();
      return;
    }

    // ---------------------------------------------------------
    // 2. SLEDDING HILL DOWNHILL RUN
    // ---------------------------------------------------------
    if (gameType === 'SLEDDING_RUN') {
      let sledLane = 1;
      let visualLaneX = 1;
      let progress = 0;
      let score = 0;
      let snowflakes = 0;
      let streak = 0;
      let bumpFlash = 0;
      let finished = false;
      let spawnAcc = 0;
      let entities = [];
      let statusNote = 'Glide left or right (tap, swipe, or arrow keys) to collect snowflakes & cocoa!';
      let rafId = 0;
      let lastTs = 0;

      function mountSledUi() {
        if (finished) {
          bodyEl.innerHTML = renderSummaryHtml(
            'Arrived at the Frozen Alpine Lake!',
            `Zoey & Ayla cheered the whole way down! You collected ${snowflakes} glowing snowflakes plus a +100 lakeside finish bonus.`,
            score,
            sessionBest
          );
          bodyEl.querySelector('[data-hg="replay"]')?.addEventListener('click', resetSled);
          bodyEl.querySelector('[data-hg="exit"]')?.addEventListener('click', handleClose);
          return;
        }
        bodyEl.innerHTML = `
          <div class="sled-progress-row">
            <span>Trail to Frozen Lake</span>
            <strong id="sled-pct">0%</strong>
          </div>
          <div class="sled-progress-track"><div id="sled-progress-fill" class="sled-progress-fill" style="width:0%"></div></div>
          <div class="house-canvas-wrap">
            <canvas id="hg-sled-canvas" class="house-game-canvas"></canvas>
          </div>
          <div class="house-steer-row">
            <button type="button" class="btn-secondary house-steer-btn" data-steer="-1">◀ Left</button>
            <button type="button" class="btn-secondary house-steer-btn" data-steer="1">Right ▶</button>
          </div>
          <div id="hg-sled-status" class="house-status-note">${statusNote}</div>
        `;
        const canvas = bodyEl.querySelector('#hg-sled-canvas');
        const statusEl = bodyEl.querySelector('#hg-sled-status');
        const pctEl = bodyEl.querySelector('#sled-pct');
        const fillEl = bodyEl.querySelector('#sled-progress-fill');

        bodyEl.querySelectorAll('[data-steer]').forEach((btn) => {
          btn.addEventListener('click', () => {
            const d = parseInt(btn.dataset.steer, 10);
            sledLane = Math.max(0, Math.min(2, sledLane + d));
          });
        });

        let swipeStartX = null;
        canvas.addEventListener('pointerdown', (e) => {
          swipeStartX = e.clientX;
        });
        canvas.addEventListener('pointerup', (e) => {
          const rect = canvas.getBoundingClientRect();
          if (swipeStartX !== null && Math.abs(e.clientX - swipeStartX) > 28) {
            sledLane = Math.max(0, Math.min(2, sledLane + (e.clientX > swipeStartX ? 1 : -1)));
          } else {
            const xRatio = (e.clientX - rect.left) / Math.max(1, rect.width);
            sledLane = xRatio < 0.333 ? 0 : xRatio < 0.666 ? 1 : 2;
          }
          swipeStartX = null;
        });

        function step(ts) {
          if (finished) return;
          if (!lastTs) lastTs = ts;
          const dt = Math.min(0.05, Math.max(0.008, (ts - lastTs) / 1000));
          lastTs = ts;

          visualLaneX += (sledLane - visualLaneX) * Math.min(1, dt * 10);
          if (bumpFlash > 0) bumpFlash = Math.max(0, bumpFlash - dt * 2.4);

          progress = Math.min(1, progress + dt * 0.038);
          spawnAcc += dt;
          if (spawnAcc >= 0.72 && progress < 0.90) {
            spawnAcc = 0;
            const obsLane = Math.floor(Math.random() * 3);
            const rewLane = (obsLane + 1 + Math.floor(Math.random() * 2)) % 3;
            entities.push({
              lane: obsLane,
              y: -0.06,
              kind: Math.random() < 0.62 ? 'PINE' : 'SNOWMAN',
            });
            entities.push({
              lane: rewLane,
              y: -0.14,
              kind: Math.random() < 0.22 ? 'COCOA' : 'SNOWFLAKE',
            });
          }

          const sledY = 0.80;
          const nextEntities = [];
          for (let i = 0; i < entities.length; i++) {
            const e = entities[i];
            e.y += dt * 0.56;
            const hit = Math.abs(e.y - sledY) < 0.068 && Math.abs(e.lane - visualLaneX) < 0.42;
            if (hit) {
              if (e.kind === 'SNOWFLAKE') {
                streak += 1;
                snowflakes += 1;
                const pts = 25 + (Math.min(6, streak) - 1) * 5;
                score += pts;
                statusNote = `Sparkling snowflake caught! (+${pts} pts)`;
                sound?.playChime?.();
                updateScore(score, false);
              } else if (e.kind === 'COCOA') {
                streak += 1;
                score += 60;
                statusNote = 'Warm hot cocoa boost! (+60 pts)';
                sound?.playVictory?.();
                updateScore(score, false);
              } else {
                streak = 0;
                bumpFlash = 1;
                statusNote =
                  e.kind === 'SNOWMAN'
                    ? 'Poof! Bumped a friendly snowman—keep cruising downhill!'
                    : 'Whoosh! Brushed a snowy pine branch—no worries, glide on!';
              }
              if (statusEl) statusEl.textContent = statusNote;
            } else if (e.y <= 1.12) {
              nextEntities.push(e);
            }
          }
          entities = nextEntities;

          if (pctEl) pctEl.textContent = `${Math.round(progress * 100)}%`;
          if (fillEl) fillEl.style.width = `${Math.round(progress * 100)}%`;

          // Draw frame
          const { ctx, w, h } = resizeCanvasToDpr(canvas);
          const laneW = w / 3;
          const grad = ctx.createLinearGradient(0, 0, 0, h);
          grad.addColorStop(0, '#1A3152');
          grad.addColorStop(0.38, '#DCEBF8');
          grad.addColorStop(1, '#F3F8FD');
          ctx.fillStyle = grad;
          ctx.fillRect(0, 0, w, h);

          ctx.strokeStyle = 'rgba(143,182,217,0.48)';
          ctx.lineWidth = 2.5;
          for (let l = 1; l <= 2; l++) {
            ctx.beginPath();
            ctx.moveTo(l * laneW, 0);
            ctx.lineTo(l * laneW, h);
            ctx.stroke();
          }

          // Runner snow tracks
          const trackOff = ((progress * 18) % 1) * 44;
          ctx.strokeStyle = 'rgba(170,201,230,0.45)';
          ctx.lineWidth = 2;
          ctx.lineCap = 'round';
          for (let l = 0; l < 3; l++) {
            const cx = laneW * (l + 0.5);
            for (let ty = trackOff - 44; ty < h; ty += 44) {
              ctx.beginPath();
              ctx.moveTo(cx - 12, ty);
              ctx.lineTo(cx - 12, ty + 20);
              ctx.moveTo(cx + 12, ty);
              ctx.lineTo(cx + 12, ty + 20);
              ctx.stroke();
            }
          }

          // Entities
          entities.forEach((e) => {
            const cx = laneW * (e.lane + 0.5);
            const cy = e.y * h;
            if (e.kind === 'SNOWFLAKE') {
              const g = ctx.createRadialGradient(cx, cy, 2, cx, cy, 22);
              g.addColorStop(0, 'rgba(79,195,247,0.6)');
              g.addColorStop(1, 'rgba(79,195,247,0)');
              ctx.fillStyle = g;
              ctx.beginPath();
              ctx.arc(cx, cy, 22, 0, Math.PI * 2);
              ctx.fill();
              ctx.strokeStyle = '#0288D1';
              ctx.lineWidth = 3;
              ctx.beginPath();
              ctx.moveTo(cx - 11, cy);
              ctx.lineTo(cx + 11, cy);
              ctx.moveTo(cx, cy - 11);
              ctx.lineTo(cx, cy + 11);
              ctx.stroke();
              ctx.strokeStyle = '#E1F5FE';
              ctx.lineWidth = 2;
              ctx.beginPath();
              ctx.moveTo(cx - 8, cy - 8);
              ctx.lineTo(cx + 8, cy + 8);
              ctx.moveTo(cx + 8, cy - 8);
              ctx.lineTo(cx - 8, cy + 8);
              ctx.stroke();
            } else if (e.kind === 'COCOA') {
              const g = ctx.createRadialGradient(cx, cy, 2, cx, cy, 24);
              g.addColorStop(0, 'rgba(255,202,40,0.55)');
              g.addColorStop(1, 'rgba(255,202,40,0)');
              ctx.fillStyle = g;
              ctx.beginPath();
              ctx.arc(cx, cy, 24, 0, Math.PI * 2);
              ctx.fill();
              ctx.fillStyle = '#C62828';
              ctx.fillRect(cx - 11, cy - 9, 22, 20);
              ctx.fillStyle = '#FFF8E1';
              ctx.beginPath();
              ctx.arc(cx, cy - 8, 6, 0, Math.PI * 2);
              ctx.fill();
            } else if (e.kind === 'PINE') {
              ctx.fillStyle = '#5D4037';
              ctx.fillRect(cx - 4, cy + 7, 8, 11);
              ctx.fillStyle = '#1E5B45';
              ctx.beginPath();
              ctx.moveTo(cx, cy - 24);
              ctx.lineTo(cx + 20, cy + 10);
              ctx.lineTo(cx - 20, cy + 10);
              ctx.closePath();
              ctx.fill();
              ctx.fillStyle = 'rgba(255,255,255,0.92)';
              ctx.beginPath();
              ctx.moveTo(cx, cy - 24);
              ctx.lineTo(cx + 10, cy - 7);
              ctx.lineTo(cx - 10, cy - 7);
              ctx.closePath();
              ctx.fill();
            } else {
              ctx.fillStyle = '#FFFFFF';
              ctx.strokeStyle = '#90A4AE';
              ctx.lineWidth = 1.5;
              ctx.beginPath();
              ctx.arc(cx, cy + 7, 13, 0, Math.PI * 2);
              ctx.fill();
              ctx.stroke();
              ctx.beginPath();
              ctx.arc(cx, cy - 9, 9, 0, Math.PI * 2);
              ctx.fill();
              ctx.stroke();
              ctx.fillStyle = '#D32F2F';
              ctx.fillRect(cx - 9, cy - 2, 18, 4);
              ctx.fillStyle = '#1E88E5';
              ctx.beginPath();
              ctx.arc(cx, cy - 14, 8, Math.PI, 0);
              ctx.fill();
            }
          });

          // Sled
          const sledX = laneW * (visualLaneX + 0.5);
          const sy = h * sledY;
          const tilt = (sledLane - visualLaneX) * 6;
          ctx.strokeStyle = '#546E7A';
          ctx.lineWidth = 3.5;
          ctx.beginPath();
          ctx.moveTo(sledX - 16, sy - 20);
          ctx.lineTo(sledX - 16, sy + 22);
          ctx.moveTo(sledX + 16, sy - 20);
          ctx.lineTo(sledX + 16, sy + 22);
          ctx.stroke();

          ctx.fillStyle = bumpFlash > 0.2 ? '#FF8A65' : '#8D4E2A';
          ctx.strokeStyle = '#F2CE85';
          ctx.lineWidth = 2.2;
          ctx.beginPath();
          ctx.roundRect(sledX - 14 + tilt * 0.3, sy - 18, 28, 38, 8);
          ctx.fill();
          ctx.stroke();

          ctx.fillStyle = '#C62828';
          ctx.beginPath();
          ctx.arc(sledX, sy - 4, 7.5, 0, Math.PI * 2);
          ctx.fill();
          ctx.fillStyle = '#26A69A';
          ctx.beginPath();
          ctx.arc(sledX, sy + 9, 6, 0, Math.PI * 2);
          ctx.fill();

          if (progress >= 1) {
            score += 100;
            finished = true;
            sound?.playVictory?.();
            updateScore(score, true);
            mountSledUi();
            return;
          }
          rafId = requestAnimationFrame(step);
        }

        lastTs = 0;
        rafId = requestAnimationFrame(step);
      }

      function resetSled() {
        cancelAnimationFrame(rafId);
        sledLane = 1;
        visualLaneX = 1;
        progress = 0;
        score = 0;
        snowflakes = 0;
        streak = 0;
        bumpFlash = 0;
        finished = false;
        scoreCommitted = false;
        spawnAcc = 0;
        entities = [];
        statusNote = 'Glide left or right (tap, swipe, or arrow keys) to collect snowflakes & cocoa!';
        updateScore(0, false);
        mountSledUi();
      }

      const onKey = (e) => {
        if (finished) return;
        if (e.key === 'ArrowLeft' || e.key === 'a' || e.key === 'A') {
          e.preventDefault();
          sledLane = Math.max(0, sledLane - 1);
        } else if (e.key === 'ArrowRight' || e.key === 'd' || e.key === 'D') {
          e.preventDefault();
          sledLane = Math.min(2, sledLane + 1);
        }
      };
      window.addEventListener('keydown', onKey);
      teardownFns.push(() => {
        cancelAnimationFrame(rafId);
        window.removeEventListener('keydown', onKey);
      });
      mountSledUi();
      return;
    }

    // ---------------------------------------------------------
    // 3. OCEAN BATHROOM RAINBOW BUBBLE POP
    // ---------------------------------------------------------
    if (gameType === 'BUBBLE_POP') {
      let score = 0;
      let poppedCount = 0;
      let finished = false;
      let bubbles = [];
      let sparks = [];
      let nextId = 1;
      let timeAcc = 0;
      let spawnAcc = 0;
      let rafId = 0;
      let lastTs = 0;
      let statusTip = 'Tap bioluminescent bubbles! Nearby matching colors chain-pop for bonus resonance.';

      function makeBubble(startY) {
        const isPearl = Math.random() < 0.12;
        const hue = isPearl ? PEARL_HUE : BUBBLE_HUES[Math.floor(Math.random() * BUBBLE_HUES.length)];
        return {
          id: nextId++,
          x: 0.12 + Math.random() * 0.76,
          y: startY,
          r: isPearl ? 0.080 : 0.064 + Math.random() * 0.022,
          speed: 0.11 + Math.random() * 0.07,
          seed: Math.random() * 6.28,
          hue,
        };
      }

      function seedBubbles() {
        bubbles = [];
        sparks = [];
        for (let i = 0; i < 9; i++) {
          bubbles.push(makeBubble(0.24 + (i % 5) * 0.16));
        }
      }

      function mountBubbleUi() {
        if (finished) {
          bodyEl.innerHTML = renderSummaryHtml(
            'Ocean Bathroom Sparkling Calm!',
            `You popped ${poppedCount} bioluminescent bubbles—Ayla's glowing coral tub is peaceful and shimmering!`,
            score,
            sessionBest
          );
          bodyEl.querySelector('[data-hg="replay"]')?.addEventListener('click', resetBubble);
          bodyEl.querySelector('[data-hg="exit"]')?.addEventListener('click', handleClose);
          return;
        }
        bodyEl.innerHTML = `
          <div class="sled-progress-row">
            <span id="hg-bubble-goal">Bubbles Popped: ${poppedCount} (Cozy Goal: 25+)</span>
            <strong id="hg-bubble-badge" style="color:#81C784">${poppedCount >= 25 ? '✓ Goal Met!' : ''}</strong>
          </div>
          <div class="house-canvas-wrap" style="border-color:rgba(128,222,234,0.7)">
            <canvas id="hg-bubble-canvas" class="house-game-canvas"></canvas>
          </div>
          <div id="hg-bubble-status" class="house-status-note">${statusTip}</div>
          <div class="house-steer-row">
            <button type="button" class="btn-secondary house-steer-btn" data-bubble="reset">↻ Fresh Bath</button>
            <button type="button" class="btn-primary house-steer-btn" data-bubble="finish">✨ Save &amp; Finish</button>
          </div>
        `;
        const canvas = bodyEl.querySelector('#hg-bubble-canvas');
        const statusEl = bodyEl.querySelector('#hg-bubble-status');
        const goalEl = bodyEl.querySelector('#hg-bubble-goal');
        const badgeEl = bodyEl.querySelector('#hg-bubble-badge');

        bodyEl.querySelector('[data-bubble="reset"]')?.addEventListener('click', resetBubble);
        bodyEl.querySelector('[data-bubble="finish"]')?.addEventListener('click', () => {
          finished = true;
          cancelAnimationFrame(rafId);
          sound?.playVictory?.();
          updateScore(score, true);
          mountBubbleUi();
        });

        canvas.addEventListener('pointerdown', (e) => {
          const rect = canvas.getBoundingClientRect();
          const tx = (e.clientX - rect.left) / Math.max(1, rect.width);
          const ty = (e.clientY - rect.top) / Math.max(1, rect.height);
          const aspect = rect.height / Math.max(1, rect.width);

          let hit = null;
          for (let i = bubbles.length - 1; i >= 0; i--) {
            const b = bubbles[i];
            if (Math.hypot(tx - b.x, (ty - b.y) * aspect) <= b.r * 1.45) {
              hit = b;
              break;
            }
          }
          if (!hit) return;

          const poppedSet = new Set([hit]);
          if (hit.hue.id === 'PEARL') {
            bubbles.forEach((other) => {
              if (Math.hypot(other.x - hit.x, other.y - hit.y) <= 0.36) poppedSet.add(other);
            });
          } else {
            const queue = [hit];
            while (queue.length) {
              const curr = queue.shift();
              bubbles.forEach((other) => {
                if (
                  !poppedSet.has(other) &&
                  other.hue.id === hit.hue.id &&
                  Math.hypot(other.x - curr.x, other.y - curr.y) <= 0.28
                ) {
                  poppedSet.add(other);
                  queue.push(other);
                }
              });
            }
          }

          bubbles = bubbles.filter((b) => !poppedSet.has(b));
          poppedSet.forEach((b) => sparks.push({ x: b.x, y: b.y, color: b.hue.color, life: 1 }));
          const n = poppedSet.size;
          poppedCount += n;
          const pts = hit.hue.id === 'PEARL' ? n * 35 : n * 20 + (n > 1 ? (n - 1) * 15 : 0);
          score += pts;
          sound?.playWaterSplash?.();
          statusTip =
            hit.hue.id === 'PEARL'
              ? `Rainbow Pearl Cascade! Popped ${n} bubbles (+${pts} pts)!`
              : n > 1
              ? `${hit.hue.label} Resonance Chain ×${n}! (+${pts} pts)`
              : `Popped a glowing ${hit.hue.label} bubble (+${pts} pts)!`;
          if (statusEl) statusEl.textContent = statusTip;
          if (goalEl) goalEl.textContent = `Bubbles Popped: ${poppedCount} (Cozy Goal: 25+)`;
          if (badgeEl && poppedCount >= 25) badgeEl.textContent = '✓ Goal Met!';
          updateScore(score, false);
        });

        function step(ts) {
          if (finished) return;
          if (!lastTs) lastTs = ts;
          const dt = Math.min(0.05, Math.max(0.008, (ts - lastTs) / 1000));
          lastTs = ts;
          timeAcc += dt;
          spawnAcc += dt;

          if (spawnAcc >= 0.65 && bubbles.length < 13) {
            spawnAcc = 0;
            bubbles.push(makeBubble(1.08));
          }
          bubbles.forEach((b) => {
            b.y -= b.speed * dt;
            b.x = Math.max(0.09, Math.min(0.91, b.x + Math.sin(timeAcc * 1.8 + b.seed) * 0.0014));
            if (b.y < -0.10) {
              b.y = 1.08;
              b.x = 0.12 + Math.random() * 0.76;
            }
          });
          sparks = sparks
            .map((s) => ({ ...s, life: s.life - dt * 2.5 }))
            .filter((s) => s.life > 0);

          const { ctx, w, h } = resizeCanvasToDpr(canvas);
          const bg = ctx.createLinearGradient(0, 0, 0, h);
          bg.addColorStop(0, '#19123B');
          bg.addColorStop(0.55, '#1D2452');
          bg.addColorStop(1, '#0E344D');
          ctx.fillStyle = bg;
          ctx.fillRect(0, 0, w, h);

          const aura = ctx.createLinearGradient(0, h * 0.72, 0, h);
          aura.addColorStop(0, 'rgba(38,198,218,0)');
          aura.addColorStop(1, 'rgba(38,198,218,0.24)');
          ctx.fillStyle = aura;
          ctx.fillRect(0, h * 0.72, w, h * 0.28);

          sparks.forEach((s) => {
            ctx.save();
            ctx.globalAlpha = Math.max(0, s.life * 0.85);
            ctx.strokeStyle = s.color;
            ctx.lineWidth = 3;
            ctx.beginPath();
            ctx.arc(s.x * w, s.y * h, (1 - s.life) * 44 + 12, 0, Math.PI * 2);
            ctx.stroke();
            ctx.restore();
          });

          bubbles.forEach((b) => {
            const cx = b.x * w;
            const cy = b.y * h;
            const r = b.r * w;
            const g = ctx.createRadialGradient(cx - r * 0.28, cy - r * 0.28, r * 0.1, cx, cy, r * 1.15);
            g.addColorStop(0, 'rgba(255,255,255,0.45)');
            g.addColorStop(0.55, b.hue.color + '88');
            g.addColorStop(1, b.hue.color + 'DD');
            ctx.fillStyle = g;
            ctx.beginPath();
            ctx.arc(cx, cy, r, 0, Math.PI * 2);
            ctx.fill();

            ctx.strokeStyle = b.hue.id === 'PEARL' ? '#FFF59D' : 'rgba(255,255,255,0.75)';
            ctx.lineWidth = b.hue.id === 'PEARL' ? 3 : 1.8;
            ctx.stroke();

            ctx.fillStyle = 'rgba(255,255,255,0.85)';
            ctx.beginPath();
            ctx.arc(cx - r * 0.32, cy - r * 0.32, r * 0.22, 0, Math.PI * 2);
            ctx.fill();
          });

          rafId = requestAnimationFrame(step);
        }

        lastTs = 0;
        rafId = requestAnimationFrame(step);
      }

      function resetBubble() {
        cancelAnimationFrame(rafId);
        score = 0;
        poppedCount = 0;
        finished = false;
        scoreCommitted = false;
        statusTip = 'Tap bioluminescent bubbles! Nearby matching colors chain-pop for bonus resonance.';
        seedBubbles();
        updateScore(0, false);
        mountBubbleUi();
      }

      teardownFns.push(() => cancelAnimationFrame(rafId));
      seedBubbles();
      mountBubbleUi();
      return;
    }

    // ---------------------------------------------------------
    // 4. STARRY NEST CONSTELLATION CONNECT
    // ---------------------------------------------------------
    if (gameType === 'CONSTELLATION_CONNECT') {
      let cIdx = 0;
      let connected = 0;
      let perfect = true;
      let score = 0;
      let showingReveal = false;
      let finishedAll = false;
      let tip = 'Tap the pulsing golden star to trace the constellation!';
      let rafId = 0;
      let startTime = performance.now();

      function mountStarUi() {
        if (finishedAll) {
          cancelAnimationFrame(rafId);
          bodyEl.innerHTML = renderSummaryHtml(
            'Planetarium Dome Illuminated!',
            "All 5 constellations shimmer brightly above Ayla's Starry Nest—every star traced in cozy harmony.",
            score,
            sessionBest
          );
          bodyEl.querySelector('[data-hg="replay"]')?.addEventListener('click', resetStars);
          bodyEl.querySelector('[data-hg="exit"]')?.addEventListener('click', handleClose);
          return;
        }
        const active = STARRY_CONSTELLATIONS[cIdx];
        bodyEl.innerHTML = `
          <div class="sled-progress-row">
            <span id="hg-star-title" style="color:#90CAF9">Sky Pattern ${cIdx + 1}/${STARRY_CONSTELLATIONS.length}: ${active.name}</span>
            <strong id="hg-star-count">${connected} / ${active.stars.length} stars</strong>
          </div>
          <div class="house-canvas-wrap">
            <canvas id="hg-star-canvas" class="house-game-canvas"></canvas>
          </div>
          <div id="hg-star-tip" class="house-status-note">${tip}</div>
          <div id="hg-star-next-slot">
            ${
              showingReveal
                ? `<button type="button" class="btn-primary" id="hg-star-next-btn" style="width:100%">✨ ${
                    cIdx + 1 < STARRY_CONSTELLATIONS.length ? 'Next Constellation' : 'Finish Stargazing'
                  }</button>`
                : ''
            }
          </div>
        `;
        const canvas = bodyEl.querySelector('#hg-star-canvas');

        function bindNextBtn() {
          const btn = bodyEl.querySelector('#hg-star-next-btn');
          if (!btn) return;
          btn.addEventListener('click', () => {
            if (cIdx + 1 < STARRY_CONSTELLATIONS.length) {
              cIdx += 1;
              connected = 0;
              perfect = true;
              showingReveal = false;
              tip = `Tap the pulsing golden star to trace ${STARRY_CONSTELLATIONS[cIdx].name}!`;
              sound?.playChime?.();
              mountStarUi();
            } else {
              finishedAll = true;
              sound?.playVictory?.();
              mountStarUi();
            }
          });
        }
        bindNextBtn();

        canvas.addEventListener('pointerdown', (e) => {
          if (showingReveal) return;
          const rect = canvas.getBoundingClientRect();
          const tx = e.clientX - rect.left;
          const ty = e.clientY - rect.top;
          const star = active.stars[connected];
          if (!star) return;
          const sx = star[0] * rect.width;
          const sy = star[1] * rect.height;
          const hitR = Math.max(32, rect.width * 0.11);
          if (Math.hypot(tx - sx, ty - sy) <= hitR) {
            connected += 1;
            score += 30;
            if (connected >= active.stars.length) {
              const bonus = perfect ? 80 : 40;
              score += bonus;
              showingReveal = true;
              tip = `${active.aylaNote} (+${bonus} pts!)`;
              sound?.playVictory?.();
              updateScore(score, cIdx + 1 >= STARRY_CONSTELLATIONS.length);
              const nextSlot = bodyEl.querySelector('#hg-star-next-slot');
              if (nextSlot) {
                nextSlot.innerHTML = `<button type="button" class="btn-primary" id="hg-star-next-btn" style="width:100%">✨ ${
                  cIdx + 1 < STARRY_CONSTELLATIONS.length ? 'Next Constellation' : 'Finish Stargazing'
                }</button>`;
                bindNextBtn();
              }
            } else {
              sound?.playChime?.();
              tip = 'Beautiful! Follow the soft starlight to the next pulsing star.';
              updateScore(score, false);
            }
          } else {
            perfect = false;
            tip = 'Close! Look for the warm pulsing golden halo ring.';
          }
          const countEl = bodyEl.querySelector('#hg-star-count');
          const tipEl = bodyEl.querySelector('#hg-star-tip');
          if (countEl) countEl.textContent = `${connected} / ${active.stars.length} stars`;
          if (tipEl) tipEl.textContent = tip;
        });

        function step(now) {
          if (finishedAll) return;
          const t = (now - startTime) / 1000;
          const pulse = (Math.sin(t * 4.2) + 1) * 0.5;
          const { ctx, w, h } = resizeCanvasToDpr(canvas);

          const bg = ctx.createRadialGradient(w * 0.5, h * 0.45, 10, w * 0.5, h * 0.45, Math.max(w, h) * 0.85);
          bg.addColorStop(0, '#1A2954');
          bg.addColorStop(0.55, '#0C1530');
          bg.addColorStop(1, '#060A18');
          ctx.fillStyle = bg;
          ctx.fillRect(0, 0, w, h);

          ctx.strokeStyle = 'rgba(100,181,246,0.12)';
          ctx.lineWidth = 1.4;
          ctx.beginPath();
          ctx.arc(w * 0.5, h * 0.5, Math.min(w, h) * 0.47, 0, Math.PI * 2);
          ctx.stroke();

          for (let i = 0; i < 42; i++) {
            const sx = (((i * 73 + 17) % 100) / 100) * w;
            const sy = (((i * 41 + 29) % 100) / 100) * h;
            const tw = (Math.sin(t * 2.4 + i * 1.3) + 1) * 0.5;
            ctx.fillStyle = `rgba(255,255,255,${(0.18 + tw * 0.42).toFixed(2)})`;
            ctx.beginPath();
            ctx.arc(sx, sy, 1.3 + (i % 3) * 0.6, 0, Math.PI * 2);
            ctx.fill();
          }

          const pts = active.stars.map(([nx, ny]) => [nx * w, ny * h]);
          ctx.lineCap = 'round';
          if (!showingReveal && connected > 0 && connected < pts.length) {
            ctx.strokeStyle = `rgba(129,212,250,${(0.30 + pulse * 0.25).toFixed(2)})`;
            ctx.lineWidth = 2.5;
            ctx.beginPath();
            ctx.moveTo(pts[connected - 1][0], pts[connected - 1][1]);
            ctx.lineTo(pts[connected][0], pts[connected][1]);
            ctx.stroke();
          }

          const lineLimit = showingReveal ? pts.length - 1 : Math.max(0, connected - 1);
          for (let i = 0; i < lineLimit; i++) {
            ctx.strokeStyle = 'rgba(79,195,247,0.38)';
            ctx.lineWidth = 8.5;
            ctx.beginPath();
            ctx.moveTo(pts[i][0], pts[i][1]);
            ctx.lineTo(pts[i + 1][0], pts[i + 1][1]);
            ctx.stroke();

            ctx.strokeStyle = '#FFF59D';
            ctx.lineWidth = 3;
            ctx.beginPath();
            ctx.moveTo(pts[i][0], pts[i][1]);
            ctx.lineTo(pts[i + 1][0], pts[i + 1][1]);
            ctx.stroke();
          }
          if (showingReveal && active.closedLoop && pts.length > 2) {
            ctx.strokeStyle = '#FFF59D';
            ctx.lineWidth = 3;
            ctx.beginPath();
            ctx.moveTo(pts[pts.length - 1][0], pts[pts.length - 1][1]);
            ctx.lineTo(pts[0][0], pts[0][1]);
            ctx.stroke();
          }

          pts.forEach(([px, py], i) => {
            const isConn = i < connected;
            const isNext = !showingReveal && i === connected;
            if (isNext) {
              const rg = ctx.createRadialGradient(px, py, 2, px, py, 26 + pulse * 12);
              rg.addColorStop(0, `rgba(255,213,79,${(0.5 + pulse * 0.3).toFixed(2)})`);
              rg.addColorStop(1, 'rgba(255,213,79,0)');
              ctx.fillStyle = rg;
              ctx.beginPath();
              ctx.arc(px, py, 26 + pulse * 12, 0, Math.PI * 2);
              ctx.fill();

              ctx.strokeStyle = 'rgba(255,224,130,0.88)';
              ctx.lineWidth = 2.2;
              ctx.beginPath();
              ctx.arc(px, py, 15 + pulse * 7, 0, Math.PI * 2);
              ctx.stroke();
            } else if (isConn) {
              const cg = ctx.createRadialGradient(px, py, 2, px, py, 22);
              cg.addColorStop(0, 'rgba(128,222,234,0.55)');
              cg.addColorStop(1, 'rgba(128,222,234,0)');
              ctx.fillStyle = cg;
              ctx.beginPath();
              ctx.arc(px, py, 22, 0, Math.PI * 2);
              ctx.fill();
            }

            const sr = isConn || isNext ? 9.5 : 6.5;
            ctx.strokeStyle = isConn ? '#FFF9C4' : isNext ? '#FFD54F' : 'rgba(179,229,252,0.72)';
            ctx.lineWidth = 2.4;
            ctx.beginPath();
            ctx.moveTo(px - sr, py);
            ctx.lineTo(px + sr, py);
            ctx.moveTo(px, py - sr);
            ctx.lineTo(px, py + sr);
            ctx.stroke();

            ctx.fillStyle = '#FFFFFF';
            ctx.beginPath();
            ctx.arc(px, py, isConn || isNext ? 4.6 : 3.2, 0, Math.PI * 2);
            ctx.fill();
          });

          rafId = requestAnimationFrame(step);
        }

        cancelAnimationFrame(rafId);
        rafId = requestAnimationFrame(step);
      }

      function resetStars() {
        cancelAnimationFrame(rafId);
        cIdx = 0;
        connected = 0;
        perfect = true;
        score = 0;
        showingReveal = false;
        finishedAll = false;
        scoreCommitted = false;
        tip = 'Tap the pulsing golden star to trace the constellation!';
        updateScore(0, false);
        mountStarUi();
      }

      teardownFns.push(() => cancelAnimationFrame(rafId));
      mountStarUi();
    } else if (gameType === 'APOTHECARY_BREW') {
      const SPECIMENS = [
        { id: 'arnica_tincture', name: 'Arnica Tincture', emoji: '🧴', cx: 0.295, cy: 0.49, w: 0.08, h: 0.15, clue: 'Amber bottle on the left of the stained-glass counter.' },
        { id: 'comfrey_extract', name: 'Comfrey Extract', emoji: '🌿', cx: 0.335, cy: 0.49, w: 0.07, h: 0.15, clue: 'Middle glass apothecary bottle beside Arnica.' },
        { id: 'willow_tonic', name: 'Willow Tonic', emoji: '🍃', cx: 0.365, cy: 0.49, w: 0.07, h: 0.15, clue: 'Greenish glass bottle just left of the stone mortar.' },
        { id: 'citrine_geode', name: 'Citrine Geode', emoji: '🧡', cx: 0.365, cy: 0.175, w: 0.12, h: 0.13, clue: 'Glowing orange crystal cluster on the upper wooden shelf.' },
        { id: 'malachite', name: 'Emerald Malachite', emoji: '💚', cx: 0.31, cy: 0.39, w: 0.10, h: 0.11, clue: 'Bright green mineral specimen on the middle-left shelf.' },
        { id: 'quartz_fluorite', name: 'Quartz & Fluorite', emoji: '💎', cx: 0.89, cy: 0.44, w: 0.15, h: 0.14, clue: 'Tall white quartz & blue fluorite on top shelf of the right crystal case.' },
        { id: 'amethyst_geode', name: 'Amethyst Geode', emoji: '🔮', cx: 0.84, cy: 0.55, w: 0.11, h: 0.12, clue: 'Deep purple geode inside the middle of the right glass display case.' },
        { id: 'labradorite', name: 'Blue Labradorite', emoji: '💙', cx: 0.92, cy: 0.635, w: 0.12, h: 0.13, clue: 'Iridescent glowing blue stone on the lower-right shelf of the crystal case.' },
        { id: 'fresh_fern', name: 'Potted Fern', emoji: '🪴', cx: 0.505, cy: 0.465, w: 0.12, h: 0.14, clue: 'Lush green fern sitting right beside Tom’s stone mortar.' },
        { id: 'ammonite_geode', name: 'Ammonite Fossil', emoji: '🐚', cx: 0.09, cy: 0.69, w: 0.17, h: 0.21, clue: 'Spiral fossil & sparkling geode under the glass dome on the front-left table.' },
      ];
      const REMEDIES = [
        { title: 'Snow-Trail Ankle Salve', recipient: "For Lyra's snowy walk home", ids: ['arnica_tincture', 'fresh_fern', 'malachite'], note: 'Cool sage-green mineral salve smelling of pine and mountain stone!' },
        { title: 'Wintergreen Crystal Elixir', recipient: "For Tilly's busy bakery morning", ids: ['willow_tonic', 'citrine_geode', 'amethyst_geode'], note: 'Warm amber tonic shimmering with gentle citrine and amethyst light!' },
        { title: 'Aurora Resonance Tonic', recipient: "For Fluff & Faraday's bedrock crystals", ids: ['comfrey_extract', 'quartz_fluorite', 'labradorite', 'ammonite_geode'], note: 'Sapphire-tinted elixir humming softly like winter starlight!' },
      ];

      let remIdx = 0;
      let found = [];
      let phase = 0; // 0 gather, 1 brew, 2 complete
      let grinds = 0;
      let distills = 0;
      let score = 0;
      let usedHint = false;
      let hintId = null;
      let statusMsg = "Tap the requested herbs, tinctures & crystals right on Tom's Apothecary shelves!";
      const apothSrc = resolvePantryImg('img_room_apothecary_cellar.jpg');

      function renderApoth() {
        const rem = REMEDIES[Math.min(remIdx, REMEDIES.length - 1)];
        const needed = rem.ids.map((id) => SPECIMENS.find((s) => s.id === id)).filter(Boolean);

        if (phase === 2) {
          bodyEl.innerHTML = `
            <div class="house-complete-card">
              <div class="house-complete-icon">🧪✨</div>
              <h3>Master Apothecary Batch Complete!</h3>
              <p>You spotted every herb & crystal on Tom's shelves and distilled all 3 winter remedies for <strong>${score} pts</strong> (Best: ${Math.max(score, sessionBest)}).</p>
              <div class="house-action-row">
                <button type="button" class="btn-secondary" id="apoth-replay">Brew Fresh Remedies</button>
                <button type="button" class="btn-primary" id="apoth-done">Back to Apothecary</button>
              </div>
            </div>
          `;
          bodyEl.querySelector('#apoth-replay')?.addEventListener('click', () => {
            remIdx = 0; found = []; phase = 0; grinds = 0; distills = 0; score = 0; usedHint = false; hintId = null;
            statusMsg = "Tap the herbs, tinctures & crystals right on Tom's Apothecary shelves!";
            updateScore(0, false);
            renderApoth();
          });
          bodyEl.querySelector('#apoth-done')?.addEventListener('click', () => onClose?.());
          return;
        }

        bodyEl.innerHTML = `
          <div class="house-recipe-card">
            <div class="house-recipe-head">
              <div>
                <div class="house-recipe-title">Remedy ${remIdx + 1}/${REMEDIES.length} • ${rem.title}</div>
                <div class="house-recipe-sub">${rem.recipient}</div>
              </div>
              ${phase === 0 ? `<button type="button" class="btn-secondary town-hint-btn" id="apoth-hint">🔍 Fluff Hint</button>` : ''}
            </div>
            <div class="house-recipe-chips">
              ${needed.map((s) => `
                <span class="house-ing-chip ${found.includes(s.id) ? 'collected' : ''}">
                  ${s.emoji} ${s.name}${found.includes(s.id) ? ' ✓' : ''}
                </span>
              `).join('')}
            </div>
          </div>

          <div class="town-scene-stage aspect-4-3" id="apoth-scene">
            <img src="${apothSrc}" alt="Tom's Apothecary Shelves" draggable="false" />
            ${needed.map((s) => {
              const isFound = found.includes(s.id);
              const isHint = hintId === s.id && !isFound;
              if (!isFound && !isHint) return '';
              return `<div class="town-spot-marker ${isFound ? 'found' : 'hint'}" style="left:${s.cx * 100}%;top:${s.cy * 100}%;"></div>`;
            }).join('')}
          </div>

          <div class="house-status-note">${statusMsg}</div>

          ${phase === 1 ? `
            <div class="town-craft-card">
              <div class="town-craft-title">Mortar & Copper Alembic Bench (${grinds + distills}/5)</div>
              <div class="house-progress-bar"><div class="house-progress-fill" style="width:${Math.round(((grinds + distills) / 5) * 100)}%"></div></div>
              <div class="house-action-row">
                <button type="button" class="btn-secondary" id="apoth-grind" ${grinds >= 3 ? 'disabled' : ''}>
                  ${grinds < 3 ? `🥣 Grind in Mortar (${grinds}/3)` : '✓ Finely Ground'}
                </button>
                <button type="button" class="btn-primary" id="apoth-distill" ${grinds < 3 || distills >= 2 ? 'disabled' : ''}>
                  ⚗️ Distill in Alembic (${distills}/2)
                </button>
              </div>
            </div>
          ` : ''}
        `;

        bodyEl.querySelector('#apoth-hint')?.addEventListener('click', () => {
          const miss = needed.find((s) => !found.includes(s.id));
          if (miss) {
            usedHint = true;
            hintId = miss.id;
            statusMsg = `Fluff sniffs toward ${miss.name}: ${miss.clue}`;
            sound?.playChime?.();
            renderApoth();
          }
        });

        bodyEl.querySelector('#apoth-scene')?.addEventListener('click', (e) => {
          if (phase !== 0) return;
          const rect = e.currentTarget.getBoundingClientRect();
          const nx = (e.clientX - rect.left) / Math.max(1, rect.width);
          const ny = (e.clientY - rect.top) / Math.max(1, rect.height);
          const hit = needed.find((s) => !found.includes(s.id) && Math.abs(nx - s.cx) <= Math.max(0.065, s.w * 0.72) && Math.abs(ny - s.cy) <= Math.max(0.075, s.h * 0.72));
          if (hit) {
            found.push(hit.id);
            if (hintId === hit.id) hintId = null;
            score += 50;
            sound?.playChime?.();
            updateScore(score, true);
            if (found.length >= needed.length) {
              phase = 1;
              grinds = 0;
              distills = 0;
              statusMsg = "All specimens gathered! Grind them in Tom's stone mortar & distill in the copper alembic!";
            } else {
              statusMsg = `Found ${hit.emoji} ${hit.name}! (+50 pts)`;
            }
            renderApoth();
          } else {
            const other = SPECIMENS.find((s) => Math.abs(nx - s.cx) <= s.w * 0.6 && Math.abs(ny - s.cy) <= s.h * 0.6);
            statusMsg = other && found.includes(other.id)
              ? `${other.name} is already on the bench!`
              : other
                ? `That's ${other.name} — not needed for ${rem.title}.`
                : 'Keep scanning the herb bottles, glowing shelves, and crystal case — or tap Fluff Hint!';
            renderApoth();
          }
        });

        bodyEl.querySelector('#apoth-grind')?.addEventListener('click', () => {
          if (grinds >= 3) return;
          grinds += 1;
          score += 15;
          sound?.playChime?.();
          updateScore(score, true);
          statusMsg = grinds < 3
            ? `Crunch! Grinding herbs & minerals (${grinds}/3)...`
            : 'Finely powdered! Now distill twice in the glowing Copper Alembic!';
          renderApoth();
        });

        bodyEl.querySelector('#apoth-distill')?.addEventListener('click', () => {
          if (grinds < 3 || distills >= 2) return;
          distills += 1;
          if (distills >= 2) {
            const bonus = usedHint ? 0 : 40;
            score += 75 + bonus;
            sound?.playVictory?.();
            updateScore(score, true);
            if (remIdx + 1 < REMEDIES.length) {
              const doneNote = rem.note;
              remIdx += 1;
              found = [];
              phase = 0;
              grinds = 0;
              distills = 0;
              usedHint = false;
              hintId = null;
              statusMsg = `Bottled! ${doneNote} Next: ${REMEDIES[remIdx].title}!`;
            } else {
              phase = 2;
              statusMsg = 'All 3 winter remedies brewed and bottled!';
            }
          } else {
            score += 20;
            sound?.playChime?.();
            updateScore(score, true);
            statusMsg = 'Bubble-glow! Copper alembic warming (1/2) — tap once more to bottle!';
          }
          renderApoth();
        });
      }

      renderApoth();
    } else if (gameType === 'QUANTUM_BAKERY') {
      const MENU = [
        { id: 'croissant', name: "Schrödinger's Croissant", emoji: '🥐', cx: 0.165, cy: 0.495, w: 0.16, h: 0.11, clue: 'Top shelf of the curved glass pastry case.' },
        { id: 'turnover', name: "Newton's Apple Turnover", emoji: '🥧', cx: 0.245, cy: 0.50, w: 0.11, h: 0.11, clue: 'Top-right shelf inside the curved glass case.' },
        { id: 'muffin', name: 'Heisenberg Muffin', emoji: '🧁', cx: 0.145, cy: 0.575, w: 0.13, h: 0.11, clue: 'Middle-left tier inside the pastry case.' },
        { id: 'berry_tart', name: 'Quantum Berry Tart', emoji: '🍓', cx: 0.23, cy: 0.585, w: 0.12, h: 0.11, clue: 'Middle-right berry tarts in the glass case.' },
        { id: 'quantum_club', name: 'Shortcake & Club', emoji: '🍰', cx: 0.18, cy: 0.655, w: 0.20, h: 0.11, clue: 'Bottom tier of the glowing glass pastry case.' },
        { id: 'cookie_cloche', name: 'Cookie Cloche', emoji: '🍪', cx: 0.175, cy: 0.355, w: 0.11, h: 0.13, clue: 'Tall glass cake dome perched on top of the pastry case.' },
        { id: 'counter_tart', name: 'Warm Counter Tart', emoji: '🍮', cx: 0.675, cy: 0.49, w: 0.12, h: 0.13, clue: 'Glass cloche sitting on the brass counter right of the oven.' },
      ];
      const ORDERS = [
        { customer: 'Lyra & Fluff', emoji: '🦊', line: '"Warm flaky classics before exploring Main Street!"', ids: ['croissant', 'cookie_cloche'] },
        { customer: 'Tom from the Apothecary', emoji: '🌿', line: '"An apple turnover and a berry tart for the shop counter!"', ids: ['turnover', 'berry_tart'] },
        { customer: 'Finn Sterling', emoji: '🧣', line: '"Give me the Heisenberg Muffin, Shortcake, and Counter Tart!"', ids: ['muffin', 'quantum_club', 'counter_tart'] },
        { customer: "Tilly's Solstice Rush", emoji: '✨', line: '"Three quantum favorites fresh from the brick oven!"', ids: ['croissant', 'turnover', 'muffin'] },
      ];

      let ordIdx = 0;
      let picked = [];
      let step = 0; // 0 pick, 1 oven, 2 bell, 3 complete
      let gauge = 0.15;
      let gaugeDir = 1;
      let rafId = 0;
      let hintId = null;
      let score = 0;
      let statusMsg = "Tap the ordered pastries in Tilly's glass case (or click an order chip)!";
      const bakerySrc = resolvePantryImg('img_room_rising_spoon.jpg');

      function stopGauge() {
        if (rafId) {
          cancelAnimationFrame(rafId);
          rafId = 0;
        }
      }

      function runGauge() {
        stopGauge();
        const needle = bodyEl.querySelector('#bakery-gauge-needle');
        if (!needle || step !== 1) return;
        let last = 0;
        function tick(ts) {
          if (step !== 1) return;
          if (!last) last = ts;
          const dt = Math.min(0.05, (ts - last) / 1000);
          last = ts;
          gauge += gaugeDir * dt * 0.68;
          if (gauge >= 0.96) { gauge = 0.96; gaugeDir = -1; }
          if (gauge <= 0.04) { gauge = 0.04; gaugeDir = 1; }
          needle.style.left = `${(gauge * 100).toFixed(1)}%`;
          rafId = requestAnimationFrame(tick);
        }
        rafId = requestAnimationFrame(tick);
      }

      function pickItem(item) {
        if (step !== 0 || picked.includes(item.id)) return;
        const ord = ORDERS[ordIdx];
        if (!ord.ids.includes(item.id)) return;
        picked.push(item.id);
        if (hintId === item.id) hintId = null;
        score += 40;
        sound?.playChime?.();
        updateScore(score, true);
        if (picked.length >= ord.ids.length) {
          step = 1;
          gauge = 0.12;
          gaugeDir = 1;
          statusMsg = 'Tray ready! Pull from the glowing Brick Oven in the green sweet-spot zone for a Perfect Quantum Bake!';
        } else {
          statusMsg = `Plated ${item.emoji} ${item.name}! (+40 pts)`;
        }
        renderBakery();
      }

      function pullOven() {
        if (step !== 1) return;
        stopGauge();
        const perfect = gauge >= 0.36 && gauge <= 0.64;
        const bonus = perfect ? 90 : 45;
        score += bonus;
        sound?.playVictory?.();
        updateScore(score, true);
        step = 2;
        statusMsg = `${perfect ? 'Perfect Quantum Bake!' : 'Cozy Warm Bake!'} (+${bonus} pts) Tap Tilly's Brass Bell to serve!`;
        renderBakery();
      }

      function ringBell() {
        if (step !== 2) return;
        score += 60;
        sound?.playVictory?.();
        updateScore(score, true);
        if (ordIdx + 1 < ORDERS.length) {
          ordIdx += 1;
          picked = [];
          hintId = null;
          step = 0;
          statusMsg = `Ding! Served! Next guest: ${ORDERS[ordIdx].customer}!`;
        } else {
          step = 3;
          statusMsg = "Ding-ding! Every guest at Tilly's Rising Spoon left smiling!";
        }
        renderBakery();
      }

      function renderBakery() {
        stopGauge();
        if (step === 3) {
          bodyEl.innerHTML = `
            <div class="house-complete-card">
              <div class="house-complete-icon">🥐🔔</div>
              <h3>Quantum Menu Mastered!</h3>
              <p>Every morning guest at Tilly's Rising Spoon got warm, flaky pastries for <strong>${score} pts</strong> (Best: ${Math.max(score, sessionBest)}).</p>
              <div class="house-action-row">
                <button type="button" class="btn-secondary" id="bakery-replay">Bake Fresh Rush</button>
                <button type="button" class="btn-primary" id="bakery-done">Back to Bakery</button>
              </div>
            </div>
          `;
          bodyEl.querySelector('#bakery-replay')?.addEventListener('click', () => {
            ordIdx = 0; picked = []; step = 0; hintId = null; score = 0;
            statusMsg = "Tap the ordered pastries in Tilly's glass case!";
            updateScore(0, false);
            renderBakery();
          });
          bodyEl.querySelector('#bakery-done')?.addEventListener('click', () => onClose?.());
          return;
        }

        const ord = ORDERS[ordIdx];
        const items = ord.ids.map((id) => MENU.find((m) => m.id === id)).filter(Boolean);

        bodyEl.innerHTML = `
          <div class="house-recipe-card">
            <div class="house-recipe-head">
              <div>
                <div class="house-recipe-title">Order ${ordIdx + 1}/${ORDERS.length} • ${ord.emoji} ${ord.customer}</div>
                <div class="house-recipe-sub">${ord.line}</div>
              </div>
              ${step === 0 ? `<button type="button" class="btn-secondary town-hint-btn" id="bakery-hint">🔍 Case Hint</button>` : ''}
            </div>
            <div class="house-recipe-chips">
              ${items.map((m) => `
                <button type="button" class="house-ing-chip town-chip-btn ${picked.includes(m.id) ? 'collected' : ''}" data-pick="${m.id}">
                  ${m.emoji} ${m.name}${picked.includes(m.id) ? ' ✓' : ''}
                </button>
              `).join('')}
            </div>
          </div>

          <div class="town-scene-stage aspect-16-9" id="bakery-scene">
            <img src="${bakerySrc}" alt="Tilly's Rising Spoon Bakery" draggable="false" />
            ${step === 0 ? items.map((m) => {
              const isPicked = picked.includes(m.id);
              const isHint = hintId === m.id && !isPicked;
              if (!isPicked && !isHint) return '';
              return `<div class="town-spot-marker ${isPicked ? 'found' : 'hint'}" style="left:${m.cx * 100}%;top:${m.cy * 100}%;"></div>`;
            }).join('') : ''}
            ${step === 1 ? `<div class="town-spot-marker hint oven" style="left:52%;top:44%;"></div>` : ''}
            ${step === 2 ? `<div class="town-spot-marker hint" style="left:46.5%;top:54.5%;"></div>` : ''}
          </div>

          <div class="house-status-note">${statusMsg}</div>

          ${step === 1 ? `
            <div class="town-craft-card">
              <div class="town-craft-title">Steampunk Brick Oven Warmth Gauge</div>
              <div class="town-oven-gauge">
                <div class="town-oven-sweet"></div>
                <div class="town-oven-needle" id="bakery-gauge-needle" style="left:${(gauge * 100).toFixed(1)}%"></div>
              </div>
              <button type="button" class="btn-primary" id="bakery-pull">🔥 Pull Pastries from Brick Oven</button>
            </div>
          ` : ''}

          ${step === 2 ? `
            <button type="button" class="btn-primary town-full-btn" id="bakery-bell">🔔 Ring Tilly's Brass Service Bell!</button>
          ` : ''}
        `;

        bodyEl.querySelector('#bakery-hint')?.addEventListener('click', () => {
          const miss = items.find((m) => !picked.includes(m.id));
          if (miss) {
            hintId = miss.id;
            statusMsg = `Tilly points: ${miss.name} — ${miss.clue}`;
            sound?.playChime?.();
            renderBakery();
          }
        });

        bodyEl.querySelectorAll('[data-pick]').forEach((btn) => {
          btn.addEventListener('click', () => {
            const m = MENU.find((x) => x.id === btn.dataset.pick);
            if (m) pickItem(m);
          });
        });

        bodyEl.querySelector('#bakery-scene')?.addEventListener('click', (e) => {
          const rect = e.currentTarget.getBoundingClientRect();
          const nx = (e.clientX - rect.left) / Math.max(1, rect.width);
          const ny = (e.clientY - rect.top) / Math.max(1, rect.height);
          if (step === 0) {
            const hit = items.find((m) => !picked.includes(m.id) && Math.abs(nx - m.cx) <= Math.max(0.07, m.w * 0.72) && Math.abs(ny - m.cy) <= Math.max(0.08, m.h * 0.72));
            if (hit) pickItem(hit);
            else {
              statusMsg = 'Scan the glass pastry case on the left or counter cloche — or tap an order chip!';
              renderBakery();
            }
          } else if (step === 1 && Math.abs(nx - 0.52) <= 0.18 && Math.abs(ny - 0.44) <= 0.18) {
            pullOven();
          } else if (step === 2 && Math.abs(nx - 0.465) <= 0.12 && Math.abs(ny - 0.54) <= 0.14) {
            ringBell();
          }
        });

        bodyEl.querySelector('#bakery-pull')?.addEventListener('click', pullOven);
        bodyEl.querySelector('#bakery-bell')?.addEventListener('click', ringBell);
        if (step === 1) runGauge();
      }

      teardownFns.push(stopGauge);
      renderBakery();
    } else if (gameType === 'MOON_LAB_CONTRAPTIONS') {
      let stage = 0; // 0 Orrery, 1 Radio, 2 Rover, 3 Complete
      let score = 0;
      const solved = new Set();

      // Stage 1 Orrery
      let outerPos = 4;
      let midPos = 2;
      let innerPos = 5;
      let orreryMsg = 'Rotate the 3 coupled brass rings until Comet, Moon & Earth align on the golden Solstice Beam!';

      // Stage 2 Radio
      const targetFreq = 4;
      const targetAmp = 3;
      let pFreq = 2;
      let pAmp = 1;
      let wavePhase = 0;
      let radioRaf = 0;
      let radioMsg = 'Tune Frequency & Amplitude until your golden wave locks onto the dashed Moon Harmonic!';

      // Stage 3 Rover
      const cols = 5;
      const rows = 4;
      const boulders = new Set(['1,2', '2,1', '3,2']);
      const cores = new Set(['1,3', '2,2', '4,1']);
      let queue = [];
      let rCol = 0;
      let rRow = 3;
      let rDir = 1; // 0 N, 1 E, 2 S, 3 W
      let gotCores = new Set();
      let running = false;
      let roverTimer = 0;
      let roverMsg = 'Program a path to collect all 3 glowing Moon-Rock Cores without bumping crater boulders!';

      function stopTimers() {
        if (radioRaf) { cancelAnimationFrame(radioRaf); radioRaf = 0; }
        if (roverTimer) { clearTimeout(roverTimer); roverTimer = 0; }
      }

      function drawOrrery() {
        const canvas = bodyEl.querySelector('#moon-orrery-canvas');
        if (!canvas) return;
        const { ctx, w, h } = resizeCanvasToDpr(canvas);
        const cx = w / 2;
        const cy = h / 2;
        const maxR = Math.min(w, h) * 0.42;
        const aligned = outerPos === 0 && midPos === 0 && innerPos === 0;

        const g = ctx.createRadialGradient(cx, cy, 10, cx, cy, maxR * 1.4);
        g.addColorStop(0, '#20304D');
        g.addColorStop(1, '#0E1626');
        ctx.fillStyle = g;
        ctx.fillRect(0, 0, w, h);

        // Solstice beam
        ctx.strokeStyle = aligned ? '#81C784' : 'rgba(242,206,133,0.6)';
        ctx.lineWidth = aligned ? 7 : 4.5;
        ctx.lineCap = 'round';
        ctx.beginPath();
        ctx.moveTo(cx, 10);
        ctx.lineTo(cx, cy);
        ctx.stroke();

        [
          [maxR, outerPos, '#FFD54F'],
          [maxR * 0.7, midPos, '#80DEEA'],
          [maxR * 0.42, innerPos, '#81C784'],
        ].forEach(([rad, pos, color]) => {
          ctx.strokeStyle = 'rgba(214,167,86,0.55)';
          ctx.lineWidth = 3.5;
          ctx.beginPath();
          ctx.arc(cx, cy, rad, 0, Math.PI * 2);
          ctx.stroke();

          const ang = ((-90 + pos * 60) * Math.PI) / 180;
          const ox = cx + Math.cos(ang) * rad;
          const oy = cy + Math.sin(ang) * rad;
          ctx.fillStyle = `${color}44`;
          ctx.beginPath();
          ctx.arc(ox, oy, 18, 0, Math.PI * 2);
          ctx.fill();
          ctx.fillStyle = color;
          ctx.beginPath();
          ctx.arc(ox, oy, 10, 0, Math.PI * 2);
          ctx.fill();
          if (pos === 0) {
            ctx.strokeStyle = '#FFFFFF';
            ctx.lineWidth = 2.5;
            ctx.beginPath();
            ctx.arc(ox, oy, 13, 0, Math.PI * 2);
            ctx.stroke();
          }
        });

        ctx.fillStyle = '#F2CE85';
        ctx.beginPath();
        ctx.arc(cx, cy, 13, 0, Math.PI * 2);
        ctx.fill();
      }

      function startRadioLoop() {
        stopTimers();
        const canvas = bodyEl.querySelector('#moon-radio-canvas');
        if (!canvas || stage !== 1) return;
        function drawWave() {
          if (stage !== 1) return;
          wavePhase = (wavePhase + 0.085) % (Math.PI * 2);
          const { ctx, w, h } = resizeCanvasToDpr(canvas);
          const midY = h / 2;
          const matched = pFreq === targetFreq && pAmp === targetAmp;

          ctx.fillStyle = '#0A141E';
          ctx.fillRect(0, 0, w, h);

          ctx.strokeStyle = 'rgba(128,222,234,0.16)';
          ctx.lineWidth = 1;
          for (let i = 1; i <= 3; i++) {
            ctx.beginPath(); ctx.moveTo(0, (h * i) / 4); ctx.lineTo(w, (h * i) / 4); ctx.stroke();
          }
          for (let i = 1; i <= 5; i++) {
            ctx.beginPath(); ctx.moveTo((w * i) / 6, 0); ctx.lineTo((w * i) / 6, h); ctx.stroke();
          }

          function strokeSine(freq, amp, color, dash) {
            ctx.save();
            ctx.strokeStyle = color;
            ctx.lineWidth = dash ? 3.5 : 4.5;
            ctx.setLineDash(dash || []);
            ctx.beginPath();
            const ampPx = h * 0.082 * amp;
            for (let i = 0; i <= 90; i++) {
              const t = i / 90;
              const x = t * w;
              const y = midY - Math.sin(t * freq * Math.PI * 2 + wavePhase) * ampPx;
              if (i === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y);
            }
            ctx.stroke();
            ctx.restore();
          }

          strokeSine(targetFreq, targetAmp, 'rgba(128,222,234,0.85)', [12, 8]);
          strokeSine(pFreq, pAmp, matched ? '#81C784' : '#F2CE85', null);
          radioRaf = requestAnimationFrame(drawWave);
        }
        radioRaf = requestAnimationFrame(drawWave);
      }

      function drawRover() {
        const canvas = bodyEl.querySelector('#moon-rover-canvas');
        if (!canvas) return;
        const { ctx, w, h } = resizeCanvasToDpr(canvas);
        const cw = w / cols;
        const ch = h / rows;

        for (let r = 0; r < rows; r++) {
          for (let c = 0; c < cols; c++) {
            ctx.fillStyle = (r + c) % 2 === 0 ? '#1A2438' : '#151E30';
            ctx.fillRect(c * cw, r * ch, cw, ch);
            ctx.strokeStyle = 'rgba(255,213,79,0.18)';
            ctx.lineWidth = 1;
            ctx.strokeRect(c * cw, r * ch, cw, ch);

            const key = `${c},${r}`;
            const cx = (c + 0.5) * cw;
            const cy = (r + 0.5) * ch;
            if (boulders.has(key)) {
              ctx.fillStyle = '#5D6A7E';
              ctx.beginPath(); ctx.arc(cx, cy, ch * 0.30, 0, Math.PI * 2); ctx.fill();
              ctx.fillStyle = '#394456';
              ctx.beginPath(); ctx.arc(cx - 4, cy - 3, ch * 0.15, 0, Math.PI * 2); ctx.fill();
            } else if (cores.has(key)) {
              const got = gotCores.has(key);
              ctx.fillStyle = got ? 'rgba(129,199,132,0.3)' : 'rgba(128,222,234,0.34)';
              ctx.beginPath(); ctx.arc(cx, cy, ch * 0.28, 0, Math.PI * 2); ctx.fill();
              ctx.fillStyle = got ? '#81C784' : '#80DEEA';
              ctx.beginPath(); ctx.arc(cx, cy, ch * 0.15, 0, Math.PI * 2); ctx.fill();
            }
          }
        }

        const rx = (rCol + 0.5) * cw;
        const ry = (rRow + 0.5) * ch;
        ctx.fillStyle = '#F2CE85';
        ctx.beginPath(); ctx.arc(rx, ry, ch * 0.27, 0, Math.PI * 2); ctx.fill();
        const nx = rx + (rDir === 1 ? cw * 0.22 : rDir === 3 ? -cw * 0.22 : 0);
        const ny = ry + (rDir === 2 ? ch * 0.24 : rDir === 0 ? -ch * 0.24 : 0);
        ctx.strokeStyle = '#1A120B';
        ctx.lineWidth = 5;
        ctx.lineCap = 'round';
        ctx.beginPath(); ctx.moveTo(rx, ry); ctx.lineTo(nx, ny); ctx.stroke();
      }

      function renderMoonLab() {
        stopTimers();
        if (stage === 3) {
          bodyEl.innerHTML = `
            <div class="house-complete-card">
              <div class="house-complete-icon">🔭🌙</div>
              <h3>Faraday Moon Lab Scholar!</h3>
              <p>You aligned the Brass Orrery, tuned the Moon Radio Harmonic, and piloted the Lunar Rover for <strong>${score} pts</strong> (Best: ${Math.max(score, sessionBest)}).</p>
              <div class="house-action-row">
                <button type="button" class="btn-secondary" id="moon-replay">Run New Experiments</button>
                <button type="button" class="btn-primary" id="moon-done">Back to Academy</button>
              </div>
            </div>
          `;
          bodyEl.querySelector('#moon-replay')?.addEventListener('click', () => {
            stage = 0; score = 0; solved.clear();
            outerPos = 4; midPos = 2; innerPos = 5;
            pFreq = 2; pAmp = 1;
            queue = []; rCol = 0; rRow = 3; rDir = 1; gotCores = new Set(); running = false;
            updateScore(0, false);
            renderMoonLab();
          });
          bodyEl.querySelector('#moon-done')?.addEventListener('click', () => onClose?.());
          return;
        }

        const tabsHtml = `
          <div class="town-stage-tabs">
            ${['1. Orrery', '2. Radio', '3. Rover'].map((lbl, i) => `
              <button type="button" class="town-stage-tab ${stage === i ? 'active' : ''} ${solved.has(i) ? 'done' : ''}" data-mstage="${i}">
                ${solved.has(i) ? '✓ ' : ''}${lbl}
              </button>
            `).join('')}
          </div>
        `;

        if (stage === 0) {
          bodyEl.innerHTML = `
            ${tabsHtml}
            <div class="house-canvas-wrap"><canvas id="moon-orrery-canvas" style="height:230px;"></canvas></div>
            <div class="house-status-note">${orreryMsg}</div>
            <div class="house-action-row">
              <button type="button" class="btn-primary" id="orr-outer">Comet Ring</button>
              <button type="button" class="btn-secondary" id="orr-mid">Moon Ring</button>
              <button type="button" class="btn-secondary" id="orr-inner">Earth Ring</button>
            </div>
            ${solved.has(0) ? `<button type="button" class="btn-primary town-full-btn" id="orr-next">Next Contraption: Moon Radio Tuner →</button>` : ''}
          `;
          drawOrrery();
          const checkOrr = () => {
            sound?.playChime?.();
            if (outerPos === 0 && midPos === 0 && innerPos === 0 && !solved.has(0)) {
              solved.add(0);
              score += 200;
              sound?.playVictory?.();
              updateScore(score, true);
              orreryMsg = 'Solstice Alignment Locked! (+200 pts) Ready for Stage 2: Moon Radio!';
            }
            renderMoonLab();
          };
          bodyEl.querySelector('#orr-outer')?.addEventListener('click', () => { outerPos = (outerPos + 1) % 6; midPos = (midPos + 1) % 6; orreryMsg = 'Outer Comet & Middle Moon rotated together!'; checkOrr(); });
          bodyEl.querySelector('#orr-mid')?.addEventListener('click', () => { midPos = (midPos + 1) % 6; innerPos = (innerPos + 1) % 6; orreryMsg = 'Middle Moon & Inner Earth rotated together!'; checkOrr(); });
          bodyEl.querySelector('#orr-inner')?.addEventListener('click', () => { innerPos = (innerPos + 1) % 6; orreryMsg = 'Inner Earth ring clicked clockwise!'; checkOrr(); });
          bodyEl.querySelector('#orr-next')?.addEventListener('click', () => { stage = 1; renderMoonLab(); });
        } else if (stage === 1) {
          const matched = pFreq === targetFreq && pAmp === targetAmp;
          bodyEl.innerHTML = `
            ${tabsHtml}
            <div class="house-canvas-wrap"><canvas id="moon-radio-canvas" style="height:200px;"></canvas></div>
            <div class="house-status-note">${matched ? 'Perfect Harmonic Lock! Tap Lock Harmonic below!' : radioMsg}</div>
            <div class="town-tuner-grid">
              <div class="town-tuner-card">
                <div class="town-tuner-lbl">Frequency</div>
                <div class="town-tuner-val">${pFreq} Hz</div>
                <div class="town-tuner-btns">
                  <button type="button" class="btn-secondary" id="rf-minus">−</button>
                  <button type="button" class="btn-secondary" id="rf-plus">+</button>
                </div>
              </div>
              <div class="town-tuner-card">
                <div class="town-tuner-lbl">Amplitude</div>
                <div class="town-tuner-val">${pAmp} mV</div>
                <div class="town-tuner-btns">
                  <button type="button" class="btn-secondary" id="ra-minus">−</button>
                  <button type="button" class="btn-secondary" id="ra-plus">+</button>
                </div>
              </div>
            </div>
            <button type="button" class="btn-primary town-full-btn" id="radio-lock">
              ${matched ? '📡 Lock Harmonic & Launch Lunar Rover →' : 'Check Harmonic Lock'}
            </button>
          `;
          startRadioLoop();
          bodyEl.querySelector('#rf-minus')?.addEventListener('click', () => { if (pFreq > 1) { pFreq--; sound?.playChime?.(); renderMoonLab(); } });
          bodyEl.querySelector('#rf-plus')?.addEventListener('click', () => { if (pFreq < 6) { pFreq++; sound?.playChime?.(); renderMoonLab(); } });
          bodyEl.querySelector('#ra-minus')?.addEventListener('click', () => { if (pAmp > 1) { pAmp--; sound?.playChime?.(); renderMoonLab(); } });
          bodyEl.querySelector('#ra-plus')?.addEventListener('click', () => { if (pAmp < 5) { pAmp++; sound?.playChime?.(); renderMoonLab(); } });
          bodyEl.querySelector('#radio-lock')?.addEventListener('click', () => {
            if (pFreq === targetFreq && pAmp === targetAmp) {
              if (!solved.has(1)) {
                solved.add(1);
                score += 200;
                sound?.playVictory?.();
                updateScore(score, true);
              }
              stage = 2;
              renderMoonLab();
            } else {
              radioMsg = 'Almost! Compare the dashed cyan wave peaks with your golden signal.';
              renderMoonLab();
            }
          });
        } else if (stage === 2) {
          const icons = { F: '⬆️', L: '↺', R: '↻' };
          bodyEl.innerHTML = `
            ${tabsHtml}
            <div class="house-canvas-wrap"><canvas id="moon-rover-canvas" style="height:210px;"></canvas></div>
            <div class="house-status-note">${roverMsg}</div>
            <div class="town-queue-bar">
              ${queue.length ? `Queue (${queue.length}/14): ${queue.map((c) => icons[c]).join(' ')}` : 'Program Queue: tap commands below to build a path'}
            </div>
            <div class="house-action-row">
              <button type="button" class="btn-secondary" id="rv-f" ${running ? 'disabled' : ''}>⬆️ Forward</button>
              <button type="button" class="btn-secondary" id="rv-l" ${running ? 'disabled' : ''}>↺ Turn L</button>
              <button type="button" class="btn-secondary" id="rv-r" ${running ? 'disabled' : ''}>↻ Turn R</button>
            </div>
            <div class="house-action-row">
              <button type="button" class="btn-secondary" id="rv-undo" ${running || !queue.length ? 'disabled' : ''}>Undo</button>
              <button type="button" class="btn-secondary" id="rv-clear" ${running ? 'disabled' : ''}>Clear</button>
              <button type="button" class="btn-primary" id="rv-go" ${running || !queue.length ? 'disabled' : ''}>🚀 Launch Rover</button>
            </div>
          `;
          drawRover();
          bodyEl.querySelector('#rv-f')?.addEventListener('click', () => { if (!running && queue.length < 14) { queue.push('F'); renderMoonLab(); } });
          bodyEl.querySelector('#rv-l')?.addEventListener('click', () => { if (!running && queue.length < 14) { queue.push('L'); renderMoonLab(); } });
          bodyEl.querySelector('#rv-r')?.addEventListener('click', () => { if (!running && queue.length < 14) { queue.push('R'); renderMoonLab(); } });
          bodyEl.querySelector('#rv-undo')?.addEventListener('click', () => { if (!running && queue.length) { queue.pop(); renderMoonLab(); } });
          bodyEl.querySelector('#rv-clear')?.addEventListener('click', () => {
            if (running) return;
            queue = []; rCol = 0; rRow = 3; rDir = 1; gotCores = new Set();
            renderMoonLab();
          });
          bodyEl.querySelector('#rv-go')?.addEventListener('click', () => {
            if (running || !queue.length) return;
            running = true;
            rCol = 0; rRow = 3; rDir = 1; gotCores = new Set();
            roverMsg = 'Launching student lunar rover across the crater floor!';
            renderMoonLab();
            let stepIdx = 0;
            function stepRover() {
              if (stepIdx >= queue.length) {
                running = false;
                if (gotCores.size === cores.size) {
                  if (!solved.has(2)) {
                    solved.add(2);
                    score += 240;
                    sound?.playVictory?.();
                    updateScore(score, true);
                  }
                  roverMsg = 'All 3 Moon-Rock Cores collected! Moon Lab certified!';
                  stage = 3;
                } else {
                  roverMsg = `Collected ${gotCores.size}/${cores.size} cores! Add a few more steps to reach the rest!`;
                }
                renderMoonLab();
                return;
              }
              const cmd = queue[stepIdx++];
              if (cmd === 'L') rDir = (rDir + 3) % 4;
              else if (cmd === 'R') rDir = (rDir + 1) % 4;
              else {
                const dc = rDir === 1 ? 1 : rDir === 3 ? -1 : 0;
                const dr = rDir === 0 ? -1 : rDir === 2 ? 1 : 0;
                const nc = rCol + dc;
                const nr = rRow + dr;
                if (nc < 0 || nc >= cols || nr < 0 || nr >= rows || boulders.has(`${nc},${nr}`)) {
                  running = false;
                  roverMsg = 'Boing! Gentle crater bump — adjust your steps and launch again!';
                  renderMoonLab();
                  return;
                }
                rCol = nc;
                rRow = nr;
                if (cores.has(`${nc},${nr}`)) {
                  gotCores.add(`${nc},${nr}`);
                  sound?.playChime?.();
                }
              }
              drawRover();
              roverTimer = setTimeout(stepRover, 260);
            }
            roverTimer = setTimeout(stepRover, 220);
          });
        }

        bodyEl.querySelectorAll('[data-mstage]').forEach((btn) => {
          btn.addEventListener('click', () => {
            if (running) return;
            stage = parseInt(btn.dataset.mstage, 10);
            renderMoonLab();
          });
        });
      }

      teardownFns.push(stopTimers);
      renderMoonLab();
    }
  }

  FW.houseGames = {
    HOUSE_MINI_GAMES,
    mountHouseMiniGame,
    unmountHouseMiniGame,
  };
})(window);
