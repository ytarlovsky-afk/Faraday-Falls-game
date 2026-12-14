(function (global) {
  const FW = (global.FaradayWeb = global.FaradayWeb || {});
  const HIGH_SCORE_KEY = 'faraday_whistlestop_high_score';

  const EXPRESS_DISHES = [
    { id: 'TACOS', region: 'MEXICO', label: 'Tacos' },
    { id: 'CHURROS', region: 'MEXICO', label: 'Churros' },
    { id: 'RAVIOLI', region: 'ITALIA', label: 'Ravioli' },
    { id: 'BRUSCHETTA', region: 'ITALIA', label: 'Bruschetta' },
    { id: 'CROISSANTS', region: 'PARIS', label: 'Croissants' },
    { id: 'MACARONS', region: 'PARIS', label: 'Macarons' },
    { id: 'DUMPLINGS', region: 'CHINA', label: 'Dumplings' },
    { id: 'BAO', region: 'CHINA', label: 'Bao' },
  ];

  const DISH_BY_ID = Object.fromEntries(EXPRESS_DISHES.map((d) => [d.id, d]));

  function regionById(id) {
    return FW.effects.EXPRESS_REGIONS.find((r) => r.id === id);
  }

  function loadExpressHighScore() {
    try {
      const val = parseInt(localStorage.getItem(HIGH_SCORE_KEY) || '0', 10);
      return Number.isFinite(val) && val > 0 ? val : 0;
    } catch (_) {
      return 0;
    }
  }

  function saveExpressHighScore(score) {
    try {
      localStorage.setItem(HIGH_SCORE_KEY, String(Math.max(0, score)));
    } catch (_) {}
  }

  function speedMultiplierFor(ordersCompleted) {
    return Math.min(2.15, 1 + Math.max(0, ordersCompleted) * 0.09);
  }

  function targetCountForOrder(orderNumber) {
    if (orderNumber <= 2) return 2;
    if (orderNumber <= 4) return 3;
    if (orderNumber === 5) return 4;
    if (orderNumber === 6) return 5;
    return 6;
  }

  function generateOrderDishes(orderNumber, seed = 0) {
    const regions = FW.effects.EXPRESS_REGIONS;
    const count = targetCountForOrder(orderNumber);
    const safeSeed = ((seed % 1024) + 1024) % 1024;
    const orderedRegions = regions.map((_, idx) => regions[(safeSeed + idx) % regions.length].id);
    const firstPass = orderedRegions.map((reg, idx) => {
      const opts = EXPRESS_DISHES.filter((d) => d.region === reg);
      return opts[(Math.floor(safeSeed / 4) + idx) % opts.length].id;
    });
    const secondPass = orderedRegions.map((reg, idx) => {
      const opts = EXPRESS_DISHES.filter((d) => d.region === reg);
      return opts[(Math.floor(safeSeed / 4) + idx + 1) % opts.length].id;
    });
    return [...new Set([...firstPass, ...secondPass])].slice(0, count);
  }

  function defaultExpressCars() {
    return [
      { id: 'car_mx_tacos', region: 'MEXICO', isOutbound: false, dish: 'TACOS', clocheLifted: false, plateLoaded: false },
      { id: 'car_mx_churros', region: 'MEXICO', isOutbound: false, dish: 'CHURROS', clocheLifted: false, plateLoaded: false },
      { id: 'car_mx_flatcar', region: 'MEXICO', isOutbound: true, dish: null, clocheLifted: false, plateLoaded: false },
      { id: 'car_it_ravioli', region: 'ITALIA', isOutbound: false, dish: 'RAVIOLI', clocheLifted: false, plateLoaded: false },
      { id: 'car_it_bruschetta', region: 'ITALIA', isOutbound: false, dish: 'BRUSCHETTA', clocheLifted: false, plateLoaded: false },
      { id: 'car_it_flatcar', region: 'ITALIA', isOutbound: true, dish: null, clocheLifted: false, plateLoaded: false },
      { id: 'car_fr_croissants', region: 'PARIS', isOutbound: false, dish: 'CROISSANTS', clocheLifted: false, plateLoaded: false },
      { id: 'car_fr_macarons', region: 'PARIS', isOutbound: false, dish: 'MACARONS', clocheLifted: false, plateLoaded: false },
      { id: 'car_fr_flatcar', region: 'PARIS', isOutbound: true, dish: null, clocheLifted: false, plateLoaded: false },
      { id: 'car_cn_dumplings', region: 'CHINA', isOutbound: false, dish: 'DUMPLINGS', clocheLifted: false, plateLoaded: false },
      { id: 'car_cn_bao', region: 'CHINA', isOutbound: false, dish: 'BAO', clocheLifted: false, plateLoaded: false },
      { id: 'car_cn_flatcar', region: 'CHINA', isOutbound: true, dish: null, clocheLifted: false, plateLoaded: false },
    ];
  }

  function createInitialExpressState() {
    return {
      isActive: false,
      bulletMode: false,
      orderNumber: 1,
      orderCycle: 1,
      ordersCompleted: 0,
      highScore: loadExpressHighScore(),
      isNewHighScore: false,
      orderCounted: false,
      targetDishes: generateOrderDishes(1, 0),
      collectedDishes: [],
      emptyPlatesRemaining: 3,
      emptyPlatesReturned: 0,
      selectedPlate: false,
      cars: defaultExpressCars(),
      rewardClaimed: false,
      feedback: 'Order #1 up! Tap matching golden cloches & return 3 empty plates onto Return flatcars!',
    };
  }

  function isExpressOrderComplete(ex) {
    return ex.targetDishes.every((d) => ex.collectedDishes.includes(d)) && ex.emptyPlatesReturned >= 3;
  }

  function getCarPose(car, allCars, trainPhase, aspect = 16 / 9) {
    const reg = regionById(car.region);
    const headT = reg.basePhase + trainPhase;
    let offset = FW.effects.CONSIST_OFFSETS.RETURN_FLATCAR;
    if (!car.isOutbound) {
      const inbound = allCars.filter((c) => c.region === car.region && !c.isOutbound);
      offset = inbound[0]?.id === car.id ? FW.effects.CONSIST_OFFSETS.DISH_CAR_1 : FW.effects.CONSIST_OFFSETS.DISH_CAR_2;
    }
    return FW.effects.sampleTrackPose(car.region, headT - offset, aspect);
  }

  function startNextExpressOrder(ex) {
    const nextNum = ex.orderCounted || isExpressOrderComplete(ex) ? ex.ordersCompleted + 1 : ex.orderNumber;
    const targets = generateOrderDishes(nextNum, ex.orderCycle++);
    const mult = speedMultiplierFor(ex.ordersCompleted).toFixed(2);
    Object.assign(ex, {
      isActive: true,
      orderNumber: nextNum,
      isNewHighScore: false,
      orderCounted: false,
      targetDishes: targets,
      collectedDishes: [],
      emptyPlatesRemaining: 3,
      emptyPlatesReturned: 0,
      selectedPlate: false,
      cars: defaultExpressCars(),
      feedback: `Order #${nextNum} (${targets.length} dishes • ${mult}x speed)! Tap matching cloches & return 3 empty plates!`,
    });
    FW.soundFx.playChime();
  }

  function resetExpressRun(ex) {
    const targets = generateOrderDishes(1, ex.orderCycle++);
    Object.assign(ex, {
      isActive: true,
      orderNumber: 1,
      ordersCompleted: 0,
      isNewHighScore: false,
      orderCounted: false,
      targetDishes: targets,
      collectedDishes: [],
      emptyPlatesRemaining: 3,
      emptyPlatesReturned: 0,
      selectedPlate: false,
      cars: defaultExpressCars(),
      feedback: `New Run! Order #1 (${targets.length} dishes • 1.00x speed) — Best: ${ex.highScore}.`,
    });
    FW.soundFx.playChime();
  }

  function checkCompletion(ex, state) {
    if (isExpressOrderComplete(ex) && !ex.orderCounted) {
      ex.orderCounted = true;
      ex.ordersCompleted += 1;
      const prevHigh = Math.max(ex.highScore, loadExpressHighScore());
      const beat = ex.ordersCompleted > prevHigh;
      ex.highScore = Math.max(prevHigh, ex.ordersCompleted);
      ex.isNewHighScore = beat;
      if (beat) saveExpressHighScore(ex.highScore);

      if (!ex.rewardClaimed) {
        ex.rewardClaimed = true;
        state.quarkEnergy = Math.min(100, state.quarkEnergy + 20);
        state.dessertWorldClueUnlocked = true;
        state.journal.unshift({
          roomTitle: 'Whistle-Stop World Kitchen',
          title: 'Whistle-Stop Express: Dessert World Clue Token!',
          body: 'International dishes collected and 3 empty plates returned! Quark Energy surged +20 and Sylvie slipped you a golden Dessert World Clue Token!',
        });
      }
      const mult = speedMultiplierFor(ex.ordersCompleted).toFixed(2);
      ex.feedback = `Order #${ex.orderNumber} Complete! Trains accelerating to ${mult}x!${beat ? ` NEW BEST: ${ex.highScore}!` : ''}`;
      FW.soundFx.playVictory();
    }
  }

  function tapExpressCar(ex, carId, pos, state, triggerFx) {
    const car = ex.cars.find((c) => c.id === carId);
    if (!car) return;

    if (car.isOutbound) {
      if (ex.emptyPlatesRemaining <= 0) {
        ex.feedback = 'All 3 empty plates are already riding back to the kitchen!';
        return;
      }
      if (car.plateLoaded) {
        ex.feedback = 'That Return flatcar already has a plate—pick another open Return car!';
        return;
      }
      car.plateLoaded = true;
      ex.emptyPlatesRemaining -= 1;
      ex.emptyPlatesReturned += 1;
      ex.selectedPlate = false;
      ex.feedback = `Clink! Empty plate loaded onto the ${regionById(car.region).label} Return flatcar (${ex.emptyPlatesReturned}/3)!`;
      FW.soundFx.playChime();
      checkCompletion(ex, state);
      return;
    }

    const dish = DISH_BY_ID[car.dish];
    const needed = ex.targetDishes.includes(car.dish) && !ex.collectedDishes.includes(car.dish);
    if (needed) {
      car.clocheLifted = true;
      ex.collectedDishes.push(car.dish);
      ex.feedback = `Ding! ${dish.label} (${regionById(dish.region).label}) glides onto your table tray!`;
      triggerFx('fly', pos.x, pos.y);
      FW.soundFx.playBell(ex.collectedDishes.length);
      checkCompletion(ex, state);
    } else {
      ex.feedback = ex.collectedDishes.includes(car.dish)
        ? `Pffft! Already collected ${dish.label}—the train puffs steam and rolls on!`
        : `Pffft! ${dish.label} isn't on this Order Ticket—steam puffs as the car rolls on!`;
      triggerFx('steam', pos.x, pos.y);
      FW.soundFx.playSteamPuff();
    }
  }

  function renderExpressTicketHtml(ex, quarkEnergy) {
    const mult = speedMultiplierFor(ex.ordersCompleted);
    const multText = mult >= 2.149 ? `${mult.toFixed(2)}x MAX` : `${mult.toFixed(2)}x`;
    const done = isExpressOrderComplete(ex);
    return `
      <div class="express-ticket-hud ${ex.isNewHighScore ? 'new-record' : ''}">
        <div class="express-ticket-head">
          <span>ORDER #${ex.orderNumber}</span>
          <div style="display:flex;gap:4px">
            <button class="express-mini-btn" data-express="reset" title="Reset Run">↺</button>
            <button class="express-mini-btn" data-express="close" title="Close Mini-Game">✕</button>
          </div>
        </div>
        <div class="express-score-box">
          <div>Orders Completed: ${ex.ordersCompleted}</div>
          <div class="express-high-row">
            <span>🏆 Best: ${ex.highScore}</span>
            ${ex.isNewHighScore ? '<span class="express-new-badge">NEW BEST!</span>' : ''}
          </div>
        </div>
        <button class="express-speed-btn ${ex.bulletMode ? 'bullet' : ''}" data-express="speed">
          ⚡ ${ex.bulletMode ? 'Bullet Train' : 'Local Express'} • ${multText}
        </button>
        <div class="express-dish-list">
          ${ex.targetDishes
            .map((dishId) => {
              const d = DISH_BY_ID[dishId];
              const reg = regionById(d.region);
              const collected = ex.collectedDishes.includes(dishId);
              return `
                <div class="express-dish-row ${collected ? 'done' : ''}">
                  <span style="display:flex;align-items:center;gap:5px;min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">
                    <span class="express-car-dot" style="background:${reg.accent}"></span>
                    ${reg.label}: ${d.label}
                  </span>
                  <span>${collected ? '✓' : ''}</span>
                </div>`;
            })
            .join('')}
        </div>
        <div class="express-plates-bar ${ex.emptyPlatesReturned >= 3 ? 'complete' : ''}">
          Empty Plates Returned: ${ex.emptyPlatesReturned}/3
        </div>
        ${
          done
            ? `<div class="express-complete-card">
                 <div>${ex.ordersCompleted === 1 ? `+20 Quark (${quarkEnergy}%) • Clue!` : `Order #${ex.orderNumber} Done!`}</div>
                 <button class="btn-primary" style="min-height:32px;padding:4px 10px;font-size:11px;border-radius:8px" data-express="next">Next Order ▸</button>
               </div>`
            : ''
        }
      </div>
    `;
  }

  function renderExpressTrayHtml(ex) {
    return `
      <div class="express-tray-dock">
        <div class="express-tray-dishes">
          ${ex.targetDishes
            .map((dishId) => {
              const d = DISH_BY_ID[dishId];
              const collected = ex.collectedDishes.includes(dishId);
              return `<div class="express-tray-slot ${collected ? 'collected' : ''}">${collected ? '✓ ' : '🍽 '}${d.label}</div>`;
            })
            .join('')}
        </div>
        <button class="express-plate-stack-btn ${ex.selectedPlate ? 'armed' : ''}" data-express="plate" ${ex.emptyPlatesRemaining <= 0 ? 'disabled' : ''}>
          <span>🍽️</span>
          <span>Plates ×${ex.emptyPlatesRemaining}<br><span style="font-size:9px;opacity:0.85">${ex.selectedPlate ? 'Tap Return car!' : 'Tap to arm'}</span></span>
        </button>
      </div>
    `;
  }

  FW.whistlestop = {
    DISH_BY_ID,
    regionById,
    createInitialExpressState,
    getCarPose,
    speedMultiplierFor,
    startNextExpressOrder,
    resetExpressRun,
    tapExpressCar,
    renderExpressTicketHtml,
    renderExpressTrayHtml,
  };
})(window);
