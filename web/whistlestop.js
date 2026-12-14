(function (global) {
  const FW = (global.FaradayWeb = global.FaradayWeb || {});
  const HIGH_SCORE_KEY = 'faraday_whistlestop_high_score';

  const EXPRESS_DISHES = [
    // Expanded Mexican Cuisine Pool (7 visually distinct dishes)
    { id: 'ENCHILADAS', region: 'MEXICO', label: 'Enchiladas', shortLabel: 'Enchil.' },
    { id: 'SOPES', region: 'MEXICO', label: 'Sopes', shortLabel: 'Sopes' },
    { id: 'QUESADILLAS', region: 'MEXICO', label: 'Quesadillas', shortLabel: 'Quesad.' },
    { id: 'TACOS', region: 'MEXICO', label: 'Street Tacos', shortLabel: 'Tacos' },
    { id: 'TAMALES', region: 'MEXICO', label: 'Tamales', shortLabel: 'Tamales' },
    { id: 'ELOTE', region: 'MEXICO', label: 'Elote', shortLabel: 'Elote' },
    { id: 'CHURROS', region: 'MEXICO', label: 'Churros', shortLabel: 'Churros' },
    // Italia Cuisine Pool
    { id: 'RAVIOLI', region: 'ITALIA', label: 'Ravioli', shortLabel: 'Ravioli' },
    { id: 'BRUSCHETTA', region: 'ITALIA', label: 'Bruschetta', shortLabel: 'Brusch.' },
    // Irish Pub Cuisine Booth Pool (6 visually distinct dishes)
    { id: 'SHEPHERDS_PIE', region: 'IRISH_PUB', label: "Shepherd's Pie", shortLabel: 'Shep.Pie' },
    { id: 'FISH_AND_CHIPS', region: 'IRISH_PUB', label: 'Fish & Chips', shortLabel: 'Fish&Chp' },
    { id: 'BANGERS_AND_MASH', region: 'IRISH_PUB', label: 'Bangers & Mash', shortLabel: 'Bangers' },
    { id: 'IRISH_STEW', region: 'IRISH_PUB', label: 'Irish Stew', shortLabel: 'Stew' },
    { id: 'IRISH_SODA_BREAD', region: 'IRISH_PUB', label: 'Irish Soda Bread', shortLabel: 'Soda Brd' },
    { id: 'BOXTY_PANCAKES', region: 'IRISH_PUB', label: 'Boxty Pancakes', shortLabel: 'Boxty' },
    // Paris Cuisine Pool
    { id: 'CROISSANTS', region: 'PARIS', label: 'Croissants', shortLabel: 'Croiss.' },
    { id: 'MACARONS', region: 'PARIS', label: 'Macarons', shortLabel: 'Macaron' },
    // China Cuisine Pool
    { id: 'DUMPLINGS', region: 'CHINA', label: 'Dumplings', shortLabel: 'Dumpl.' },
    { id: 'BAO', region: 'CHINA', label: 'Bao', shortLabel: 'Bao' },
  ];

  const DISH_BY_ID = Object.fromEntries(EXPRESS_DISHES.map((d) => [d.id, d]));

  /**
   * Hand-crafted, visually distinct inline SVG miniature dish icons (24x24 viewBox)
   * for all 19 Whistle-Stop World Kitchen dishes across México, Italia, Irish Pub, Paris & China.
   */
  function renderDishSvg(dishId, size = 18) {
    const inner = (() => {
      switch (dishId) {
        case 'ENCHILADAS':
          return `
            <ellipse cx="12" cy="14" rx="10" ry="6.5" fill="#d86c3b" stroke="#8d3616" stroke-width="1"/>
            <rect x="4.5" y="9.2" width="15" height="3.2" rx="1.6" fill="#c62828"/>
            <rect x="4.5" y="12.8" width="15" height="3.2" rx="1.6" fill="#b71c1c"/>
            <path d="M6 10.5 Q9 9 12 10.8 T18 10.2" stroke="#ffe082" stroke-width="1.5" fill="none" stroke-linecap="round"/>
            <path d="M6.5 14.3 Q10 13 13 14.5 T17.5 14" stroke="#fff59d" stroke-width="1.3" fill="none" stroke-linecap="round"/>
            <circle cx="9" cy="12" r="0.9" fill="#4caf50"/><circle cx="14.5" cy="13.5" r="0.9" fill="#4caf50"/>`;
        case 'SOPES':
          return `
            <ellipse cx="12" cy="15.5" rx="9" ry="4.5" fill="#e6b86a" stroke="#9e6d27" stroke-width="1.2"/>
            <ellipse cx="12" cy="13.8" rx="7.2" ry="3.2" fill="#6d4c41"/>
            <path d="M6.5 13 Q9 10.2 12 12 Q15 10.2 17.5 13" stroke="#66bb6a" stroke-width="2" fill="none" stroke-linecap="round"/>
            <circle cx="9.5" cy="12.2" r="1.3" fill="#e53935"/><circle cx="14.2" cy="12.5" r="1.2" fill="#e53935"/>
            <circle cx="11.8" cy="11.4" r="1.1" fill="#fffde7"/><circle cx="13.2" cy="13.4" r="0.9" fill="#fffde7"/>`;
        case 'QUESADILLAS':
          return `
            <path d="M3 16.5 L12 5 L21 16.5 Z" fill="#f3c669" stroke="#a66f1f" stroke-width="1.2" stroke-linejoin="round"/>
            <path d="M5.5 16.5 Q8.5 18.2 11 16.5 Q13.5 18.5 16 16.5 Q18 17.8 19.5 16.5" fill="#ffb300" stroke="#e65100" stroke-width="0.7"/>
            <line x1="8" y1="11" x2="11" y2="14" stroke="#8d5524" stroke-width="1.2" stroke-linecap="round"/>
            <line x1="12.5" y1="8.5" x2="15.5" y2="12.5" stroke="#8d5524" stroke-width="1.2" stroke-linecap="round"/>
            <circle cx="19" cy="9.5" r="2.3" fill="#d32f2f" stroke="#fff3e0" stroke-width="0.7"/>`;
        case 'TACOS':
          return `
            <path d="M3 15.5 A9 9 0 0 1 21 15.5 Z" fill="#f6c75c" stroke="#b27a1c" stroke-width="1.2"/>
            <path d="M5 14.2 Q8 11 12 12.6 Q16 10.8 19 14.2" stroke="#5d4037" stroke-width="2.4" fill="none" stroke-linecap="round"/>
            <path d="M6 12.8 Q9.5 9.8 12.5 11.4 Q15.5 9.8 18 12.6" stroke="#66bb6a" stroke-width="1.8" fill="none" stroke-linecap="round"/>
            <circle cx="9.5" cy="11.6" r="1.1" fill="#fff"/><circle cx="14.5" cy="11.5" r="1.1" fill="#ef5350"/>
            <path d="M16.8 16.2 A3.2 3.2 0 0 0 21.5 16.2 Z" fill="#7cb342" stroke="#dce775" stroke-width="0.7"/>`;
        case 'TAMALES':
          return `
            <ellipse cx="12" cy="13" rx="9.2" ry="4.4" transform="rotate(-18 12 13)" fill="#e7d08d" stroke="#9e7f34" stroke-width="1.1"/>
            <path d="M6.5 14.8 Q12 11.5 17.5 11.2" stroke="#c8ab5e" stroke-width="1.1" fill="none"/>
            <rect x="8.5" y="10.2" width="7" height="4.8" rx="2" transform="rotate(-18 12 12.6)" fill="#ffe082"/>
            <circle cx="12" cy="12.5" r="1.6" fill="#c62828"/>
            <path d="M10.5 8.5 L13.5 16.8" stroke="#8d6e26" stroke-width="1.4" stroke-linecap="round"/>`;
        case 'ELOTE':
          return `
            <line x1="4" y1="20" x2="8.5" y2="15.5" stroke="#d7b377" stroke-width="2.2" stroke-linecap="round"/>
            <ellipse cx="13.5" cy="10.5" rx="6.8" ry="4" transform="rotate(-45 13.5 10.5)" fill="#ffca28" stroke="#c68400" stroke-width="1.1"/>
            <path d="M9.5 12.5 L14.5 7.5 M11.5 14.2 L16.2 9.5" stroke="#fff8e1" stroke-width="1.6" stroke-linecap="round" stroke-dasharray="1.8 1.6"/>
            <circle cx="12" cy="9.5" r="0.9" fill="#d84315"/><circle cx="15" cy="11.2" r="0.9" fill="#d84315"/><circle cx="13.8" cy="8.2" r="0.8" fill="#43a047"/>`;
        case 'CHURROS':
          return `
            <rect x="3.5" y="12.5" width="14" height="3.2" rx="1.6" transform="rotate(-24 10.5 14)" fill="#d68b38" stroke="#7c4711" stroke-width="1"/>
            <rect x="5" y="8" width="14" height="3.2" rx="1.6" transform="rotate(14 12 9.6)" fill="#e39d49" stroke="#7c4711" stroke-width="1"/>
            <circle cx="17.8" cy="16.5" r="3.6" fill="#4e2618" stroke="#fff3e0" stroke-width="1"/>
            <circle cx="17.8" cy="16.5" r="1.8" fill="#6d3824"/>`;
        case 'SHEPHERDS_PIE':
          return `
            <path d="M4 12.5 L6 18.8 Q12 20.2 18 18.8 L20 12.5 Z" fill="#8d4c2c" stroke="#532510" stroke-width="1.1"/>
            <ellipse cx="12" cy="12" rx="8.2" ry="3.8" fill="#fff0b3" stroke="#d49e3a" stroke-width="1.1"/>
            <path d="M6.5 11.8 Q9 9.5 12 11.5 Q15 9.5 17.5 11.8" stroke="#c78828" stroke-width="1.4" fill="none" stroke-linecap="round"/>
            <circle cx="9" cy="13.5" r="1.1" fill="#43a047"/><circle cx="15" cy="13.2" r="1.1" fill="#43a047"/>
            <circle cx="12" cy="10.4" r="1" fill="#6d3b1b"/>`;
        case 'FISH_AND_CHIPS':
          return `
            <path d="M4 17 L7 8 L19 11 L17 19 Z" fill="#f5ecd7" stroke="#b5a27d" stroke-width="0.9"/>
            <ellipse cx="11.5" cy="12.2" rx="6.8" ry="3.1" transform="rotate(-14 11.5 12.2)" fill="#e09b2d" stroke="#8f580d" stroke-width="1.1"/>
            <rect x="13" y="14.2" width="6.2" height="1.9" rx="0.8" transform="rotate(-12 16 15)" fill="#ffd54f" stroke="#b27b16" stroke-width="0.6"/>
            <rect x="12.2" y="16.2" width="6.2" height="1.9" rx="0.8" transform="rotate(6 15 17)" fill="#ffca28" stroke="#b27b16" stroke-width="0.6"/>
            <circle cx="7.6" cy="16.4" r="2.2" fill="#66bb6a" stroke="#2e7d32" stroke-width="0.7"/>`;
        case 'BANGERS_AND_MASH':
          return `
            <ellipse cx="12" cy="14.5" rx="9.5" ry="5.5" fill="#eceff1" stroke="#90a4ae" stroke-width="1"/>
            <ellipse cx="12" cy="13.2" rx="6.6" ry="3.6" fill="#fff8d6" stroke="#e0c98d" stroke-width="0.9"/>
            <rect x="5" y="10.4" width="9.2" height="3.2" rx="1.6" transform="rotate(-16 9.6 12)" fill="#8d3f25" stroke="#4e1d0f" stroke-width="0.9"/>
            <rect x="9.6" y="12.4" width="9.2" height="3.2" rx="1.6" transform="rotate(14 14.2 14)" fill="#7a321b" stroke="#4e1d0f" stroke-width="0.9"/>
            <path d="M9 13 Q12 15.5 15 13" stroke="#4e2a17" stroke-width="1.6" fill="none" stroke-linecap="round"/>`;
        case 'IRISH_STEW':
          return `
            <path d="M3.5 11.5 C3.5 18 7 20 12 20 C17 20 20.5 18 20.5 11.5 Z" fill="#2e5c45" stroke="#183828" stroke-width="1.1"/>
            <ellipse cx="12" cy="11.5" rx="8.4" ry="3.3" fill="#6d3b1b" stroke="#3e1f0d" stroke-width="1"/>
            <circle cx="8.5" cy="11.2" r="1.6" fill="#4e240f"/><circle cx="14.6" cy="11.6" r="1.5" fill="#4e240f"/>
            <circle cx="11.8" cy="10.6" r="1.3" fill="#fb8c00"/><circle cx="16.2" cy="10.5" r="1.1" fill="#fff59d"/>
            <path d="M9 7.5 Q9.8 5.5 9 4 M14 7.2 Q14.8 5.2 14 3.8" stroke="#e0f2f1" stroke-width="1.2" fill="none" stroke-linecap="round"/>`;
        case 'IRISH_SODA_BREAD':
          return `
            <path d="M3.5 15.5 A8.5 7.5 0 0 1 20.5 15.5 Z" fill="#b87333" stroke="#6b3e14" stroke-width="1.2"/>
            <path d="M12 8.8 L12 14.5 M8.5 11.8 L15.5 11.8" stroke="#f5e3be" stroke-width="1.4" stroke-linecap="round"/>
            <rect x="13.8" y="14.5" width="5.6" height="3.6" rx="0.9" fill="#fff176" stroke="#d49e17" stroke-width="0.9"/>
            <ellipse cx="12" cy="16.8" rx="9" ry="2.2" fill="#e6cba0" opacity="0.45"/>`;
        case 'BOXTY_PANCAKES':
          return `
            <ellipse cx="12" cy="16.5" rx="8.4" ry="3.1" fill="#d99438" stroke="#8c5412" stroke-width="1"/>
            <ellipse cx="12" cy="13.6" rx="8.2" ry="3.1" fill="#e8ab4c" stroke="#8c5412" stroke-width="1"/>
            <ellipse cx="12" cy="10.8" rx="7.6" ry="2.8" fill="#f3c46b" stroke="#9e6218" stroke-width="1"/>
            <rect x="9.8" y="8.2" width="4.4" height="2.8" rx="0.7" fill="#fff59d" stroke="#d4a017" stroke-width="0.8"/>
            <line x1="7.5" y1="10.8" x2="9" y2="11.4" stroke="#43a047" stroke-width="1.2" stroke-linecap="round"/>
            <line x1="15.2" y1="10.4" x2="16.6" y2="11.2" stroke="#43a047" stroke-width="1.2" stroke-linecap="round"/>`;
        case 'RAVIOLI':
          return `
            <rect x="5" y="6" width="14" height="12" rx="2.5" fill="#f7d788" stroke="#b8842a" stroke-width="1.3" stroke-dasharray="2.5 1.2"/>
            <ellipse cx="12" cy="12" rx="4.5" ry="3.2" fill="#ffe9a8" stroke="#c9973b" stroke-width="0.9"/>
            <path d="M9 11 Q12 8.5 15 11" stroke="#43a047" stroke-width="1.5" fill="none" stroke-linecap="round"/>`;
        case 'BRUSCHETTA':
          return `
            <ellipse cx="12" cy="15" rx="9" ry="4.2" fill="#d69c57" stroke="#7d4f1d" stroke-width="1.2"/>
            <circle cx="9.2" cy="12.5" r="2.2" fill="#e53935"/><circle cx="14.5" cy="12.8" r="2.1" fill="#c62828"/>
            <circle cx="12" cy="11" r="1.8" fill="#ef5350"/>
            <ellipse cx="12" cy="10.5" rx="2.2" ry="1" fill="#43a047"/>`;
        case 'CROISSANTS':
          return `
            <path d="M4 15.5 C5 8.5 10 6.5 12 6.5 C14 6.5 19 8.5 20 15.5 C17 13.8 14.5 13.2 12 13.2 C9.5 13.2 7 13.8 4 15.5 Z" fill="#e6a145" stroke="#8f5110" stroke-width="1.2"/>
            <path d="M9 7.4 L8.4 13.4 M15 7.4 L15.6 13.4" stroke="#9e5a16" stroke-width="1.1"/>`;
        case 'MACARONS':
          return `
            <rect x="4.5" y="7" width="15" height="4.2" rx="2.1" fill="#f48fb1" stroke="#ad1457" stroke-width="1"/>
            <rect x="5" y="11" width="14" height="2.4" rx="1" fill="#fff8e1"/>
            <rect x="4.5" y="13.2" width="15" height="4.2" rx="2.1" fill="#f48fb1" stroke="#ad1457" stroke-width="1"/>`;
        case 'DUMPLINGS':
          return `
            <path d="M3.5 15.5 C4 9.5 8 7.5 12 7.5 C16 7.5 20 9.5 20.5 15.5 Z" fill="#fff3d6" stroke="#c7a977" stroke-width="1.2"/>
            <path d="M7.5 9.2 L9 12 M12 7.8 L12 11.4 M16.5 9.2 L15 12" stroke="#c7a977" stroke-width="1.1" stroke-linecap="round"/>`;
        case 'BAO':
        default:
          return `
            <ellipse cx="12" cy="13.8" rx="8.2" ry="6.2" fill="#fffdf7" stroke="#cbbba0" stroke-width="1.2"/>
            <path d="M10.2 8.4 Q12 10.6 13.8 8.4 M12 7.8 L12 10.6" stroke="#b5a388" stroke-width="1.1" fill="none" stroke-linecap="round"/>`;
      }
    })();
    return `<svg class="dish-svg-icon" width="${size}" height="${size}" viewBox="0 0 24 24" aria-hidden="true">${inner}</svg>`;
  }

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
      const safe = Math.max(0, score);
      if (safe > loadExpressHighScore()) {
        localStorage.setItem(HIGH_SCORE_KEY, String(safe));
      }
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

  /**
   * Generates [count] visually distinct dishes spread across the 5 cuisine booths
   * (featuring expanded Mexican & Irish Pub menus prominently while staying 100% solvable).
   */
  function generateOrderDishes(orderNumber, seed = 0) {
    const regions = FW.effects.EXPRESS_REGIONS;
    const count = targetCountForOrder(orderNumber);
    const safeSeed = ((seed % 1024) + 1024) % 1024;
    // Prioritize México & Irish Pub on Order #1 (seed 0) and rotate smoothly across all 5 booths thereafter
    const featuredOrder = ['MEXICO', 'IRISH_PUB', 'ITALIA', 'PARIS', 'CHINA'];
    const orderedRegions = featuredOrder.map((_, idx) => featuredOrder[(safeSeed + idx) % featuredOrder.length]);
    const firstPass = orderedRegions.map((reg, idx) => {
      const opts = EXPRESS_DISHES.filter((d) => d.region === reg);
      return opts[(safeSeed + idx * 2) % opts.length].id;
    });
    const secondPass = orderedRegions.map((reg, idx) => {
      const opts = EXPRESS_DISHES.filter((d) => d.region === reg);
      return opts[(safeSeed + idx * 2 + 1) % opts.length].id;
    });
    return [...new Set([...firstPass, ...secondPass])].slice(0, count);
  }

  /**
   * Builds 15 coupled train cars across all 5 cuisine loops (2 inbound dish cars + 1 return flatcar each)
   * guaranteeing EVERY dish in [targetDishes] spawns on its regional train while filling remaining
   * flatcars with rotating dishes from the expanded Mexican & Irish Pub menus.
   */
  function expressCarsForTargets(targetDishes = [], seed = 0) {
    const safeSeed = ((seed % 1024) + 1024) % 1024;
    const cars = [];
    FW.effects.EXPRESS_REGIONS.forEach((reg, regIdx) => {
      const pool = EXPRESS_DISHES.filter((d) => d.region === reg.id).map((d) => d.id);
      const needed = targetDishes.filter((dishId) => DISH_BY_ID[dishId]?.region === reg.id);
      const chosen = [...needed];
      let cursor = (safeSeed + regIdx * 3) % pool.length;
      while (chosen.length < 2 && pool.length > 0) {
        const candidate = pool[cursor % pool.length];
        if (!chosen.includes(candidate)) chosen.push(candidate);
        cursor++;
        if (cursor > pool.length * 3) break;
      }
      const slug = reg.id.toLowerCase();
      chosen.slice(0, 2).forEach((dishId, slotIdx) => {
        cars.push({
          id: `car_${slug}_d${slotIdx}_${dishId.toLowerCase()}`,
          region: reg.id,
          isOutbound: false,
          dish: dishId,
          clocheLifted: false,
          plateLoaded: false,
        });
      });
      cars.push({
        id: `car_${slug}_flatcar`,
        region: reg.id,
        isOutbound: true,
        dish: null,
        clocheLifted: false,
        plateLoaded: false,
      });
    });
    return cars;
  }

  function createInitialExpressState() {
    const targets = generateOrderDishes(1, 0);
    return {
      isActive: false,
      bulletMode: false,
      orderNumber: 1,
      orderCycle: 1,
      ordersCompleted: 0,
      highScore: loadExpressHighScore(),
      isNewHighScore: false,
      orderCounted: false,
      targetDishes: targets,
      collectedDishes: [],
      emptyPlatesRemaining: 3,
      emptyPlatesReturned: 0,
      selectedPlate: false,
      cars: expressCarsForTargets(targets, 0),
      rewardClaimed: false,
      feedback: 'Order #1 up! Tap matching golden cloches across all 5 booths & return 3 empty plates!',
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
    const cycle = ex.orderCycle++;
    const targets = generateOrderDishes(nextNum, cycle);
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
      cars: expressCarsForTargets(targets, cycle),
      feedback: `Order #${nextNum} (${targets.length} dishes • ${mult}x speed)! Tap matching cloches & return 3 empty plates!`,
    });
    FW.soundFx.playChime();
  }

  function resetExpressRun(ex) {
    const cycle = ex.orderCycle++;
    const targets = generateOrderDishes(1, cycle);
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
      cars: expressCarsForTargets(targets, cycle),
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
          body: 'International dishes collected from the Mexican, Irish Pub, Italia, Paris & China trains and 3 empty plates returned! Quark Energy surged +20 and Sylvie slipped you a golden Dessert World Clue Token!',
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
                  <span style="display:flex;align-items:center;gap:4px;min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">
                    ${renderDishSvg(dishId, 16)}
                    <span class="express-car-dot" style="background:${reg.accent}"></span>
                    <span style="overflow:hidden;text-overflow:ellipsis">${reg.label}: ${d.label}</span>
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
              return `
                <div class="express-tray-slot ${collected ? 'collected' : ''}">
                  ${renderDishSvg(dishId, 16)}
                  <span>${collected ? '✓ ' : ''}${d.shortLabel}</span>
                </div>`;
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
    EXPRESS_DISHES,
    DISH_BY_ID,
    renderDishSvg,
    regionById,
    loadExpressHighScore,
    saveExpressHighScore,
    createInitialExpressState,
    expressCarsForTargets,
    getCarPose,
    speedMultiplierFor,
    startNextExpressOrder,
    resetExpressRun,
    tapExpressCar,
    renderExpressTicketHtml,
    renderExpressTrayHtml,
  };
})(window);
