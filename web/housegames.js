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
  };

  const PANTRY_SHELVES = [
    {
      title: 'Warm Drinks & Spices',
      subtitle: 'Shelf 1 of 6 • Brass Rack A',
      accent: '#FFB74D',
      items: [
        { emoji: '🍫', name: 'Cocoa Powder' },
        { emoji: '🌿', name: 'Cinnamon Stick' },
        { emoji: '🌰', name: 'Nutmeg' },
      ],
    },
    {
      title: 'Sweet Syrups & Honey',
      subtitle: 'Shelf 2 of 6 • Brass Rack B',
      accent: '#FFD54F',
      items: [
        { emoji: '🍯', name: 'Crystallized Honey' },
        { emoji: '🍁', name: 'Maple Syrup' },
        { emoji: '🌼', name: 'Vanilla Bean' },
      ],
    },
    {
      title: 'Baking & Pancakes',
      subtitle: 'Shelf 3 of 6 • Brass Rack C',
      accent: '#E6A756',
      items: [
        { emoji: '🥞', name: 'Pancake Flour' },
        { emoji: '🧁', name: 'Brown Sugar' },
        { emoji: '🌾', name: 'Rolled Oats' },
      ],
    },
    {
      title: "Finn's Coffee & Tea Vault",
      subtitle: 'Shelf 4 of 6 • Brass Rack D',
      accent: '#BC8F6A',
      items: [
        { emoji: '☕', name: 'Coffee Beans' },
        { emoji: '🍵', name: 'Peppermint Tea' },
        { emoji: '✨', name: 'Cardamom' },
      ],
    },
    {
      title: 'Cozy Toppings',
      subtitle: 'Shelf 5 of 6 • Brass Rack E',
      accent: '#F48FB1',
      items: [
        { emoji: '☁️', name: 'Marshmallows' },
        { emoji: '🍦', name: 'Whipped Cream' },
        { emoji: '🍪', name: 'Ginger Snaps' },
      ],
    },
    {
      title: 'Chilled Dairy & Fruit',
      subtitle: 'Shelf 6 of 6 • Brass Rack F',
      accent: '#81D4FA',
      items: [
        { emoji: '🫐', name: 'Wild Blueberries' },
        { emoji: '🧈', name: 'Sweet Butter' },
        { emoji: '🥛', name: 'Mountain Cream' },
      ],
    },
  ];

  const STERLING_RECIPES = [
    {
      title: 'Snow-Day Cinnamon Cocoa',
      storyNote: 'Warm mugs for Zoey & Ayla after sledding!',
      ingredients: ['Cocoa Powder', 'Marshmallows', 'Cinnamon Stick'],
    },
    {
      title: "Finn's Fractional Coffee",
      storyNote: 'Distilled to scientific perfection—no pudding required.',
      ingredients: ['Coffee Beans', 'Crystallized Honey', 'Mountain Cream'],
    },
    {
      title: 'Starlight Blueberry Pancakes',
      storyNote: 'Plate them smoothly before the dining table gets hungry!',
      ingredients: ['Pancake Flour', 'Wild Blueberries', 'Maple Syrup'],
    },
  ];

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
    // 1. PANTRY DASH
    // ---------------------------------------------------------
    if (gameType === 'PANTRY_DASH') {
      let recipeIdx = 0;
      let shelfIdx = 0;
      let score = 0;
      let streak = 0;
      let spins = 0;
      let collected = [];
      let finished = false;
      let statusNote = 'Spin the brass carousel and tap ingredients matching the recipe card!';

      function resetPantry() {
        recipeIdx = 0;
        shelfIdx = 0;
        score = 0;
        streak = 0;
        spins = 0;
        collected = [];
        finished = false;
        scoreCommitted = false;
        statusNote = 'Spin the brass carousel and tap ingredients matching the recipe card!';
        updateScore(0, false);
        renderPantry();
      }

      function spin(delta) {
        if (finished) return;
        shelfIdx = (shelfIdx + delta + PANTRY_SHELVES.length) % PANTRY_SHELVES.length;
        spins += 1;
        sound?.playChime?.();
        renderPantry();
      }

      function pickItem(name) {
        if (finished) return;
        const recipe = STERLING_RECIPES[recipeIdx];
        if (collected.includes(name)) {
          statusNote = `You already plated ${name} for ${recipe.title}!`;
        } else if (recipe.ingredients.includes(name)) {
          collected.push(name);
          streak += 1;
          const gained = 50 + (streak - 1) * 15;
          score += gained;
          if (collected.length >= recipe.ingredients.length) {
            const effBonus = Math.max(30, 90 - spins * 8);
            score += effBonus;
            sound?.playVictory?.();
            if (recipeIdx + 1 < STERLING_RECIPES.length) {
              statusNote = `Plated ${recipe.title}! +${effBonus} cozy spin bonus — next recipe!`;
              recipeIdx += 1;
              collected = [];
              spins = 0;
              updateScore(score, false);
            } else {
              finished = true;
              updateScore(score, true);
            }
          } else {
            sound?.playChime?.();
            statusNote = `Grabbed ${name}! (+${gained} pts)`;
            updateScore(score, false);
          }
        } else {
          streak = 0;
          statusNote = `The Overlord gently slides ${name} back—check your recipe card!`;
        }
        renderPantry();
      }

      function renderPantry() {
        if (finished) {
          bodyEl.innerHTML = renderSummaryHtml(
            'Dinner Served Before the Table Ate It!',
            'All 3 Sterling family recipes plated smoothly—even The Benevolent Overlord is humming in approval.',
            score,
            sessionBest
          );
          bodyEl.querySelector('[data-hg="replay"]')?.addEventListener('click', resetPantry);
          bodyEl.querySelector('[data-hg="exit"]')?.addEventListener('click', handleClose);
          return;
        }
        const recipe = STERLING_RECIPES[recipeIdx];
        const shelf = PANTRY_SHELVES[shelfIdx];
        bodyEl.innerHTML = `
          <div class="pantry-recipe-card">
            <div class="pantry-recipe-top">
              <strong>Recipe ${recipeIdx + 1}/${STERLING_RECIPES.length}: ${recipe.title}</strong>
              ${streak > 1 ? `<span class="pantry-streak-pill">Streak ×${streak}</span>` : ''}
            </div>
            <div class="pantry-recipe-sub">${recipe.storyNote}</div>
            <div class="pantry-ing-row">
              ${recipe.ingredients
                .map((ing) => {
                  const got = collected.includes(ing);
                  return `<span class="pantry-ing-chip ${got ? 'is-done' : ''}">${got ? '✓ ' : ''}${ing}</span>`;
                })
                .join('')}
            </div>
          </div>
          <div class="pantry-carousel-box" style="border-color:${shelf.accent}AA">
            <div class="pantry-carousel-nav">
              <button type="button" class="pantry-spin-btn" data-spin="-1" aria-label="Spin Pantry Left">◀</button>
              <div class="pantry-shelf-heading">
                <div class="pantry-shelf-title" style="color:${shelf.accent}">${shelf.title}</div>
                <div class="pantry-shelf-sub">${shelf.subtitle}</div>
              </div>
              <button type="button" class="pantry-spin-btn" data-spin="1" aria-label="Spin Pantry Right">▶</button>
            </div>
            <div class="pantry-dots">
              ${PANTRY_SHELVES.map((_, i) => `<span class="pantry-dot ${i === shelfIdx ? 'active' : ''}"></span>`).join('')}
            </div>
            <div class="pantry-jar-grid">
              ${shelf.items
                .map((it) => {
                  const picked = collected.includes(it.name);
                  return `
                    <button type="button" class="pantry-jar-card ${picked ? 'is-picked' : ''}" data-pick="${it.name}">
                      <span class="pantry-jar-emoji">${it.emoji}</span>
                      <span class="pantry-jar-name">${it.name}</span>
                    </button>
                  `;
                })
                .join('')}
            </div>
          </div>
          <div class="house-status-note">${statusNote}</div>
        `;
        bodyEl.querySelectorAll('[data-spin]').forEach((btn) => {
          btn.addEventListener('click', () => spin(parseInt(btn.dataset.spin, 10)));
        });
        bodyEl.querySelectorAll('[data-pick]').forEach((btn) => {
          btn.addEventListener('click', () => pickItem(btn.dataset.pick));
        });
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
      teardownFns.push(() => window.removeEventListener('keydown', onKey));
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
    }
  }

  FW.houseGames = {
    HOUSE_MINI_GAMES,
    mountHouseMiniGame,
    unmountHouseMiniGame,
  };
})(window);
