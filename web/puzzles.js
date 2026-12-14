(function (global) {
  const FW = (global.FaradayWeb = global.FaradayWeb || {});

  function renderPuzzleModalHtml(puzzleType, state) {
    const D = FW.data;
    switch (puzzleType) {
      case 'SMART_HOUSE_PANEL': {
        const seq = state.puzzles.smartHouseSeq;
        return `
          <div class="modal-header">
            <div>
              <h2 class="modal-title">Smart-House Reset Panel</h2>
              <p class="modal-subtitle">Tap the 4 safe controls in the Tattered Lab Notebook's order—avoid the unlabeled brass lever!</p>
            </div>
            <button class="modal-close" data-action="close-modal" aria-label="Close">✕</button>
          </div>
          <div class="parchment-note">${state.puzzles.smartHouseMsg}</div>
          <div class="puzzle-grid-2">
            ${D.SMART_HOUSE_CONTROLS.map((ctrl, idx) => {
              const done = seq.includes(idx);
              const cls = ctrl.danger ? 'puzzle-tile danger' : done ? 'puzzle-tile active' : 'puzzle-tile';
              return `
                <button class="${cls}" data-puzzle-action="smart-step" data-idx="${idx}">
                  <span>${done ? '✓ ' : ''}${ctrl.name}</span>
                  <span style="font-size:10.5px;opacity:0.8;font-weight:600">${ctrl.sub}</span>
                </button>`;
            }).join('')}
          </div>
          <div style="font-size:11.5px;color:var(--champagne-muted)">Progress: ${seq.length} / 4 steps locked</div>
        `;
      }

      case 'OVEN_DIAL_LOCK': {
        const dials = state.puzzles.ovenDials;
        return `
          <div class="modal-header">
            <div>
              <h2 class="modal-title">Tilly's Steampunk Oven Dials</h2>
              <p class="modal-subtitle">Tap each brass dial to cycle symbols into Frank's Quantum Chalkboard order.</p>
            </div>
            <button class="modal-close" data-action="close-modal" aria-label="Close">✕</button>
          </div>
          <div class="puzzle-grid-4">
            ${dials
              .map((symIdx, dialIdx) => {
                const sym = D.OVEN_DIAL_SYMBOLS[symIdx];
                const match = symIdx === D.OVEN_DIAL_SOLUTION[dialIdx];
                return `
                  <button class="puzzle-tile ${match ? 'active' : ''}" data-puzzle-action="oven-dial" data-idx="${dialIdx}">
                    <span style="font-size:22px">${sym.icon}</span>
                    <span style="font-size:10.5px">${sym.name}</span>
                    <span style="font-size:9.5px;opacity:0.75">Dial ${dialIdx + 1}</span>
                  </button>`;
              })
              .join('')}
          </div>
          <div class="parchment-note" style="font-size:12px">Hint: Snowflake → Candy Cane → Cinnamon → Golden Star.</div>
        `;
      }

      case 'TRAIN_CHIMES': {
        const seq = state.puzzles.trainSeq;
        return `
          <div class="modal-header">
            <div>
              <h2 class="modal-title">Whistle-Stop Railway Chimes</h2>
              <p class="modal-subtitle">Ring the 4 regional bells in Sylvie's Route Schedule order so Walt's locomotives glide in sync!</p>
            </div>
            <button class="modal-close" data-action="close-modal" aria-label="Close">✕</button>
          </div>
          <div class="parchment-note">${state.puzzles.trainMsg}</div>
          <div class="puzzle-grid-5">
            ${D.TRAIN_BELLS.map(
              (bell, idx) => `
                <button class="puzzle-tile" style="border-color:${bell.color}" data-puzzle-action="train-bell" data-idx="${idx}">
                  <span style="font-size:20px">🔔</span>
                  <span style="font-size:10.5px;color:${bell.color}">${bell.name}</span>
                </button>`
            ).join('')}
          </div>
          <div style="font-size:12px;color:var(--champagne-muted)">Chimes rung: ${seq.map((i) => D.TRAIN_BELLS[i].name).join(' → ') || 'None yet'}</div>
        `;
      }

      case 'BEDROCK_SWITCHBOARD': {
        const bulbs = state.puzzles.bedrockBulbs;
        return `
          <div class="modal-header">
            <div>
              <h2 class="modal-title">Bedrock Coupling Switchboard</h2>
              <p class="modal-subtitle">Flip the four Smart-House circuit toggles until all 6 holiday bulbs shine steady!</p>
            </div>
            <button class="modal-close" data-action="close-modal" aria-label="Close">✕</button>
          </div>
          <div class="bulb-strip">
            ${bulbs.map((on, i) => `<div class="bulb-dot ${on ? 'on' : ''}">${on ? '✦' : i + 1}</div>`).join('')}
          </div>
          <div class="puzzle-grid-2">
            ${D.BEDROCK_SWITCHES.map(
              (sw, idx) => `
                <button class="puzzle-tile" data-puzzle-action="bedrock-switch" data-idx="${idx}">
                  <span>⚡ ${sw.name}</span>
                  <span style="font-size:10.5px;opacity:0.75">Flips #${sw.flips.map((n) => n + 1).join(', ')}</span>
                </button>`
            ).join('')}
          </div>
          <button class="btn-secondary" data-puzzle-action="bedrock-reset">Reset Bulbs</button>
        `;
      }

      case 'RESONANT_RINGS': {
        const rings = state.puzzles.rings;
        const labels = ['Outer Starlight Ring', 'Middle Valley Ring', 'Inner Crystal Core'];
        return `
          <div class="modal-header">
            <div>
              <h2 class="modal-title">Grand Tree Starlight Rings</h2>
              <p class="modal-subtitle">Rotate all three resonant rings until every compass marker aligns to 12:00 North Star (0°)!</p>
            </div>
            <button class="modal-close" data-action="close-modal" aria-label="Close">✕</button>
          </div>
          <div style="display:flex;flex-direction:column;gap:8px">
            ${rings
              .map((step, idx) => {
                const deg = step * 60;
                const aligned = step === 0;
                return `
                  <div class="ring-row ${aligned ? 'aligned' : ''}">
                    <div>
                      <div style="font-weight:800;font-size:13.5px;color:${aligned ? '#69f0ae' : 'var(--brass-light)'}">${labels[idx]}</div>
                      <div style="font-size:11.5px;color:var(--champagne-muted)">${aligned ? '★ Aligned to North Star!' : `Offset: ${deg}° clockwise`}</div>
                    </div>
                    <button class="btn-secondary" style="min-height:40px;padding:6px 14px" data-puzzle-action="ring-rotate" data-idx="${idx}">Rotate ↻</button>
                  </div>`;
              })
              .join('')}
          </div>
        `;
      }

      default:
        return '';
    }
  }

  function handlePuzzleAction(action, idx, state, onSolved) {
    const D = FW.data;
    const fx = FW.soundFx;
    if (action === 'smart-step') {
      if (idx === 4) {
        fx.playSteamPuff();
        state.puzzles.smartHouseSeq = [];
        state.puzzles.smartHouseMsg =
          'CLATTER! You pulled the Unlabeled Brass Lever and dropped the attic ladder! Resetting—start with #1 Mudroom Wash.';
        return;
      }
      const nextExpected = D.SMART_HOUSE_SOLUTION[state.puzzles.smartHouseSeq.length];
      if (idx === nextExpected) {
        fx.playBell(state.puzzles.smartHouseSeq.length);
        state.puzzles.smartHouseSeq = [...state.puzzles.smartHouseSeq, idx];
        state.puzzles.smartHouseMsg = `Locked step ${state.puzzles.smartHouseSeq.length}/4: ${D.SMART_HOUSE_CONTROLS[idx].name}!`;
        if (state.puzzles.smartHouseSeq.length === D.SMART_HOUSE_SOLUTION.length) {
          onSolved('SMART_HOUSE_PANEL');
        }
      } else {
        fx.playSteamPuff();
        state.puzzles.smartHouseSeq = [];
        state.puzzles.smartHouseMsg =
          'Bzzzt! Out of order—try 1. Mudroom Wash → 2. Instant Hearth → 3. Stealth TV → 4. Rotating Pantry.';
      }
      return;
    }

    if (action === 'oven-dial') {
      fx.playChime();
      const dials = [...state.puzzles.ovenDials];
      dials[idx] = (dials[idx] + 1) % D.OVEN_DIAL_SYMBOLS.length;
      state.puzzles.ovenDials = dials;
      if (dials.every((v, i) => v === D.OVEN_DIAL_SOLUTION[i])) {
        onSolved('OVEN_DIAL_LOCK');
      }
      return;
    }

    if (action === 'train-bell') {
      fx.playBell(idx);
      const expected = D.TRAIN_CHIME_SOLUTION[state.puzzles.trainSeq.length];
      if (idx === expected) {
        state.puzzles.trainSeq = [...state.puzzles.trainSeq, idx];
        state.puzzles.trainMsg = `Clear chime ${state.puzzles.trainSeq.length}/4: ${D.TRAIN_BELLS[idx].name}!`;
        if (state.puzzles.trainSeq.length === D.TRAIN_CHIME_SOLUTION.length) {
          onSolved('TRAIN_CHIMES');
        }
      } else {
        fx.playSteamPuff();
        state.puzzles.trainSeq = [];
        state.puzzles.trainMsg =
          "Clang! Try Sylvie's Route Schedule order: Tuscan Red → Dessert Gold → Irish Pine → Frost Blue.";
      }
      return;
    }

    if (action === 'bedrock-switch') {
      fx.playChime();
      const bulbs = [...state.puzzles.bedrockBulbs];
      for (const b of D.BEDROCK_SWITCHES[idx].flips) {
        bulbs[b] = !bulbs[b];
      }
      state.puzzles.bedrockBulbs = bulbs;
      if (bulbs.every(Boolean)) {
        onSolved('BEDROCK_SWITCHBOARD');
      }
      return;
    }

    if (action === 'bedrock-reset') {
      fx.playSteamPuff();
      state.puzzles.bedrockBulbs = [true, false, false, true, false, true];
      return;
    }

    if (action === 'ring-rotate') {
      fx.playBell(idx);
      const rings = [...state.puzzles.rings];
      rings[idx] = (rings[idx] + 1) % 6;
      state.puzzles.rings = rings;
      if (rings.every((r) => r === 0)) {
        onSolved('RESONANT_RINGS');
      }
    }
  }

  FW.puzzles = { renderPuzzleModalHtml, handlePuzzleAction };
})(window);
